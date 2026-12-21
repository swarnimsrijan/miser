package com.miser.moneyTracker.user

import com.miser.moneyTracker.storage.StatementStorage
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import org.slf4j.LoggerFactory
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.ObjectMapper
import java.io.ByteArrayOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Everything stored about the signed-in user as a ZIP: JSON per entity plus
 * transactions.csv for spreadsheets, and optionally the original statement
 * files. Supports data-portability requests (e.g. India's DPDP Act) and the
 * store privacy disclosures.
 */
@Service
class DataExportService(
    private val jdbc: JdbcClient,
    private val storage: StatementStorage,
    private val currentUser: CurrentUserService,
    private val json: ObjectMapper,
    private val metrics: com.miser.moneyTracker.metrics.MiserMetrics,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional(readOnly = true)
    fun export(includeFiles: Boolean): ByteArray {
        val userId = currentUser.getCurrentUserId()
        val sections = linkedMapOf(
            "profile.json" to rows("select id, email, name, created_at from users where id = :u", userId),
            "accounts.json" to rows(
                """select a.id, b.name as bank, a.nickname, a.account_number_masked, a.account_type, a.currency,
                          a.status, a.created_at
                   from accounts a join banks b on b.id = a.bank_id where a.user_id = :u order by a.id""", userId),
            "credit_cards.json" to rows(
                """select c.id, b.name as bank, c.card_name, c.masked_number, c.credit_limit, c.billing_date,
                          c.due_date, c.currency, c.status, c.created_at
                   from credit_cards c join banks b on b.id = c.bank_id where c.user_id = :u order by c.id""", userId),
            "statements.json" to rows(
                """select id, account_id, credit_card_id, statement_type, status, issuer, parser_layout,
                          from_date, to_date, uploaded_at
                   from statements where user_id = :u order by id""", userId),
            "budgets.json" to rows(
                """select c.name as category, b.monthly_limit, b.alert_threshold_percent, b.created_at
                   from budgets b join categories c on c.id = b.category_id where b.user_id = :u order by c.name""", userId),
            "goals.json" to rows(
                """select id, name, target_amount, saved_amount, target_date, priority, status, created_at
                   from savings_goals where user_id = :u order by id""", userId),
            "goal_contributions.json" to rows(
                """select gc.goal_id, gc.amount, gc.note, gc.created_at
                   from goal_contributions gc join savings_goals g on g.id = gc.goal_id
                   where g.user_id = :u order by gc.id""", userId),
            "payee_rules.json" to rows(
                """select r.pattern, c.name as category, sc.name as sub_category, r.brand, r.created_at, r.updated_at
                   from payee_rules r join categories c on c.id = r.category_id
                   left join sub_categories sc on sc.id = r.sub_category_id
                   where r.user_id = :u order by r.pattern""", userId),
            "upi_ids.json" to rows(
                """select handle, app, account_id, credit_card_id, created_at
                   from upi_ids where user_id = :u order by handle""", userId),
            "suggestion_feedback.json" to rows(
                """select suggestion_key, rule, action, updated_at
                   from suggestion_feedback where user_id = :u order by updated_at""", userId),
        )
        val transactions = rows(
            """select t.id, t.transaction_date, t.description, m.name as merchant, c.name as category,
                      sc.name as sub_category, t.brand, t.payment_method, t.amount, t.transaction_type, t.balance, t.currency, t.reference,
                      t.is_transfer, t.account_id, t.credit_card_id, t.statement_id
               from transactions t
               left join merchants m on m.id = t.merchant_id
               left join categories c on c.id = t.category_id
               left join sub_categories sc on sc.id = t.sub_category_id
               where t.user_id = :u order by t.transaction_date, t.id""", userId)

        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            fun entry(name: String, bytes: ByteArray) {
                zip.putNextEntry(ZipEntry(name)); zip.write(bytes); zip.closeEntry()
            }
            entry("README.txt", readme().toByteArray(StandardCharsets.UTF_8))
            sections.forEach { (name, data) -> entry(name, json.writerWithDefaultPrettyPrinter().writeValueAsBytes(data)) }
            entry("transactions.json", json.writerWithDefaultPrettyPrinter().writeValueAsBytes(transactions))
            entry("transactions.csv", csv(transactions))
            if (includeFiles) {
                jdbc.sql("select id, file_url from statements where user_id = :u and file_url is not null order by id").param("u", userId)
                    .query { rs, _ -> rs.getLong(1) to rs.getString(2) }.list()
                    .forEach { (id, key) ->
                        try {
                            entry("statement-files/$id-${originalName(key)}", storage.load(key))
                        } catch (e: RuntimeException) {
                            log.warn("Export: statement file {} unavailable: {}", id, e.message)
                        }
                    }
            }
        }
        return out.toByteArray()
    }

    /** Storage keys look like "<userId>/<uuid>-<original name>". */
    private fun originalName(key: String): String =
        key.substringAfterLast('/').replaceFirst(Regex("^[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}-"), "")

    private fun rows(sql: String, userId: Long): List<Map<String, Any?>> =
        jdbc.sql(sql).param("u", userId).query().listOfRows().map { row -> row.mapValues { (_, v) -> plain(v) } }

    /** JDBC temporal types → ISO strings so JSON and CSV read naturally. */
    private fun plain(value: Any?): Any? = when (value) {
        is java.sql.Date -> value.toLocalDate().toString()
        is java.sql.Timestamp -> value.toLocalDateTime().toString()
        else -> value
    }

    private fun csv(rows: List<Map<String, Any?>>): ByteArray {
        val out = ByteArrayOutputStream()
        val headers = rows.firstOrNull()?.keys?.toTypedArray() ?: arrayOf("id")
        CSVPrinter(OutputStreamWriter(out, StandardCharsets.UTF_8), CSVFormat.DEFAULT.builder().setHeader(*headers).build())
            .use { printer -> rows.forEach { printer.printRecord(it.values) } }
        return out.toByteArray()
    }

    private fun readme() = """
        Miser data export (${LocalDate.now()})

        profile.json             your account
        accounts.json            bank accounts
        credit_cards.json        credit cards
        statements.json          uploaded statements (metadata)
        transactions.json/.csv   all transactions; is_transfer = moved between your own accounts
        budgets.json             monthly category budgets
        goals.json               savings goals
        goal_contributions.json  money added to / withdrawn from goals
        upi_ids.json             your UPI IDs and what each pays from
        payee_rules.json         your "this payee is always this category" rules
        suggestion_feedback.json savings suggestions you accepted, dismissed or marked done
        statement-files/         original uploaded files (only if requested)
    """.trimIndent() + "\n"
}

@RestController
@RequestMapping("/api/me/export")
class DataExportController(private val export: DataExportService) {

    /** Download all your data as a ZIP. `includeFiles=true` adds the original statement files. */
    @GetMapping(produces = ["application/zip"])
    @ApiResponse(responseCode = "200", description = "ZIP archive",
        content = [Content(mediaType = "application/zip", schema = Schema(type = "string", format = "binary"))])
    fun download(@RequestParam(defaultValue = "false") includeFiles: Boolean): ResponseEntity<ByteArray> =
        ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/zip"))
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename("miser-export-${LocalDate.now()}.zip").build().toString())
            .header(HttpHeaders.CACHE_CONTROL, "no-store")
            .body(export.export(includeFiles))
}
