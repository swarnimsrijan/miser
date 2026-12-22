package com.miser.moneyTracker.dashboard

import com.miser.moneyTracker.service.CurrentUserService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

enum class SourceType { ACCOUNT, CARD }

/** What a source is, for icons and grouping: a bank account, a wallet or a credit card. */
enum class SourceKind { BANK, WALLET, CARD }

/** A bank account or credit card. [key] is "ACCOUNT-3" / "CARD-7". */
data class SpendSource(
    val key: String,
    val type: SourceType,
    val kind: SourceKind,
    val id: Long,
    val name: String,
    val bank: String?,
    val masked: String?,
    val spent: BigDecimal,
    val received: BigDecimal,
    val transactionCount: Long,
)

data class UpiHandle(val id: Long, val handle: String, val app: String?)

/**
 * UPI spend from one account or card, with the UPI IDs linked to it. Statements
 * don't say which of several UPI IDs on one account was used, so they share it.
 */
data class UpiSourceSpend(
    val sourceKey: String,
    val sourceName: String,
    val spent: BigDecimal,
    val transactionCount: Long,
    val upiIds: List<UpiHandle>,
)

data class MethodSpend(val method: String, val spent: BigDecimal, val transactionCount: Long)

data class BrandSpend(val brand: String, val spent: BigDecimal, val transactionCount: Long)

data class SubCategorySpend(
    val subCategoryId: Long?,
    val subCategory: String,
    val spent: BigDecimal,
    val transactionCount: Long,
    val brands: List<BrandSpend>,
)

data class CategoryBreakdown(
    val categoryId: Long?,
    val category: String,
    val spent: BigDecimal,
    val transactionCount: Long,
    val subCategories: List<SubCategorySpend>,
)

/** Spending in a period, sliced every way the home screen shows it. Transfers between own accounts are left out. */
data class SpendingBreakdown(
    val from: LocalDate,
    val to: LocalDate,
    val totalSpent: BigDecimal,
    val sources: List<SpendSource>,
    val methods: List<MethodSpend>,
    val upi: List<UpiSourceSpend>,
    val categories: List<CategoryBreakdown>,
)

data class SourceMonthSpend(val key: String, val spent: BigDecimal)

data class MonthSourceSpend(val month: String, val spent: BigDecimal, val sources: List<SourceMonthSpend>)

/** Spend per month, split by account/card; [sources] lists every account and card, even without spend. */
data class MonthlyBySource(val sources: List<SpendSource>, val months: List<MonthSourceSpend>)

@Service
class SpendingBreakdownService(private val jdbc: JdbcClient) {

    @Transactional(readOnly = true)
    fun breakdown(userId: Long, from: LocalDate, to: LocalDate): SpendingBreakdown {
        val sources = sources(userId, from, to)
        val methods = jdbc.sql(
            """
            select coalesce(t.payment_method, 'OTHER') as method, sum(t.amount) as spent, count(*) as n
            from transactions t
            where t.user_id = :u and $SPEND
            group by 1 order by 2 desc
            """
        ).params(range(userId, from, to)).query { rs, _ ->
            MethodSpend(rs.getString("method"), rs.getBigDecimal("spent"), rs.getLong("n"))
        }.list()

        data class Row(val catId: Long?, val cat: String, val subId: Long?, val sub: String?, val brand: String?,
                       val spent: BigDecimal, val n: Long)
        val rows = jdbc.sql(
            """
            select c.id as cat_id, coalesce(c.name, 'Uncategorized') as cat, sc.id as sub_id, sc.name as sub,
                   t.brand, sum(t.amount) as spent, count(*) as n
            from transactions t
            left join categories c on c.id = t.category_id
            left join sub_categories sc on sc.id = t.sub_category_id
            where t.user_id = :u and $SPEND
            group by c.id, c.name, sc.id, sc.name, t.brand
            """
        ).params(range(userId, from, to)).query { rs, _ ->
            Row(rs.getObject("cat_id") as Long?, rs.getString("cat"), rs.getObject("sub_id") as Long?, rs.getString("sub"),
                rs.getString("brand"), rs.getBigDecimal("spent"), rs.getLong("n"))
        }.list()

        val categories = rows.groupBy { it.catId to it.cat }.map { (cat, catRows) ->
            val subs = catRows.groupBy { it.subId to (it.sub ?: "No subcategory") }.map { (sub, subRows) ->
                SubCategorySpend(
                    subCategoryId = sub.first,
                    subCategory = sub.second,
                    spent = subRows.sumOf { it.spent },
                    transactionCount = subRows.sumOf { it.n },
                    brands = subRows.filter { it.brand != null }
                        .map { BrandSpend(it.brand!!, it.spent, it.n) }
                        .sortedByDescending { it.spent },
                )
            }.sortedByDescending { it.spent }
            CategoryBreakdown(cat.first, cat.second, catRows.sumOf { it.spent }, catRows.sumOf { it.n }, subs)
        }.sortedByDescending { it.spent }

        return SpendingBreakdown(from, to, categories.sumOf { it.spent }, sources, methods, upi(userId, from, to, sources), categories)
    }

    /** UPI spend per account/card, plus every source that has a UPI ID even if nothing was spent. */
    private fun upi(userId: Long, from: LocalDate, to: LocalDate, sources: List<SpendSource>): List<UpiSourceSpend> {
        val spend = jdbc.sql(
            """
            select $SOURCE_KEY as k, sum(t.amount) as spent, count(*) as n
            from transactions t
            where t.user_id = :u and $SPEND and t.payment_method = 'UPI'
            group by 1
            """
        ).params(range(userId, from, to)).query { rs, _ -> rs.getString("k") to (rs.getBigDecimal("spent") to rs.getLong("n")) }
            .list().toMap()
        val handles = jdbc.sql(
            """
            select id, handle, app, case when account_id is not null then 'ACCOUNT-' || account_id else 'CARD-' || credit_card_id end as k
            from upi_ids where user_id = :u order by handle
            """
        ).param("u", userId).query { rs, _ -> rs.getString("k") to UpiHandle(rs.getLong("id"), rs.getString("handle"), rs.getString("app")) }
            .list().groupBy({ it.first }, { it.second })
        val names = sources.associate { it.key to it.name }
        return (spend.keys + handles.keys).distinct().mapNotNull { key ->
            val name = names[key] ?: return@mapNotNull null
            val (spent, n) = spend[key] ?: (BigDecimal.ZERO to 0L)
            UpiSourceSpend(key, name, spent, n, handles[key].orEmpty())
        }.sortedWith(compareByDescending<UpiSourceSpend> { it.spent }.thenBy { it.sourceName })
    }

    @Transactional(readOnly = true)
    fun monthlyBySource(userId: Long, months: Int, today: LocalDate = LocalDate.now()): MonthlyBySource {
        val last = YearMonth.from(today)
        val first = last.minusMonths((months - 1).toLong())
        val from = first.atDay(1)
        val to = last.atEndOfMonth()
        val cells = jdbc.sql(
            """
            select extract(year from t.transaction_date)::int as y, extract(month from t.transaction_date)::int as m,
                   $SOURCE_KEY as k,
                   sum(t.amount) as spent
            from transactions t
            where t.user_id = :u and $SPEND
            group by 1, 2, 3
            """
        ).params(range(userId, from, to)).query { rs, _ ->
            Triple(YearMonth.of(rs.getInt("y"), rs.getInt("m")), rs.getString("k"), rs.getBigDecimal("spent"))
        }.list()
        val byMonth = cells.groupBy { it.first }
        val list = generateSequence(first) { it.plusMonths(1) }.takeWhile { it <= last }.map { ym ->
            val parts = byMonth[ym].orEmpty().map { SourceMonthSpend(it.second, it.third) }.sortedByDescending { it.spent }
            MonthSourceSpend(ym.toString(), parts.sumOf { it.spent }, parts)
        }.toList()
        return MonthlyBySource(sources(userId, from, to), list)
    }

    /** Every account and card of the user with its spend in the period, biggest first. */
    private fun sources(userId: Long, from: LocalDate, to: LocalDate): List<SpendSource> = jdbc.sql(
        """
        select 'ACCOUNT' as type, b.kind as kind, a.id, coalesce(nullif(trim(a.nickname), ''), b.name) as name, b.name as bank,
               a.account_number_masked as masked,
               coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0) as spent,
               coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0) as received,
               count(t.id) filter (where t.transaction_type = 'DEBIT') as n
        from accounts a join banks b on b.id = a.bank_id
        left join transactions t on t.account_id = a.id and t.is_transfer = false
             and t.transaction_date between :from and :to
        where a.user_id = :u
        group by a.id, a.nickname, b.name, b.kind, a.account_number_masked
        union all
        select 'CARD', 'CARD', c.id, coalesce(nullif(trim(c.card_name), ''), b.name), b.name, c.masked_number,
               coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0),
               coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0),
               count(t.id) filter (where t.transaction_type = 'DEBIT')
        from credit_cards c join banks b on b.id = c.bank_id
        left join transactions t on t.credit_card_id = c.id and t.is_transfer = false
             and t.transaction_date between :from and :to
        where c.user_id = :u
        group by c.id, c.card_name, b.name, c.masked_number
        """
    ).params(range(userId, from, to)).query { rs, _ ->
        val type = SourceType.valueOf(rs.getString("type"))
        val id = rs.getLong("id")
        SpendSource("$type-$id", type, SourceKind.valueOf(rs.getString("kind")), id, rs.getString("name"), rs.getString("bank"), rs.getString("masked"),
            rs.getBigDecimal("spent"), rs.getBigDecimal("received"), rs.getLong("n"))
    }.list().sortedWith(compareByDescending<SpendSource> { it.spent }.thenBy { it.name })

    private fun range(userId: Long, from: LocalDate, to: LocalDate) = mapOf("u" to userId, "from" to from, "to" to to)

    companion object {
        private const val SOURCE_KEY =
            "case when t.account_id is not null then 'ACCOUNT-' || t.account_id else 'CARD-' || t.credit_card_id end"

        /** Money out in the period, excluding transfers between the user's own accounts. */
        private const val SPEND =
            "t.transaction_type = 'DEBIT' and t.is_transfer = false and t.transaction_date between :from and :to"
    }
}

@RestController
@RequestMapping("/api/dashboard")
class SpendingBreakdownController(
    private val service: SpendingBreakdownService,
    private val currentUser: CurrentUserService,
) {
    /** Spend by account/card, payment method and category › subcategory › brand (default: this month). */
    @Operation(operationId = "spendingBreakdown")
    @GetMapping("/breakdown")
    fun breakdown(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate?,
    ): SpendingBreakdown {
        val start = from ?: YearMonth.now().atDay(1)
        val end = to ?: LocalDate.now()
        require(!end.isBefore(start)) { "to must not be before from" }
        return service.breakdown(currentUser.getCurrentUserId(), start, end)
    }

    /** Spend per month for the last [months] months, split by account and card. */
    @Operation(operationId = "monthlyBySource")
    @GetMapping("/monthly-by-source")
    fun monthlyBySource(@RequestParam(defaultValue = "12") months: Int): MonthlyBySource {
        require(months in 1..36) { "months must be between 1 and 36" }
        return service.monthlyBySource(currentUser.getCurrentUserId(), months)
    }
}
