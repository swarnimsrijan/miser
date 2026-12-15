package com.miser.moneyTracker.ml

import com.miser.moneyTracker.TestJwtConfiguration
import com.miser.moneyTracker.TestcontainersConfiguration
import com.miser.moneyTracker.synthetic.SyntheticLedger
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.TestRestTemplate
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.time.YearMonth
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Synthetic statements go through the real pipeline (upload → parse →
 * categorize → reconcile) and the model-input series must match the
 * generator's ground truth exactly.
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class SpendingSeriesE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper

    private val ledger = SyntheticLedger(YearMonth.of(2024, 1), months = 14, seed = 7)

    @Test
    fun `series match the synthetic ground truth`() {
        val token = TestJwtConfiguration.token("kc-series", "series@test.com", "Series")
        val bankId = get(token, "/api/banks")[0]["id"].asLong()
        val accountId = post(token, "/api/accounts", mapOf("bankId" to bankId, "nickname" to "Main",
            "accountType" to "SAVINGS", "currency" to "INR"))["id"].asLong()
        val cardId = post(token, "/api/credit-cards", mapOf("bankId" to bankId, "cardName" to "Regalia",
            "currency" to "INR"))["id"].asLong()
        upload(token, "accountId", accountId, "bank.csv", ledger.bankCsv())
        upload(token, "creditCardId", cardId, "card.csv", ledger.cardCsv())

        val history = get(token, "/api/insights/series?months=14")
        val months = history["income"]["months"].list().map { YearMonth.parse(it.asText()) }
        assertEquals((0 until 14).map { ledger.start.plusMonths(it.toLong()) }, months, "zero-filled 14-month window")
        assertFalse(history["lastMonthPartial"].asBoolean())

        // Income: salary only (card payments are linked transfers, refunds are not income).
        val expectedIncome = months.map { ledger.expectedIncome()[it] ?: 0.0 }
        assertClose(expectedIncome, history["income"]["values"].list().map { it.asDouble() }, "income")

        // Every category, every month.
        val truth = ledger.expectedCategorySpend()
        val byLabel: Map<String, JsonNode> = buildMap { for (c in history["categories"].list()) put(c["label"].asText(), c) }
        assertEquals(truth.keys, byLabel.keys, "same categories")
        for ((category, perMonth) in truth) {
            val expected = months.map { (perMonth[it] ?: 0.0).coerceAtLeast(0.0) }
            assertClose(expected, byLabel.getValue(category)["values"].list().map { it.asDouble() }, category)
        }

        // Spending excludes the card-bill transfers: sum of categories, not of all debits.
        val expense = history["expense"]["values"].list().map { it.asDouble() }
        val categorySum = months.indices.map { i -> byLabel.values.sumOf { it["values"][i].asDouble() } }
        assertClose(categorySum, expense, "expense = sum of categories")
        val allDebits = ledger.transactions.filter { it.debit }.sumOf { it.amount }
        assertTrue(expense.sum() < allDebits - 10_000, "transfers are not counted as spending")

        // Festive spike is visible in the model input (Oct/Nov shopping above the yearly median).
        val shopping = byLabel.getValue("Shopping")["values"].list().map { it.asDouble() }
        val median = shopping.sorted()[shopping.size / 2]
        assertTrue(shopping[months.indexOf(YearMonth.of(2024, 10))] > median * 1.5, "festive spike")
    }

    private fun assertClose(expected: List<Double>, actual: List<Double>, what: String) {
        assertEquals(expected.size, actual.size, what)
        expected.zip(actual).forEachIndexed { i, (e, a) -> assertTrue(abs(e - a) < 0.011, "$what month $i: expected $e got $a") }
    }

    private fun upload(token: String, field: String, id: Long, name: String, csv: String) {
        val headers = auth(token).apply { contentType = MediaType.MULTIPART_FORM_DATA }
        val body = LinkedMultiValueMap<String, Any>().apply {
            add("file", object : ByteArrayResource(csv.toByteArray()) { override fun getFilename() = name })
            add(field, id.toString())
        }
        val r = rest.postForEntity("/api/statements/upload", HttpEntity(body, headers), String::class.java)
        assertEquals(HttpStatus.CREATED, r.statusCode, r.body)
    }

    private fun get(token: String, url: String): JsonNode {
        val r = rest.exchange(url, HttpMethod.GET, HttpEntity<Any>(auth(token)), String::class.java)
        assertEquals(HttpStatus.OK, r.statusCode, "$url -> ${r.body}")
        return json.readTree(r.body)
    }

    private fun post(token: String, url: String, body: Any): JsonNode {
        val headers = auth(token).apply { contentType = MediaType.APPLICATION_JSON }
        val r = rest.exchange(url, HttpMethod.POST, HttpEntity(body, headers), String::class.java)
        assertTrue(r.statusCode.is2xxSuccessful, "$url -> ${r.body}")
        return json.readTree(r.body)
    }

    private fun auth(token: String) = HttpHeaders().apply { setBearerAuth(token) }

    private fun JsonNode.list(): List<JsonNode> = (0 until size()).map { get(it) }
}
