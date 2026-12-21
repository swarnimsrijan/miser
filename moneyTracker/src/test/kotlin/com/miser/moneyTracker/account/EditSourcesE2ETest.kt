package com.miser.moneyTracker.account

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
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Editing the things Accounts & cards lists: a bank account, a wallet, a credit
 * card and a UPI ID can each be corrected after the fact, and one user can never
 * edit another's. Names here are made up.
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class EditSourcesE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper

    @Test
    fun `accounts, cards and UPI IDs can be edited by their owner only`() {
        val token = TestJwtConfiguration.token("kc-edit", "edit@test.com", "Edit")
        val other = TestJwtConfiguration.token("kc-edit-2", "edit2@test.com", "Other")

        val banks = call(token, HttpMethod.GET, "/api/banks").json().list()
        val bank = banks.first { it["kind"].asText() == "BANK" }["id"].asLong()
        val otherBank = banks.last { it["kind"].asText() == "BANK" }["id"].asLong()
        val wallet = banks.first { it["kind"].asText() == "WALLET" }["id"].asLong()

        val accountId = call(token, HttpMethod.POST, "/api/accounts", mapOf(
            "bankId" to bank, "nickname" to "Salry", "accountType" to "SAVINGS", "currency" to "INR",
        )).json()["id"].asLong()
        val cardId = call(token, HttpMethod.POST, "/api/credit-cards", mapOf(
            "bankId" to bank, "cardName" to "Everyday", "currency" to "INR",
        )).json()["id"].asLong()

        // A typo in the nickname, the wrong bank and the wrong type, all corrected at once.
        val account = call(token, HttpMethod.PUT, "/api/accounts/$accountId", mapOf(
            "bankId" to otherBank, "nickname" to "Salary", "accountNumberMasked" to "XXXX4321",
            "accountType" to "SALARY", "currency" to "INR",
        )).json()
        assertEquals("Salary", account["nickname"].asText())
        assertEquals("SALARY", account["accountType"].asText())
        assertEquals("XXXX4321", account["accountNumberMasked"].asText())
        assertEquals(otherBank, account["bankId"].asLong())
        assertEquals("ACTIVE", account["status"].asText(), "status is untouched when not sent")

        val card = call(token, HttpMethod.PUT, "/api/credit-cards/$cardId", mapOf(
            "bankId" to bank, "cardName" to "Everyday Rewards", "maskedNumber" to "XXXX1111",
            "creditLimit" to 150000, "billingDate" to 5, "dueDate" to 25, "currency" to "INR", "status" to "closed",
        )).json()
        assertEquals("Everyday Rewards", card["cardName"].asText())
        assertEquals(5, card["billingDate"].asInt())
        assertEquals(25, card["dueDate"].asInt())
        assertEquals("CLOSED", card["status"].asText(), "status is normalised")

        // The edit sticks: the list shows the corrected values.
        val listed = call(token, HttpMethod.GET, "/api/credit-cards").json().list().first { it["id"].asLong() == cardId }
        assertEquals("Everyday Rewards", listed["cardName"].asText())

        // A UPI ID can be re-pointed from the account to the card.
        val upiId = call(token, HttpMethod.POST, "/api/upi-ids", mapOf(
            "handle" to "Someone@okbank", "app" to "PhonePe", "accountId" to accountId,
        )).json().let {
            assertEquals("someone@okbank", it["handle"].asText(), "handles are stored lower-case")
            it["id"].asLong()
        }
        val moved = call(token, HttpMethod.PUT, "/api/upi-ids/$upiId", mapOf(
            "handle" to "someone.else@okbank", "app" to "CRED", "creditCardId" to cardId,
        )).json()
        assertEquals("someone.else@okbank", moved["handle"].asText())
        assertEquals("CRED", moved["app"].asText())
        assertEquals("CARD-$cardId", moved["sourceKey"].asText())
        assertNull(moved["accountId"].takeUnless { it.isNull }, "no longer paid from the account")

        // A wallet provider can't become a credit card, and a bank can't become a wallet account.
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/credit-cards/$cardId", mapOf(
            "bankId" to wallet, "cardName" to "Everyday Rewards", "currency" to "INR",
        ), check = false).statusCode)
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/accounts/$accountId", mapOf(
            "bankId" to otherBank, "accountType" to "WALLET", "currency" to "INR",
        ), check = false).statusCode)
        // A wallet provider always makes a wallet, whatever type is sent.
        val asWallet = call(token, HttpMethod.PUT, "/api/accounts/$accountId", mapOf(
            "bankId" to wallet, "nickname" to "Wallet", "accountType" to "SAVINGS", "currency" to "INR",
        )).json()
        assertEquals("WALLET", asWallet["accountType"].asText())
        assertEquals("WALLET", asWallet["bankKind"].asText())

        // Nonsense is refused.
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/accounts/$accountId", mapOf(
            "bankId" to wallet, "accountType" to "WALLET", "currency" to "INR", "status" to "sold",
        ), check = false).statusCode)
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.PUT, "/api/upi-ids/$upiId", mapOf(
            "handle" to "someone.else@okbank", "accountId" to accountId, "creditCardId" to cardId,
        ), check = false).statusCode, "exactly one source")

        // Another user can neither edit nor even see these.
        for ((url, body) in listOf(
            "/api/accounts/$accountId" to mapOf("bankId" to bank, "accountType" to "SAVINGS", "currency" to "INR"),
            "/api/credit-cards/$cardId" to mapOf("bankId" to bank, "cardName" to "Theirs", "currency" to "INR"),
            "/api/upi-ids/$upiId" to mapOf("handle" to "theirs@okbank", "accountId" to accountId),
        )) {
            assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.PUT, url, body, check = false).statusCode, url)
        }
        assertTrue(call(token, HttpMethod.GET, "/api/accounts").json().list().any { it["id"].asLong() == accountId })
    }

    @Test
    fun `deleting a card takes its statements, transactions and UPI IDs, and frees the bank side of its bill payment`() {
        val token = TestJwtConfiguration.token("kc-del-src", "delsrc@test.com", "Del")
        val other = TestJwtConfiguration.token("kc-del-src-2", "delsrc2@test.com", "Other")
        val bank = call(token, HttpMethod.GET, "/api/banks").json().list().first { it["kind"].asText() == "BANK" }["id"].asLong()
        val accountId = call(token, HttpMethod.POST, "/api/accounts", mapOf(
            "bankId" to bank, "nickname" to "Main", "accountType" to "SAVINGS", "currency" to "INR",
        )).json()["id"].asLong()
        val cardId = call(token, HttpMethod.POST, "/api/credit-cards", mapOf(
            "bankId" to bank, "cardName" to "Old card", "currency" to "INR",
        )).json()["id"].asLong()
        call(token, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "old@okcard", "creditCardId" to cardId))
        upload(token, "creditCardId", cardId, "card.csv", """
            Date,Description,Amount
            03/03/2026,Example Books,1000.00
            20/03/2026,PAYMENT RECEIVED THANK YOU,-1000.00
        """.trimIndent())
        upload(token, "accountId", accountId, "bank.csv", """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            19/03/2026,CC PAYMENT EXAMPLE CARD,1000.00,,9000.00
            21/03/2026,UPI-CORNER SHOP-shop@okbank-1,80.00,,8920.00
        """.trimIndent())
        val billPaid = { txns(token).first { it["description"].asText().startsWith("CC PAYMENT") } }
        assertTrue(billPaid()["transfer"].asBoolean(), "paired with the card's payment")

        // Another user can't see or delete it.
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.GET, "/api/credit-cards/$cardId/usage", check = false).statusCode)
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.DELETE, "/api/credit-cards/$cardId", check = false).statusCode)

        val usage = call(token, HttpMethod.GET, "/api/credit-cards/$cardId/usage").json()
        assertEquals(1, usage["statements"].asInt())
        assertEquals(2, usage["transactions"].asInt())
        assertEquals(1, usage["upiIds"].asInt())

        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/credit-cards/$cardId").statusCode)
        assertTrue(call(token, HttpMethod.GET, "/api/credit-cards").json().isEmpty)
        assertTrue(call(token, HttpMethod.GET, "/api/upi-ids").json().isEmpty)
        assertEquals(1, call(token, HttpMethod.GET, "/api/statements").json().size(), "only the bank statement is left")
        assertEquals(2, txns(token).size, "the card's two transactions are gone")
        // With the card gone, the bill payment is money that left the bank again.
        assertTrue(!billPaid()["transfer"].asBoolean())
        assertEquals(HttpStatus.NOT_FOUND, call(token, HttpMethod.DELETE, "/api/credit-cards/$cardId", check = false).statusCode)

        // An account goes the same way.
        assertEquals(2, call(token, HttpMethod.GET, "/api/accounts/$accountId/usage").json()["transactions"].asInt())
        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/accounts/$accountId").statusCode)
        assertTrue(call(token, HttpMethod.GET, "/api/accounts").json().isEmpty)
        assertTrue(txns(token).isEmpty())
        assertTrue(call(token, HttpMethod.GET, "/api/statements").json().isEmpty)
    }

    private fun txns(token: String) = call(token, HttpMethod.GET, "/api/transactions?size=200").json()["content"].list()

    private fun upload(token: String, field: String, id: Long, name: String, csv: String) {
        val body = LinkedMultiValueMap<String, Any>().apply {
            add("file", object : ByteArrayResource(csv.toByteArray()) { override fun getFilename() = name })
            add(field, id.toString())
        }
        val headers = HttpHeaders().apply { setBearerAuth(token); contentType = MediaType.MULTIPART_FORM_DATA }
        val r = rest.exchange("/api/statements/upload", HttpMethod.POST, HttpEntity(body, headers), String::class.java)
        assertTrue(r.statusCode.is2xxSuccessful, "upload $name -> ${r.statusCode} ${r.body}")
    }

    private fun call(token: String, method: HttpMethod, url: String, body: Any? = null, check: Boolean = true): ResponseEntity<String> {
        val headers = HttpHeaders().apply {
            setBearerAuth(token)
            if (body != null) contentType = MediaType.APPLICATION_JSON
        }
        val r = rest.exchange(url, method, HttpEntity(body, headers), String::class.java)
        if (check) assertTrue(r.statusCode.is2xxSuccessful, "$method $url -> ${r.statusCode} ${r.body}")
        return r
    }

    private fun ResponseEntity<String>.json(): JsonNode = json.readTree(body)

    private fun JsonNode.list(): List<JsonNode> = (0 until size()).map { get(it) }
}
