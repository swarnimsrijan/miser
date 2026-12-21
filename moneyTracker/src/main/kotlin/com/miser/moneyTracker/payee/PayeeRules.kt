package com.miser.moneyTracker.payee

import com.miser.moneyTracker.categorization.CategorizationService
import com.miser.moneyTracker.category.Category
import com.miser.moneyTracker.category.CategoryRepository
import com.miser.moneyTracker.category.SubCategory
import com.miser.moneyTracker.category.SubCategoryRepository
import com.miser.moneyTracker.common.exception.ResourceNotFoundException
import com.miser.moneyTracker.user.CurrentUserService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime
import java.util.Locale

data class PayeeRuleRequest(
    @field:NotNull val transactionId: Long?,
    @field:NotNull val categoryId: Long?,
    val subCategoryId: Long? = null,
    @field:Size(max = 60) val brand: String? = null,
    /** Text to match; defaults to the transaction's payee. */
    @field:Size(max = 120) val pattern: String? = null,
)

data class PayeeRuleResponse(
    val id: Long,
    val pattern: String,
    val categoryId: Long,
    val category: String,
    val subCategoryId: Long?,
    val subCategory: String?,
    val brand: String?,
    val updatedAt: LocalDateTime,
)

data class PayeeRuleResult(val rule: PayeeRuleResponse, val updatedTransactions: Int)

data class PayeeRulePreview(val pattern: String, val matchingTransactions: Int)

/** What a payee rule assigns to an imported transaction. */
data class PayeeOverride(val category: Category, val subCategory: SubCategory?, val brand: String?)

/** Normalized payee text: lower-case letters and digits, single spaces. Mirrored by [PayeeRuleService.NORMALIZED_SQL]. */
object PayeeText {
    private val NON_ALNUM = Regex("[^a-z0-9]+")

    fun normalize(text: String?): String = NON_ALNUM.replace((text ?: "").lowercase(Locale.ENGLISH), " ").trim()

    /** True when [pattern] (normalized) starts at a word inside [normalizedText]. */
    fun matches(normalizedText: String, pattern: String): Boolean =
        pattern.isNotEmpty() && " $normalizedText ".contains(" $pattern")

    /** Names longer than [pattern] that contain it at a word start ("swiggy instamart" for "swiggy"). */
    fun moreSpecific(pattern: String, names: Collection<String>): List<String> =
        names.filter { it.length > pattern.length && matches(it, pattern) }.distinct()
}

/**
 * The user's "this payee is always X" rules. Saving one recategorizes every
 * matching transaction the user already has; imports apply them afterwards,
 * so the same payee paid by UPI, card or another bank lands in one place.
 */
@Service
class PayeeRuleService(
    private val jdbc: JdbcClient,
    private val categories: CategoryRepository,
    private val subCategories: SubCategoryRepository,
) {
    @Transactional(readOnly = true)
    fun list(userId: Long): List<PayeeRuleResponse> =
        jdbc.sql("$SELECT_RULES where r.user_id = :u order by r.pattern")
            .param("u", userId).query(::toResponse).list()

    @Transactional(readOnly = true)
    fun preview(userId: Long, transactionId: Long, pattern: String?): PayeeRulePreview {
        val p = resolvePattern(userId, transactionId, pattern)
        return PayeeRulePreview(p, countMatching(userId, p))
    }

    @Transactional
    fun save(userId: Long, request: PayeeRuleRequest): PayeeRuleResult {
        val pattern = resolvePattern(userId, request.transactionId!!, request.pattern)
        val category = categories.findById(request.categoryId!!)
            .orElseThrow { ResourceNotFoundException("Category not found") }
        val subCategoryId = request.subCategoryId?.also { id ->
            subCategories.findById(id).filter { it.category.id == category.id }
                .orElseThrow { ResourceNotFoundException("Sub-category not found under the given category") }
        }
        val brand = request.brand?.trim()?.takeIf { it.isNotEmpty() }

        val id = jdbc.sql(
            """
            insert into payee_rules (user_id, pattern, category_id, sub_category_id, brand)
            values (:u, :p, :c, :s, :b)
            on conflict (user_id, pattern) do update
               set category_id = excluded.category_id, sub_category_id = excluded.sub_category_id,
                   brand = excluded.brand, updated_at = now()
            returning id
            """
        ).param("u", userId).param("p", pattern).param("c", category.id).param("s", subCategoryId).param("b", brand)
            .query(Long::class.java).single()

        val (notMatching, excluded) = exclusions(userId, pattern)
        val updated = jdbc.sql(
            """
            update transactions t set category_id = :c, sub_category_id = :s, brand = :b
            where t.user_id = :u and $MATCHES $notMatching
            """
        ).params(excluded).param("u", userId).param("p", pattern).param("c", category.id).param("s", subCategoryId)
            .param("b", brand).update()

        val rule = jdbc.sql("$SELECT_RULES where r.id = :id").param("id", id).query(::toResponse).single()
        return PayeeRuleResult(rule, updated)
    }

    /** Removes the rule; already-categorized transactions keep their category. */
    @Transactional
    fun delete(userId: Long, id: Long) {
        val deleted = jdbc.sql("delete from payee_rules where id = :id and user_id = :u")
            .param("id", id).param("u", userId).update()
        if (deleted == 0) throw ResourceNotFoundException("Payee rule not found")
    }

    /**
     * Loads the user's rules once, for a whole import. The longest matching
     * pattern wins, so "swiggy instamart" beats "swiggy".
     */
    @Transactional(readOnly = true)
    fun matcherFor(userId: Long): (String?) -> PayeeOverride? {
        val rules = jdbc.sql(
            "select pattern, category_id, sub_category_id, brand from payee_rules where user_id = :u"
        ).param("u", userId).query { rs, _ ->
            Rule(rs.getString(1), rs.getLong(2), rs.getObject(3) as Long?, rs.getString(4))
        }.list().sortedByDescending { it.pattern.length }
        if (rules.isEmpty()) return { null }

        val categoryById = categories.findAllById(rules.map { it.categoryId }.toSet()).associateBy { it.id }
        val subById = subCategories.findAllById(rules.mapNotNull { it.subCategoryId }.toSet()).associateBy { it.id }
        val shadowing = rules.associate { it.pattern to PayeeText.moreSpecific(it.pattern, BUILT_IN) }
        return { description ->
            val text = PayeeText.normalize(description)
            // Longest first, so a more specific user rule is found before a shorter one.
            rules.firstOrNull { rule ->
                PayeeText.matches(text, rule.pattern) && shadowing[rule.pattern].orEmpty().none { PayeeText.matches(text, it) }
            }?.let { rule ->
                categoryById[rule.categoryId]?.let { PayeeOverride(it, rule.subCategoryId?.let(subById::get), rule.brand) }
            }
        }
    }

    private data class Rule(val pattern: String, val categoryId: Long, val subCategoryId: Long?, val brand: String?)

    /** The given pattern, or the transaction's payee; it must match that transaction. */
    private fun resolvePattern(userId: Long, transactionId: Long, requested: String?): String {
        val (description, merchant) = jdbc.sql(
            """
            select t.description, m.normalized_name from transactions t
            left join merchants m on m.id = t.merchant_id
            where t.id = :id and t.user_id = :u
            """
        ).param("id", transactionId).param("u", userId)
            .query { rs, _ -> rs.getString(1) to rs.getString(2) }
            .optional().orElseThrow { ResourceNotFoundException("Transaction not found") }

        val text = PayeeText.normalize(description)
        val pattern = if (!requested.isNullOrBlank()) {
            PayeeText.normalize(requested).also {
                if (!PayeeText.matches(text, it)) {
                    throw IllegalArgumentException("The text to match must appear in this transaction's description")
                }
            }
        } else {
            listOf(merchant, CategorizationService.extractMerchantName(description?.lowercase(Locale.ENGLISH)))
                .map(PayeeText::normalize)
                .firstOrNull { it.length >= MIN_PATTERN && PayeeText.matches(text, it) }
                ?: text.take(MAX_PATTERN).trim()
        }
        if (pattern.length < MIN_PATTERN) throw IllegalArgumentException("The text to match must be at least $MIN_PATTERN letters")
        return pattern.take(MAX_PATTERN).trim()
    }

    private fun countMatching(userId: Long, pattern: String): Int {
        val (notMatching, excluded) = exclusions(userId, pattern)
        return jdbc.sql("select count(*) from transactions t where t.user_id = :u and $MATCHES $notMatching")
            .params(excluded).param("u", userId).param("p", pattern).query(Int::class.java).single()
    }

    /**
     * Longer names that contain [pattern] belong to someone else: "swiggy"
     * must not swallow "swiggy instamart" (a built-in grocery brand) or the
     * user's own more specific rule. Returns the SQL to add and its params.
     */
    private fun exclusions(userId: Long, pattern: String): Pair<String, Map<String, Any>> {
        val others = jdbc.sql("select pattern from payee_rules where user_id = :u and pattern <> :p")
            .param("u", userId).param("p", pattern).query(String::class.java).list().filterNotNull()
        val longer = PayeeText.moreSpecific(pattern, BUILT_IN + others)
        val params = longer.mapIndexed { i, k -> "x$i" to "% $k%" }.toMap()
        return params.keys.joinToString("") { " and $NORMALIZED_SQL not like :$it" } to params
    }

    private fun toResponse(rs: java.sql.ResultSet, @Suppress("UNUSED_PARAMETER") row: Int) = PayeeRuleResponse(
        id = rs.getLong("id"),
        pattern = rs.getString("pattern"),
        categoryId = rs.getLong("category_id"),
        category = rs.getString("category"),
        subCategoryId = rs.getObject("sub_category_id") as Long?,
        subCategory = rs.getString("sub_category"),
        brand = rs.getString("brand"),
        updatedAt = rs.getTimestamp("updated_at").toLocalDateTime(),
    )

    companion object {
        private val BUILT_IN: List<String> = CategorizationService.keywords().map(PayeeText::normalize)

        const val MIN_PATTERN = 3
        const val MAX_PATTERN = 120

        /** SQL twin of [PayeeText.normalize], padded with spaces for word-start matching. */
        const val NORMALIZED_SQL =
            "(' ' || trim(regexp_replace(lower(coalesce(t.description, '')), '[^a-z0-9]+', ' ', 'g')) || ' ')"

        // :p is normalized (letters, digits, spaces), so it has no LIKE wildcards to escape.
        private const val MATCHES = "$NORMALIZED_SQL like ('% ' || :p || '%')"

        private const val SELECT_RULES = """
            select r.id, r.pattern, r.category_id, c.name as category, r.sub_category_id,
                   sc.name as sub_category, r.brand, r.updated_at
            from payee_rules r join categories c on c.id = r.category_id
            left join sub_categories sc on sc.id = r.sub_category_id"""
    }
}

@RestController
@RequestMapping("/api/payee-rules")
class PayeeRuleController(private val service: PayeeRuleService, private val currentUser: CurrentUserService) {

    @Operation(operationId = "listPayeeRules")
    @GetMapping
    fun list(): List<PayeeRuleResponse> = service.list(currentUser.getCurrentUserId())

    /** How many of the user's transactions a rule for this transaction's payee would recategorize. */
    @Operation(operationId = "previewPayeeRule")
    @GetMapping("/preview")
    fun preview(@RequestParam transactionId: Long, @RequestParam(required = false) pattern: String?): PayeeRulePreview =
        service.preview(currentUser.getCurrentUserId(), transactionId, pattern)

    /** Saves (or replaces) the rule for a payee and recategorizes all its transactions. */
    @Operation(operationId = "savePayeeRule")
    @PostMapping
    fun save(@Valid @RequestBody request: PayeeRuleRequest): PayeeRuleResult =
        service.save(currentUser.getCurrentUserId(), request)

    @Operation(operationId = "deletePayeeRule")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) = service.delete(currentUser.getCurrentUserId(), id)
}
