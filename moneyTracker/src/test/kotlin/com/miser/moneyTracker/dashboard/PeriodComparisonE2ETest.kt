package com.miser.moneyTracker.dashboard

import com.miser.moneyTracker.TestJwtConfiguration
import com.miser.moneyTracker.TestcontainersConfiguration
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
import org.springframework.http.ResponseEntity
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Period comparisons and the any-range timeline, on a made-up statement with known totals. */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class PeriodComparisonE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper

    // Oct 1–10: food 500, commute 100. Nov 1–10: food 800, salary 50000. Nov 11–30: commute 300.
    private val csv = """
        Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
        05/10/2026,UPI-SWIGGY-swiggy@okbank-1,500.00,,99500.00
        06/10/2026,UPI-UBER INDIA-uber@okbank-2,100.00,,99400.00
        03/11/2026,UPI-ZOMATO-zomato@okbank-3,800.00,,98600.00
        07/11/2026,NEFT SALARY EXAMPLE CORP,,50000.00,148600.00
        20/11/2026,UPI-UBER INDIA-uber@okbank-4,300.00,,148300.00
    """.trimIndent()

    @Test
    fun `month so far, category changes, history and timeline`() {
        val token = TestJwtConfiguration.token("kc-compare", "compare@test.com", "Compare")
        val other = TestJwtConfiguration.token("kc-compare-2", "compare2@test.com", "Other")
        val bank = call(token, HttpMethod.GET, "/api/banks").json()[0]["id"].asLong()
        val account = call(token, HttpMethod.POST, "/api/accounts", mapOf(
            "bankId" to bank, "nickname" to "Main", "accountType" to "SAVINGS", "currency" to "INR",
        )).json()["id"].asLong()
        upload(token, account)

        // Nov 1–10 against Oct 1–10.
        val mom = call(token, HttpMethod.GET, "/api/dashboard/compare?period=MONTH&date=2026-11-10").json()
        assertEquals("2026-11-01", mom["current"]["from"].asText())
        assertEquals("2026-10-10", mom["previous"]["to"].asText())
        assertMoney(800, mom["current"]["spent"]); assertMoney(600, mom["previous"]["spent"])
        assertMoney(50000, mom["current"]["income"])
        assertMoney(200, mom["spentChange"]["amount"])
        assertEquals(33.3, mom["spentChange"]["percent"].asDouble())
        assertTrue(mom["incomeChange"]["percent"].isNull, "nothing came in before, so no percent")

        val byCat = mom["categories"].list().associateBy { it["category"].asText() }
        assertMoney(800, byCat.getValue("Food")["current"]); assertMoney(500, byCat.getValue("Food")["previous"])
        assertEquals(60.0, byCat.getValue("Food")["change"]["percent"].asDouble())
        // Commute was spent on only before: it still shows, as a drop to zero.
        assertMoney(0, byCat.getValue("Commute")["current"]); assertEquals(-100.0, byCat.getValue("Commute")["change"]["percent"].asDouble())
        assertEquals("Food", mom["categories"][0]["category"].asText(), "biggest current spend first")
        val delivery = byCat.getValue("Food")["subCategories"].list().first { it["subCategory"].asText() == "Delivery" }
        assertMoney(800, delivery["current"])

        // A finished month against the whole previous one.
        val full = call(token, HttpMethod.GET, "/api/dashboard/compare?period=MONTH&date=2026-11-30").json()
        assertEquals("2026-10-31", full["previous"]["to"].asText())
        assertMoney(1100, full["current"]["spent"])
        val history = full["history"].list()
        assertEquals(7, history.size)
        assertEquals("2026-11-01", history.last()["from"].asText())
        assertMoney(1100, history.last()["spent"]); assertMoney(600, history[history.size - 2]["spent"])

        // Year so far: nothing last year.
        val yoy = call(token, HttpMethod.GET, "/api/dashboard/compare?period=YEAR&date=2026-11-30").json()
        assertMoney(1700, yoy["current"]["spent"]); assertTrue(yoy["spentChange"]["percent"].isNull)

        // Any range, in steps that fit it.
        val days = call(token, HttpMethod.GET, "/api/dashboard/timeline?from=2026-11-01&to=2026-11-30").json()
        assertEquals("DAY", days["granularity"].asText())
        assertEquals(30, days["buckets"].size())
        assertMoney(800, days["buckets"][2]["spent"])
        val months = call(token, HttpMethod.GET, "/api/dashboard/timeline?from=2025-12-15&to=2026-11-30").json()
        assertEquals("WEEK", months["granularity"].asText())
        assertEquals("2025-12-15", months["buckets"][0]["from"].asText(), "the first step is clipped to the range")
        assertMoney(1700, months["buckets"].list().fold(java.math.BigDecimal.ZERO) { s, b -> s + b["spent"].decimalValue() }.let { json.valueToTree(it) })
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.GET, "/api/dashboard/timeline?from=2026-11-30&to=2026-11-01", check = false).statusCode)

        // Another user sees none of it.
        val theirs = call(other, HttpMethod.GET, "/api/dashboard/compare?period=MONTH&date=2026-11-10").json()
        assertMoney(0, theirs["current"]["spent"]); assertTrue(theirs["categories"].isEmpty)
    }

    private fun assertMoney(expected: Int, node: JsonNode) =
        assertEquals(0, node.decimalValue().compareTo(java.math.BigDecimal(expected)), "expected $expected, got $node")

    private fun upload(token: String, accountId: Long) {
        val body = LinkedMultiValueMap<String, Any>().apply {
            add("file", object : ByteArrayResource(csv.toByteArray()) { override fun getFilename() = "bank.csv" })
            add("accountId", accountId.toString())
        }
        val headers = HttpHeaders().apply { setBearerAuth(token); contentType = MediaType.MULTIPART_FORM_DATA }
        val r = rest.exchange("/api/statements/upload", HttpMethod.POST, HttpEntity(body, headers), String::class.java)
        assertTrue(r.statusCode.is2xxSuccessful, "upload -> ${r.statusCode} ${r.body}")
    }

    private fun call(token: String, method: HttpMethod, url: String, body: Any? = null, check: Boolean = true): ResponseEntity<String> {
        val headers = HttpHeaders().apply { setBearerAuth(token); if (body != null) contentType = MediaType.APPLICATION_JSON }
        val r = rest.exchange(url, method, HttpEntity(body, headers), String::class.java)
        if (check) assertTrue(r.statusCode.is2xxSuccessful, "$method $url -> ${r.statusCode} ${r.body}")
        return r
    }

    private fun ResponseEntity<String>.json(): JsonNode = json.readTree(body)

    private fun JsonNode.list(): List<JsonNode> = (0 until size()).map { get(it) }
}
