package com.miser.moneyTracker.suggestions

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
import org.springframework.http.ResponseEntity
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Synthetic statements through the real pipeline, then the suggestions API:
 * ranking, evidence, feedback (dismiss hides, accept marks), validation and
 * isolation between users.
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class SuggestionsE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper
    @Autowired lateinit var registry: MeterRegistry

    private val ledger = SyntheticLedger(YearMonth.of(2024, 1), months = 14, seed = 5)

    @Test
    fun `suggestions are ranked, explained and respect feedback`() {
        val token = TestJwtConfiguration.token("kc-sugg", "sugg@test.com", "Sugg")
        val bankId = call(token, HttpMethod.GET, "/api/banks").json()[0]["id"].asLong()
        val accountId = call(token, HttpMethod.POST, "/api/accounts", mapOf("bankId" to bankId, "nickname" to "Main",
            "accountType" to "SAVINGS", "currency" to "INR")).json()["id"].asLong()
        val cardId = call(token, HttpMethod.POST, "/api/credit-cards", mapOf("bankId" to bankId, "cardName" to "Regalia",
            "currency" to "INR")).json()["id"].asLong()
        upload(token, "accountId", accountId, "bank.csv", ledger.bankCsv())
        upload(token, "creditCardId", cardId, "card.csv", ledger.cardCsv())
        // An off-track goal: far too much, too soon.
        call(token, HttpMethod.POST, "/api/goals", mapOf("name" to "House", "targetAmount" to 50_000_000,
            "targetDate" to LocalDate.now().plusMonths(6).toString()))

        val list = call(token, HttpMethod.GET, "/api/suggestions").json().list()
        val rules = list.map { it["rule"].asText() }.toSet()
        assertTrue("subscription_review" in rules, "subscriptions found: $rules")
        assertTrue("delivery_to_groceries" in rules, "delivery found: $rules")
        assertTrue("goal_gap" in rules, "goal found: $rules")
        assertFalse("budget_pace" in rules, "no budgets set")
        val scores = list.map { it["estimatedMonthlySaving"].asDouble() * it["confidence"].asDouble() }
        assertEquals(scores.sortedDescending(), scores, "ranked by saving × confidence")
        for (s in list) {
            assertTrue(s["evidence"].size() > 0, "evidence for ${s["key"]}")
            assertTrue(s["message"].asText().contains("₹"), s["message"].asText())
            assertTrue(s["status"].isNull || s["status"].isMissingNode)
        }

        // Dismiss one → hidden; accept another → shown as accepted.
        val dismissed = list.first { it["rule"].asText() == "subscription_review" }["key"].asText()
        val accepted = list.first { it["rule"].asText() == "delivery_to_groceries" }["key"].asText()
        assertEquals(HttpStatus.OK, feedback(token, dismissed, "DISMISSED").statusCode)
        assertEquals(HttpStatus.OK, feedback(token, accepted, "ACCEPTED").statusCode)
        val after = call(token, HttpMethod.GET, "/api/suggestions").json().list()
        assertFalse(after.any { it["key"].asText() == dismissed }, "dismissed is hidden")
        assertEquals("ACCEPTED", after.first { it["key"].asText() == accepted }["status"].asText())

        // Validation: unknown key 404, bad action 400.
        assertEquals(HttpStatus.NOT_FOUND, feedback(token, "subscription_review:not-a-thing", "DONE").statusCode)
        assertEquals(HttpStatus.BAD_REQUEST, feedback(token, accepted, "MAYBE").statusCode)

        // Another user can't see or touch these.
        val other = TestJwtConfiguration.token("kc-sugg-2", "sugg2@test.com", "Other")
        assertEquals(0, call(other, HttpMethod.GET, "/api/suggestions").json().size())
        assertEquals(HttpStatus.NOT_FOUND, feedback(other, accepted, "DISMISSED").statusCode)
        assertEquals("ACCEPTED", call(token, HttpMethod.GET, "/api/suggestions").json().list()
            .first { it["key"].asText() == accepted }["status"].asText())

        // Metrics, tagged by rule only.
        assertTrue(registry.find("miser.suggestions.generated").tag("rule", "goal_gap").counter()!!.count() >= 1)
        assertEquals(1.0, registry.find("miser.suggestions.feedback").tags("rule", "subscription_review", "action", "dismissed").counter()!!.count())
        assertTrue(registry.find("miser.suggestions.estimated.saving.rupees").summaries().isNotEmpty())

        assertEquals(HttpStatus.UNAUTHORIZED, rest.getForEntity("/api/suggestions", String::class.java).statusCode)
    }

    private fun feedback(token: String, key: String, action: String): ResponseEntity<String> =
        call(token, HttpMethod.POST, "/api/suggestions/$key/feedback", mapOf("action" to action), check = false)

    private fun upload(token: String, field: String, id: Long, name: String, csv: String) {
        val headers = auth(token).apply { contentType = MediaType.MULTIPART_FORM_DATA }
        val body = LinkedMultiValueMap<String, Any>().apply {
            add("file", object : ByteArrayResource(csv.toByteArray()) { override fun getFilename() = name })
            add(field, id.toString())
        }
        val r = rest.postForEntity("/api/statements/upload", HttpEntity(body, headers), String::class.java)
        assertEquals(HttpStatus.CREATED, r.statusCode, r.body)
    }

    private fun call(token: String, method: HttpMethod, url: String, body: Any? = null, check: Boolean = true): ResponseEntity<String> {
        val headers = auth(token).apply { if (body != null) contentType = MediaType.APPLICATION_JSON }
        val r = rest.exchange(url, method, HttpEntity(body, headers), String::class.java)
        if (check) assertTrue(r.statusCode.is2xxSuccessful, "$method $url -> ${r.statusCode} ${r.body}")
        return r
    }

    private fun ResponseEntity<String>.json(): JsonNode = json.readTree(body)

    private fun auth(token: String) = HttpHeaders().apply { setBearerAuth(token) }

    private fun JsonNode.list(): List<JsonNode> = (0 until size()).map { get(it) }
}
