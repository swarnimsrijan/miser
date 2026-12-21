package com.miser.moneyTracker.categorization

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
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.util.LinkedMultiValueMap
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Daily commute is filed apart from travel: rides, the metro and petrol land in
 * Commute, while the flight and the hotel stay in Travel. Narrations are made up.
 */
@Import(TestcontainersConfiguration::class, TestJwtConfiguration::class)
@AutoConfigureTestRestTemplate
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["app.upload-dir=\${java.io.tmpdir}/moneytracker-test-uploads"],
)
class CommuteCategoryE2ETest {

    private val csv = """
        Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
        01/03/2026,UPI-UBER INDIA-uber@okbank-111,220.00,,9780.00
        02/03/2026,UPI-RAPIDO BIKE TAXI-rapido@okbank-222,60.00,,9720.00
        03/03/2026,UPI-METRO RAIL-metro@okbank-333,50.00,,9670.00
        04/03/2026,POS 000000 PETROL PUMP,300.00,,9370.00
        05/03/2026,UPI-PARKING FEE-park@okbank-444,30.00,,9340.00
        06/03/2026,UPI-INDIGO AIRLINES-indigo@okbank-555,4500.00,,4840.00
        07/03/2026,UPI-METROPOLIS LABS-metropolis@okbank-666,700.00,,4140.00
        08/03/2026,FUEL SURCHARGE,12.00,,4128.00
        09/03/2026,BPCL BHARATGAS REFILL,900.00,,3228.00
        10/03/2026,UPI-CITY JAL BOARD-water@okbank-777,300.00,,2928.00
        11/03/2026,UPI-CULTFIT-cult@okbank-888,1500.00,,1428.00
        12/03/2026,UPI-PLAYO-playo@okbank-999,400.00,,1028.00
    """.trimIndent()

    @Autowired lateinit var rest: TestRestTemplate
    @Autowired lateinit var json: ObjectMapper

    @Test
    fun `rides, the metro and petrol are Commute while the flight stays Travel`() {
        val token = TestJwtConfiguration.token("kc-commute", "commute@test.com", "Commute")
        val bankId = call(token, HttpMethod.GET, "/api/banks").json()[0]["id"].asLong()
        val accountId = call(token, HttpMethod.POST, "/api/accounts", mapOf(
            "bankId" to bankId, "nickname" to "Main", "accountType" to "SAVINGS", "currency" to "INR",
        )).json()["id"].asLong()
        upload(token, accountId, csv)

        val byText = call(token, HttpMethod.GET, "/api/transactions?size=200").json()["content"].list()
            .associateBy { it["description"].asText() }
        fun filed(fragment: String): Pair<String, String?> {
            val t = byText.entries.first { it.key.contains(fragment, ignoreCase = true) }.value
            return t["category"].asText() to t["subCategory"].takeUnless { it.isNull }?.asText()
        }

        assertEquals("Commute" to "Cab", filed("UBER"))
        assertEquals("Commute" to "Bike taxi", filed("RAPIDO"))
        assertEquals("Commute" to "Metro", filed("METRO RAIL"))
        assertEquals("Commute" to "Fuel", filed("PETROL PUMP"))
        assertEquals("Commute" to "Parking", filed("PARKING FEE"))
        assertEquals("Travel" to "Flight", filed("INDIGO"))
        // "metro" matches inside the lab's name, so the lab is listed first.
        assertEquals("Medical" to null, filed("METROPOLIS"))
        // A card's fuel surcharge is a fee, not a tank of petrol.
        assertEquals("Other" to null, filed("FUEL SURCHARGE"))
        // Cooking gas is a bill, even from an oil company.
        assertEquals("Bills" to "Gas", filed("BHARATGAS"))
        assertEquals("Bills" to "Water", filed("JAL BOARD"))
        assertEquals("Sports & hobbies" to "Gym", filed("CULTFIT"))
        assertEquals("Sports & hobbies" to "Sports", filed("PLAYO"))

        // The new categories and sub-categories are offered to the user.
        val categories = call(token, HttpMethod.GET, "/api/categories").json().list().associate { it["name"].asText() to it["id"].asLong() }
        assertTrue("Commute" in categories)
        assertTrue("Tea & smokes" in categories)
        fun subs(name: String) = call(token, HttpMethod.GET, "/api/categories/${categories[name]}/subcategories")
            .json().list().map { it["name"].asText() }
        assertTrue(subs("Commute").containsAll(listOf("Cab", "Fuel", "Metro", "Bus", "Auto", "Bike taxi", "Parking", "Servicing")))
        assertTrue(subs("Tea & smokes").containsAll(listOf("Tea", "Cigarettes", "Paan", "Snacks")))
        assertTrue("Office order" in subs("Food"))
        assertTrue(subs("Bills").containsAll(listOf("Gas", "Water")))
        assertTrue(subs("Sports & hobbies").containsAll(listOf("Gym", "Sports", "Hobbies", "Classes", "Gear")))
        assertTrue("Train" in subs("Travel"))
        assertTrue(subs("Travel").none { it == "Cab" || it == "Fuel" }, "both moved to Commute")
    }

    private fun upload(token: String, accountId: Long, csv: String) {
        val body = LinkedMultiValueMap<String, Any>().apply {
            add("file", object : ByteArrayResource(csv.toByteArray()) { override fun getFilename() = "bank.csv" })
            add("accountId", accountId.toString())
        }
        val headers = HttpHeaders().apply { setBearerAuth(token); contentType = MediaType.MULTIPART_FORM_DATA }
        val r = rest.exchange("/api/statements/upload", HttpMethod.POST, HttpEntity(body, headers), String::class.java)
        assertTrue(r.statusCode.is2xxSuccessful, "upload -> ${r.statusCode} ${r.body}")
    }

    private fun call(token: String, method: HttpMethod, url: String, body: Any? = null): ResponseEntity<String> {
        val headers = HttpHeaders().apply {
            setBearerAuth(token)
            if (body != null) contentType = MediaType.APPLICATION_JSON
        }
        val r = rest.exchange(url, method, HttpEntity(body, headers), String::class.java)
        assertTrue(r.statusCode.is2xxSuccessful, "$method $url -> ${r.statusCode} ${r.body}")
        return r
    }

    private fun ResponseEntity<String>.json(): JsonNode = json.readTree(body)

    private fun JsonNode.list(): List<JsonNode> = (0 until size()).map { get(it) }
}
