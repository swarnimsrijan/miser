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
import java.math.BigDecimal
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Home-screen breakdown over the real pipeline (made-up statements): spend
 * per account/card, per payment method, category › subcategory and month by
 * month per source. Transfers and other users' data are left out.
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class SpendingBreakdownE2ETest {

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper

    private val thisMonth = YearMonth.now()
    private val lastMonth = thisMonth.minusMonths(1)
    private fun d(ym: YearMonth, day: Int) = ym.atDay(day).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    @Test
    fun `spend is broken down by source, method, category tree and month`() {
        val token = TestJwtConfiguration.token("kc-home", "home@test.com", "Home")
        val other = TestJwtConfiguration.token("kc-home-2", "home2@test.com", "Other")
        val (accountId, cardId) = setUp(token)
        upload(token, "accountId", accountId, "bank.csv", """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            ${d(thisMonth, 1)},UPI-SWIGGY-swiggy@okbank-1,300.00,,9700.00
            ${d(thisMonth, 1)},NEFT-LANDLORD RENT,1000.00,,8700.00
            ${d(thisMonth, 1)},ATM CASH WITHDRAWAL,500.00,,8200.00
            ${d(thisMonth, 1)},SALARY ACME,,50000.00,58200.00
            ${d(lastMonth, 3)},UPI-ZOMATO-zomato@okbank-2,200.00,,10000.00
        """.trimIndent())
        upload(token, "creditCardId", cardId, "card.csv", """
            Date,Description,Amount
            ${d(thisMonth, 1)},AMAZON PAY INDIA,700.00
            ${d(lastMonth, 5)},UBER RIDES,150.00
        """.trimIndent())
        val (otherAccount, _) = setUp(other)
        upload(other, "accountId", otherAccount, "bank.csv",
            "Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance\n${d(thisMonth, 1)},UPI-SWIGGY-x@okbank-9,999.00,,1.00")

        // Marked as a transfer between own accounts: it leaves every total.
        val rent = transactions(token).first { it["description"].asText().contains("RENT") }
        call(token, HttpMethod.PATCH, "/api/transactions/${rent["id"].asLong()}/transfer", mapOf("transfer" to true))

        val from = thisMonth.atDay(1)
        val to = thisMonth.atEndOfMonth()
        val b = call(token, HttpMethod.GET, "/api/dashboard/breakdown?from=$from&to=$to").json()
        assertMoney("1500.00", b["totalSpent"], "total")

        val sources = b["sources"].list().associateBy { it["key"].asText() }
        assertEquals(setOf("ACCOUNT-$accountId", "CARD-$cardId"), sources.keys)
        val account = sources.getValue("ACCOUNT-$accountId")
        assertMoney("800.00", account["spent"], "account spend")
        assertMoney("50000.00", account["received"], "account received")
        assertEquals("Main", account["name"].asText())
        assertMoney("700.00", sources.getValue("CARD-$cardId")["spent"], "card spend")

        val methods = b["methods"].list().associateBy { it["method"].asText() }
        assertEquals(setOf("UPI", "CASH", "CARD"), methods.keys, methods.keys.toString())
        assertMoney("300.00", methods.getValue("UPI")["spent"], "upi")
        assertMoney("700.00", methods.getValue("CARD")["spent"], "card")

        val categories = b["categories"].list().associateBy { it["category"].asText() }
        assertEquals("Delivery", categories.getValue("Food")["subCategories"][0]["subCategory"].asText())
        assertMoney("700.00", categories.getValue("Shopping")["spent"], "shopping")

        val m = call(token, HttpMethod.GET, "/api/dashboard/monthly-by-source?months=2").json()
        val months = m["months"].list()
        assertEquals(listOf(lastMonth.toString(), thisMonth.toString()), months.map { it["month"].asText() })
        assertMoney("350.00", months[0]["spent"], "last month")
        assertMoney("1500.00", months[1]["spent"], "this month")
        assertEquals(setOf("ACCOUNT-$accountId", "CARD-$cardId"), months[0]["sources"].list().map { it["key"].asText() }.toSet())
        assertEquals(2, m["sources"].size())

        // Each transaction says how it was paid.
        val paidBy = transactions(token).associate { it["description"].asText() to it["paymentMethod"].asText() }
        assertEquals("UPI", paidBy["UPI-ZOMATO-zomato@okbank-2"])
        assertEquals("CASH", paidBy["ATM CASH WITHDRAWAL"])
        assertEquals("CARD", paidBy["UBER RIDES"])

        assertEquals(HttpStatus.BAD_REQUEST,
            call(token, HttpMethod.GET, "/api/dashboard/monthly-by-source?months=99", check = false).statusCode)
        assertEquals(HttpStatus.BAD_REQUEST,
            call(token, HttpMethod.GET, "/api/dashboard/breakdown?from=$to&to=$from", check = false).statusCode)
    }

    @Test
    fun `wallets and UPI IDs, several of each, linked to what they pay from`() {
        val token = TestJwtConfiguration.token("kc-upi", "upi@test.com", "Upi")
        val other = TestJwtConfiguration.token("kc-upi-2", "upi2@test.com", "Other")
        val (accountId, cardId) = setUp(token)
        val banks = call(token, HttpMethod.GET, "/api/banks").json().list()
        val walletProvider = banks.first { it["kind"].asText() == "WALLET" }["id"].asLong()
        val bankProvider = banks.first { it["kind"].asText() == "BANK" }["id"].asLong()

        // A wallet provider always makes a wallet; a bank can't be a wallet; a wallet can't issue a card.
        val wallet = call(token, HttpMethod.POST, "/api/accounts", mapOf("bankId" to walletProvider, "nickname" to "Travel wallet",
            "accountType" to "SAVINGS", "currency" to "INR")).json()
        assertEquals("WALLET", wallet["accountType"].asText())
        assertEquals("WALLET", wallet["bankKind"].asText())
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/accounts", mapOf("bankId" to bankProvider,
            "accountType" to "WALLET", "currency" to "INR"), check = false).statusCode)
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/credit-cards", mapOf("bankId" to walletProvider,
            "cardName" to "Nope", "currency" to "INR"), check = false).statusCode)

        // Two UPI IDs on the bank account, one on the card.
        val gpay = call(token, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "Asha@OKBANK", "app" to "Google Pay", "accountId" to accountId)).json()
        assertEquals("asha@okbank", gpay["handle"].asText())
        assertEquals("ACCOUNT-$accountId", gpay["sourceKey"].asText())
        call(token, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "98765@ybl", "app" to "PhonePe", "accountId" to accountId))
        call(token, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "asha@slc", "app" to "slice", "creditCardId" to cardId))
        assertEquals(3, call(token, HttpMethod.GET, "/api/upi-ids").json().size())

        assertEquals(HttpStatus.CONFLICT, call(token, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "asha@okbank", "accountId" to accountId), check = false).statusCode)
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "not a vpa", "accountId" to accountId), check = false).statusCode)
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "xy@ybl", "accountId" to accountId, "creditCardId" to cardId), check = false).statusCode)
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.POST, "/api/upi-ids", mapOf("handle" to "xy@ybl", "accountId" to accountId), check = false).statusCode)
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.DELETE, "/api/upi-ids/${gpay["id"].asLong()}", check = false).statusCode)
        assertEquals(0, call(other, HttpMethod.GET, "/api/upi-ids").json().size())

        upload(token, "accountId", accountId, "bank.csv", """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            ${d(thisMonth, 1)},UPI-SWIGGY-swiggy@okbank-1,300.00,,9700.00
            ${d(thisMonth, 1)},UPI-CORNER SHOP-shop@okbank-2,100.00,,9600.00
        """.trimIndent())
        upload(token, "accountId", wallet["id"].asLong(), "wallet.csv", """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            ${d(thisMonth, 1)},METRO CARD RECHARGE,250.00,,750.00
        """.trimIndent())

        val b = call(token, HttpMethod.GET, "/api/dashboard/breakdown?from=${thisMonth.atDay(1)}&to=${thisMonth.atEndOfMonth()}").json()
        val kinds = b["sources"].list().associate { it["key"].asText() to it["kind"].asText() }
        assertEquals(mapOf("ACCOUNT-$accountId" to "BANK", "ACCOUNT-${wallet["id"].asLong()}" to "WALLET", "CARD-$cardId" to "CARD"), kinds)
        val upi = b["upi"].list().associateBy { it["sourceKey"].asText() }
        assertMoney("400.00", upi.getValue("ACCOUNT-$accountId")["spent"], "upi from account")
        assertEquals(listOf("98765@ybl", "asha@okbank"), upi.getValue("ACCOUNT-$accountId")["upiIds"].list().map { it["handle"].asText() })
        assertMoney("0", upi.getValue("CARD-$cardId")["spent"], "card has a UPI ID but no UPI spend yet")

        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/upi-ids/${gpay["id"].asLong()}").statusCode)
        assertEquals(2, call(token, HttpMethod.GET, "/api/upi-ids").json().size())
    }

    private fun assertMoney(expected: String, actual: JsonNode, what: String) =
        assertEquals(0, BigDecimal(expected).compareTo(actual.decimalValue()), "$what: $actual")

    private fun setUp(token: String): Pair<Long, Long> {
        val bankId = call(token, HttpMethod.GET, "/api/banks").json()[0]["id"].asLong()
        val accountId = call(token, HttpMethod.POST, "/api/accounts", mapOf("bankId" to bankId, "nickname" to "Main",
            "accountType" to "SAVINGS", "currency" to "INR")).json()["id"].asLong()
        val cardId = call(token, HttpMethod.POST, "/api/credit-cards", mapOf("bankId" to bankId, "cardName" to "Card",
            "currency" to "INR")).json()["id"].asLong()
        return accountId to cardId
    }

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
