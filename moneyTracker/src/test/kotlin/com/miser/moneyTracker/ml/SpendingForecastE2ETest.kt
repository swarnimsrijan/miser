package com.miser.moneyTracker.ml

import com.miser.moneyTracker.TestJwtConfiguration
import com.miser.moneyTracker.TestcontainersConfiguration
import com.miser.moneyTracker.synthetic.SyntheticLedger
import io.micrometer.core.instrument.MeterRegistry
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
import kotlin.test.assertTrue

/**
 * Uploads 24 months of synthetic statements, forecasts the next 3 and checks
 * them against the generator's months 25–27 (same seed, so the first 24 months
 * are identical).
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class SpendingForecastE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper
    @Autowired lateinit var registry: MeterRegistry

    private val start = YearMonth.of(2023, 1)
    private val ledger = SyntheticLedger(start, months = 24, seed = 11)
    private val future = SyntheticLedger(start, months = 27, seed = 11)

    @Test
    fun `forecast tracks the synthetic future and stays private`() {
        val token = TestJwtConfiguration.token("kc-forecast", "forecast@test.com", "Forecast")
        val bankId = get(token, "/api/banks")[0]["id"].asLong()
        val accountId = post(token, "/api/accounts", mapOf("bankId" to bankId, "nickname" to "Main",
            "accountType" to "SAVINGS", "currency" to "INR"))["id"].asLong()
        val cardId = post(token, "/api/credit-cards", mapOf("bankId" to bankId, "cardName" to "Regalia",
            "currency" to "INR"))["id"].asLong()
        upload(token, "accountId", accountId, "bank.csv", ledger.bankCsv())
        upload(token, "creditCardId", cardId, "card.csv", ledger.cardCsv())

        val f = get(token, "/api/predictions/spending?months=3")
        assertEquals(start.toString(), f["trainedFrom"].asText())
        assertEquals(ledger.end.toString(), f["trainedTo"].asText())
        assertEquals(24, f["historyMonths"].asInt())
        val horizon = (1..3).map { ledger.end.plusMonths(it.toLong()) }

        val expense = f["expense"]
        assertTrue(expense["model"].asText() in setOf("moving_average", "seasonal_naive", "holt_winters"), expense["model"].asText())
        assertTrue(expense["accuracy"]["backtestMonths"].asInt() >= 3)
        assertEquals(horizon.map { it.toString() }, expense["points"].list().map { it["month"].asText() })

        // Ground truth for months 25-27: the sum of category spend in the longer ledger.
        val truth = future.expectedCategorySpend()
        val actualSpend = horizon.map { m -> truth.values.sumOf { (it[m] ?: 0.0).coerceAtLeast(0.0) } }
        val points = expense["points"].list()
        val pctErrors = points.zip(actualSpend).map { (p, a) -> abs(p["amount"].asDouble() - a) / a }
        assertTrue(pctErrors.average() < 0.15, "spending forecast within 15% on average: $pctErrors")
        val inRange = points.zip(actualSpend).count { (p, a) -> a in p["low"].asDouble()..p["high"].asDouble() }
        assertTrue(inRange >= 2, "at least 2 of 3 actuals inside the 80% range ($inRange)")

        // Salary is steady apart from the yearly 8% raise in month 25: income within 10%.
        val salary = horizon.map { future.expectedIncome()[it] ?: 0.0 }
        f["income"]["points"].list().zip(salary).forEach { (p, a) ->
            assertTrue(abs(p["amount"].asDouble() - a) / a < 0.10, "income ${p["amount"]} vs $a")
        }

        // One forecast per category, labelled like the series endpoint.
        assertEquals(truth.keys, f["categories"].list().map { it["label"].asText() }.toSet())

        // Metrics were recorded (low-cardinality tags only).
        assertTrue((registry.find("miser.forecast.model.selected").counters().sumOf { it.count() }) >= 2 + truth.size)
        assertTrue(registry.find("miser.forecast.runs").tag("outcome", "ok").counters().isNotEmpty())

        // Another user sees nothing of this.
        val other = TestJwtConfiguration.token("kc-forecast-2", "forecast2@test.com", "Other")
        val empty = get(other, "/api/predictions/spending")
        assertEquals(0, empty["historyMonths"].asInt())
        assertEquals("no_data", empty["expense"]["model"].asText())
        assertEquals(0, empty["categories"].size())
        assertEquals(3, empty["expense"]["points"].size(), "default horizon")
    }

    @Test
    fun `requires a login`() {
        val r = rest.getForEntity("/api/predictions/spending", String::class.java)
        assertEquals(HttpStatus.UNAUTHORIZED, r.statusCode)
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
