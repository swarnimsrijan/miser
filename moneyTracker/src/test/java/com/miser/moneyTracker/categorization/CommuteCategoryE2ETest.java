package com.miser.moneyTracker.categorization;

import com.miser.moneyTracker.TestJwtConfiguration;
import com.miser.moneyTracker.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Daily commute is filed apart from travel: rides, the metro and petrol land in
 * Commute, while the flight and the hotel stay in Travel. Narrations are made up.
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class CommuteCategoryE2ETest {

    private static final String CSV = """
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
            12/03/2026,UPI-PLAYO-playo@okbank-999,400.00,,1028.00""";

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;

    /** Category and sub-category a transaction was filed under. */
    private record Filed(String category, String subCategory) {
    }

    @Test
    @DisplayName("rides, the metro and petrol are Commute while the flight stays Travel")
    void ridesTheMetroAndPetrolAreCommuteWhileTheFlightStaysTravel() {
        String token = TestJwtConfiguration.token("kc-commute", "commute@test.com", "Commute");
        long bankId = json(call(token, HttpMethod.GET, "/api/banks")).get(0).get("id").asLong();
        long accountId = json(call(token, HttpMethod.POST, "/api/accounts", Map.of(
                "bankId", bankId, "nickname", "Main", "accountType", "SAVINGS", "currency", "INR"
        ))).get("id").asLong();
        upload(token, accountId, CSV);

        Map<String, JsonNode> byText = new LinkedHashMap<>();
        for (JsonNode t : list(json(call(token, HttpMethod.GET, "/api/transactions?size=200")).get("content"))) {
            byText.put(t.get("description").asText(), t);
        }
        java.util.function.Function<String, Filed> filed = fragment -> {
            JsonNode t = byText.entrySet().stream()
                    .filter(e -> containsIgnoreCase(e.getKey(), fragment))
                    .findFirst().orElseThrow().getValue();
            JsonNode sub = t.get("subCategory");
            return new Filed(t.get("category").asText(), sub.isNull() ? null : sub.asText());
        };

        assertEquals(new Filed("Commute", "Cab"), filed.apply("UBER"));
        assertEquals(new Filed("Commute", "Bike taxi"), filed.apply("RAPIDO"));
        assertEquals(new Filed("Commute", "Metro"), filed.apply("METRO RAIL"));
        assertEquals(new Filed("Commute", "Fuel"), filed.apply("PETROL PUMP"));
        assertEquals(new Filed("Commute", "Parking"), filed.apply("PARKING FEE"));
        assertEquals(new Filed("Travel", "Flight"), filed.apply("INDIGO"));
        // "metro" matches inside the lab's name, so the lab is listed first.
        assertEquals(new Filed("Medical", null), filed.apply("METROPOLIS"));
        // A card's fuel surcharge is a fee, not a tank of petrol.
        assertEquals(new Filed("Other", null), filed.apply("FUEL SURCHARGE"));
        // Cooking gas is a bill, even from an oil company.
        assertEquals(new Filed("Bills", "Gas"), filed.apply("BHARATGAS"));
        assertEquals(new Filed("Bills", "Water"), filed.apply("JAL BOARD"));
        assertEquals(new Filed("Sports & hobbies", "Gym"), filed.apply("CULTFIT"));
        assertEquals(new Filed("Sports & hobbies", "Sports"), filed.apply("PLAYO"));

        // The new categories and sub-categories are offered to the user.
        Map<String, Long> categories = new LinkedHashMap<>();
        for (JsonNode c : list(json(call(token, HttpMethod.GET, "/api/categories")))) {
            categories.put(c.get("name").asText(), c.get("id").asLong());
        }
        assertTrue(categories.containsKey("Commute"));
        assertTrue(categories.containsKey("Tea & smokes"));
        java.util.function.Function<String, List<String>> subs = name ->
                list(json(call(token, HttpMethod.GET, "/api/categories/" + categories.get(name) + "/subcategories")))
                        .stream().map(s -> s.get("name").asText()).toList();
        assertTrue(subs.apply("Commute").containsAll(List.of("Cab", "Fuel", "Metro", "Bus", "Auto", "Bike taxi", "Parking", "Servicing")));
        assertTrue(subs.apply("Tea & smokes").containsAll(List.of("Tea", "Cigarettes", "Paan", "Snacks")));
        assertTrue(subs.apply("Food").contains("Office order"));
        assertTrue(subs.apply("Bills").containsAll(List.of("Gas", "Water")));
        assertTrue(subs.apply("Sports & hobbies").containsAll(List.of("Gym", "Sports", "Hobbies", "Classes", "Gear")));
        assertTrue(subs.apply("Travel").contains("Train"));
        assertTrue(subs.apply("Travel").stream().noneMatch(s -> s.equals("Cab") || s.equals("Fuel")), "both moved to Commute");
    }

    private void upload(String token, long accountId, String csv) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return "bank.csv"; }
        });
        body.add("accountId", String.valueOf(accountId));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        ResponseEntity<String> r = rest.exchange("/api/statements/upload", HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        assertTrue(r.getStatusCode().is2xxSuccessful(), "upload -> " + r.getStatusCode() + " " + r.getBody());
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url) {
        return call(token, method, url, null);
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> r = rest.exchange(url, method, new HttpEntity<>(body, headers), String.class);
        assertTrue(r.getStatusCode().is2xxSuccessful(), method + " " + url + " -> " + r.getStatusCode() + " " + r.getBody());
        return r;
    }

    private JsonNode json(ResponseEntity<String> response) {
        return json.readTree(response.getBody());
    }

    /** Like Kotlin's {@code contains(other, ignoreCase = true)}. */
    private static boolean containsIgnoreCase(String text, String fragment) {
        for (int i = 0; i + fragment.length() <= text.length(); i++) {
            if (text.regionMatches(true, i, fragment, 0, fragment.length())) return true;
        }
        return false;
    }

    private static List<JsonNode> list(JsonNode node) {
        return IntStream.range(0, node.size()).mapToObj(node::get).toList();
    }
}
