package com.miser.moneyTracker.payee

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

/**
 * One payee paid by bank UPI and by card (made-up names): a rule set on one
 * transaction recategorizes all of them, applies to later imports, and stays
 * within the user's own data.
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class PayeeRulesE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper

    private val bankCsv = """
        Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
        01/03/2026,UPI-ACME FOODTECH PVT-acmefood@okbank-111,250.00,,9750.00
        02/03/2026,UPI-CORNER TEA STALL-tea@okbank-222,40.00,,9710.00
        05/03/2026,UPI-ACME FOODTECH PVT-acmefood@okbank-333,310.00,,9400.00
        06/03/2026,UPI-SWIGGY-swiggy@okbank-444,180.00,,9220.00
        07/03/2026,UPI-SWIGGY INSTAMART-instamart@okbank-555,640.00,,8580.00
    """.trimIndent()
    private val cardCsv = """
        Date,Description,Amount
        03/03/2026,Acme Foodtech,199.00
        04/03/2026,Example Books,500.00
    """.trimIndent()
    private val laterCardCsv = """
        Date,Description,Amount
        03/04/2026,ACME FOODTECH PVT LTD,420.00
    """.trimIndent()

    @Test
    fun `a payee rule recategorizes every payment method and later imports`() {
        val token = TestJwtConfiguration.token("kc-payee", "payee@test.com", "Payee")
        val other = TestJwtConfiguration.token("kc-payee-2", "payee2@test.com", "Other")
        val (accountId, cardId) = setUp(token)
        upload(token, "accountId", accountId, "bank.csv", bankCsv)
        upload(token, "creditCardId", cardId, "card.csv", cardCsv)
        val (otherAccount, _) = setUp(other)
        upload(other, "accountId", otherAccount, "bank.csv", bankCsv)

        val food = categoryId(token, "Food")
        val delivery = call(token, HttpMethod.GET, "/api/categories/$food/subcategories").json().list()
            .first { it["name"].asText() == "Delivery" }["id"].asLong()
        val cardTxn = transactions(token).first { it["description"].asText() == "Acme Foodtech" }

        val preview = call(token, HttpMethod.GET, "/api/payee-rules/preview?transactionId=${cardTxn["id"].asLong()}").json()
        assertEquals("acme foodtech", preview["pattern"].asText())
        assertEquals(3, preview["matchingTransactions"].asInt(), "two UPI payments and one card payment")

        val saved = call(token, HttpMethod.POST, "/api/payee-rules", mapOf(
            "transactionId" to cardTxn["id"].asLong(), "categoryId" to food, "subCategoryId" to delivery, "brand" to " Zomato ",
        )).json()
        assertEquals(3, saved["updatedTransactions"].asInt())
        assertEquals("Zomato", saved["rule"]["brand"].asText())
        assertEquals("Delivery", saved["rule"]["subCategory"].asText())

        val acme = transactions(token).filter { it["description"].asText().contains("acme", ignoreCase = true) }
        assertEquals(3, acme.size)
        for (t in acme) {
            assertEquals("Food", t["category"].asText(), t["description"].asText())
            assertEquals("Delivery", t["subCategory"].asText())
            assertEquals("Zomato", t["brand"].asText())
        }
        val tea = transactions(token).first { it["description"].asText().contains("TEA") }
        assertTrue(tea["brand"].isNull, "other payees untouched")

        // A later statement picks the rule up on import.
        upload(token, "creditCardId", cardId, "april.csv", laterCardCsv)
        val april = transactions(token).first { it["description"].asText() == "ACME FOODTECH PVT LTD" }
        assertEquals("Delivery", april["subCategory"].asText())
        assertEquals("Zomato", april["brand"].asText())

        // The other user's identical payments are not affected, and they can't see or delete the rule.
        transactions(other).filter { it["description"].asText().contains("ACME") }
            .forEach { assertTrue(it["brand"].isNull, "isolated per user") }
        assertEquals(0, call(other, HttpMethod.GET, "/api/payee-rules").json().size())
        val ruleId = saved["rule"]["id"].asLong()
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.DELETE, "/api/payee-rules/$ruleId", check = false).statusCode)
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.GET,
            "/api/payee-rules/preview?transactionId=${cardTxn["id"].asLong()}", check = false).statusCode)

        // "swiggy" doesn't swallow Swiggy Instamart (a built-in, more specific brand).
        val swiggy = transactions(token).first { it["description"].asText() == "UPI-SWIGGY-swiggy@okbank-444" }
        assertEquals(1, call(token, HttpMethod.GET, "/api/payee-rules/preview?transactionId=${swiggy["id"].asLong()}")
            .json()["matchingTransactions"].asInt())
        call(token, HttpMethod.POST, "/api/payee-rules", mapOf("transactionId" to swiggy["id"].asLong(),
            "categoryId" to food, "subCategoryId" to delivery, "brand" to "Swiggy"))
        val instamart = transactions(token).first { it["description"].asText().contains("INSTAMART") }
        assertEquals("Grocery", instamart["subCategory"].asText())
        assertTrue(instamart["brand"].isNull)
        call(token, HttpMethod.DELETE, "/api/payee-rules/" + call(token, HttpMethod.GET, "/api/payee-rules").json().list()
            .first { it["pattern"].asText() == "swiggy" }["id"].asLong())

        // Saving again for the same payee replaces the rule rather than adding one.
        val shopping = categoryId(token, "Shopping")
        call(token, HttpMethod.POST, "/api/payee-rules", mapOf("transactionId" to april["id"].asLong(),
            "categoryId" to shopping, "pattern" to "Acme Foodtech"))
        val rules = call(token, HttpMethod.GET, "/api/payee-rules").json()
        assertEquals(1, rules.size())
        assertEquals("Shopping", rules[0]["category"].asText())

        // Text that isn't in the transaction is rejected.
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/payee-rules", mapOf(
            "transactionId" to april["id"].asLong(), "categoryId" to shopping, "pattern" to "something else"), check = false).statusCode)

        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/payee-rules/$ruleId").statusCode)
        assertEquals(0, call(token, HttpMethod.GET, "/api/payee-rules").json().size())
    }

    private fun setUp(token: String): Pair<Long, Long> {
        val bankId = call(token, HttpMethod.GET, "/api/banks").json()[0]["id"].asLong()
        val accountId = call(token, HttpMethod.POST, "/api/accounts", mapOf("bankId" to bankId, "nickname" to "Main",
            "accountType" to "SAVINGS", "currency" to "INR")).json()["id"].asLong()
        val cardId = call(token, HttpMethod.POST, "/api/credit-cards", mapOf("bankId" to bankId, "cardName" to "Card",
            "currency" to "INR")).json()["id"].asLong()
        return accountId to cardId
    }

    private fun categoryId(token: String, name: String) =
        call(token, HttpMethod.GET, "/api/categories").json().list().first { it["name"].asText() == name }["id"].asLong()

    private fun transactions(token: String) = call(token, HttpMethod.GET, "/api/transactions?size=200").json()["content"].list()

    private fun upload(token: String, field: String, id: Long, name: String, csv: String) {
        val body = LinkedMultiValueMap<String, Any>().apply {
            add("file", object : ByteArrayResource(csv.toByteArray()) { override fun getFilename() = name })
            add(field, id.toString())
        }
        val headers = auth(token).apply { contentType = MediaType.MULTIPART_FORM_DATA }
        val r = rest.exchange("/api/statements/upload", HttpMethod.POST, HttpEntity(body, headers), String::class.java)
        assertTrue(r.statusCode.is2xxSuccessful, "upload $name -> ${r.statusCode} ${r.body}")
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
