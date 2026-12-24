package com.miser.moneyTracker.payee;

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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One payee paid by bank UPI and by card (made-up names): a rule set on one
 * transaction recategorizes all of them, applies to later imports, and stays
 * within the user's own data.
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class PayeeRulesE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;

    private static final String BANK_CSV = """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            01/03/2026,UPI-ACME FOODTECH PVT-acmefood@okbank-111,250.00,,9750.00
            02/03/2026,UPI-CORNER TEA STALL-tea@okbank-222,40.00,,9710.00
            05/03/2026,UPI-ACME FOODTECH PVT-acmefood@okbank-333,310.00,,9400.00
            06/03/2026,UPI-SWIGGY-swiggy@okbank-444,180.00,,9220.00
            07/03/2026,UPI-SWIGGY INSTAMART-instamart@okbank-555,640.00,,8580.00""";
    private static final String CARD_CSV = """
            Date,Description,Amount
            03/03/2026,Acme Foodtech,199.00
            04/03/2026,Example Books,500.00""";
    private static final String LATER_CARD_CSV = """
            Date,Description,Amount
            03/04/2026,ACME FOODTECH PVT LTD,420.00""";

    @Test
    @DisplayName("a payee rule recategorizes every payment method and later imports")
    void aPayeeRuleRecategorizesEveryPaymentMethodAndLaterImports() {
        String token = TestJwtConfiguration.token("kc-payee", "payee@test.com", "Payee");
        String other = TestJwtConfiguration.token("kc-payee-2", "payee2@test.com", "Other");
        long[] mine = setUp(token);
        long accountId = mine[0];
        long cardId = mine[1];
        upload(token, "accountId", accountId, "bank.csv", BANK_CSV);
        upload(token, "creditCardId", cardId, "card.csv", CARD_CSV);
        long otherAccount = setUp(other)[0];
        upload(other, "accountId", otherAccount, "bank.csv", BANK_CSV);

        long food = categoryId(token, "Food");
        long delivery = first(list(json(call(token, HttpMethod.GET, "/api/categories/" + food + "/subcategories"))),
                s -> s.get("name").asText().equals("Delivery")).get("id").asLong();
        JsonNode cardTxn = first(transactions(token), t -> t.get("description").asText().equals("Acme Foodtech"));

        JsonNode preview = json(call(token, HttpMethod.GET, "/api/payee-rules/preview?transactionId=" + cardTxn.get("id").asLong()));
        assertEquals("acme foodtech", preview.get("pattern").asText());
        assertEquals(3, preview.get("matchingTransactions").asInt(), "two UPI payments and one card payment");

        JsonNode saved = json(call(token, HttpMethod.POST, "/api/payee-rules", Map.of(
                "transactionId", cardTxn.get("id").asLong(), "categoryId", food, "subCategoryId", delivery, "brand", " Zomato "
        )));
        assertEquals(3, saved.get("updatedTransactions").asInt());
        assertEquals("Zomato", saved.get("rule").get("brand").asText());
        assertEquals("Delivery", saved.get("rule").get("subCategory").asText());

        List<JsonNode> acme = transactions(token).stream().filter(t -> containsIgnoreCase(t.get("description").asText(), "acme")).toList();
        assertEquals(3, acme.size());
        for (JsonNode t : acme) {
            assertEquals("Food", t.get("category").asText(), t.get("description").asText());
            assertEquals("Delivery", t.get("subCategory").asText());
            assertEquals("Zomato", t.get("brand").asText());
        }
        JsonNode tea = first(transactions(token), t -> t.get("description").asText().contains("TEA"));
        assertTrue(tea.get("brand").isNull(), "other payees untouched");

        // A later statement picks the rule up on import.
        upload(token, "creditCardId", cardId, "april.csv", LATER_CARD_CSV);
        JsonNode april = first(transactions(token), t -> t.get("description").asText().equals("ACME FOODTECH PVT LTD"));
        assertEquals("Delivery", april.get("subCategory").asText());
        assertEquals("Zomato", april.get("brand").asText());

        // The other user's identical payments are not affected, and they can't see or delete the rule.
        transactions(other).stream().filter(t -> t.get("description").asText().contains("ACME"))
                .forEach(t -> assertTrue(t.get("brand").isNull(), "isolated per user"));
        assertEquals(0, json(call(other, HttpMethod.GET, "/api/payee-rules")).size());
        long ruleId = saved.get("rule").get("id").asLong();
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.DELETE, "/api/payee-rules/" + ruleId, null, false).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, call(other, HttpMethod.GET,
                "/api/payee-rules/preview?transactionId=" + cardTxn.get("id").asLong(), null, false).getStatusCode());

        // "swiggy" doesn't swallow Swiggy Instamart (a built-in, more specific brand).
        JsonNode swiggy = first(transactions(token), t -> t.get("description").asText().equals("UPI-SWIGGY-swiggy@okbank-444"));
        assertEquals(1, json(call(token, HttpMethod.GET, "/api/payee-rules/preview?transactionId=" + swiggy.get("id").asLong()))
                .get("matchingTransactions").asInt());
        call(token, HttpMethod.POST, "/api/payee-rules", Map.of("transactionId", swiggy.get("id").asLong(),
                "categoryId", food, "subCategoryId", delivery, "brand", "Swiggy"));
        JsonNode instamart = first(transactions(token), t -> t.get("description").asText().contains("INSTAMART"));
        assertEquals("Grocery", instamart.get("subCategory").asText());
        assertTrue(instamart.get("brand").isNull());
        call(token, HttpMethod.DELETE, "/api/payee-rules/" + first(list(json(call(token, HttpMethod.GET, "/api/payee-rules"))),
                r -> r.get("pattern").asText().equals("swiggy")).get("id").asLong());

        // Saving again for the same payee replaces the rule rather than adding one.
        long shopping = categoryId(token, "Shopping");
        call(token, HttpMethod.POST, "/api/payee-rules", Map.of("transactionId", april.get("id").asLong(),
                "categoryId", shopping, "pattern", "Acme Foodtech"));
        JsonNode rules = json(call(token, HttpMethod.GET, "/api/payee-rules"));
        assertEquals(1, rules.size());
        assertEquals("Shopping", rules.get(0).get("category").asText());

        // Text that isn't in the transaction is rejected.
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.POST, "/api/payee-rules", Map.of(
                "transactionId", april.get("id").asLong(), "categoryId", shopping, "pattern", "something else"), false).getStatusCode());

        assertEquals(HttpStatus.NO_CONTENT, call(token, HttpMethod.DELETE, "/api/payee-rules/" + ruleId).getStatusCode());
        assertEquals(0, json(call(token, HttpMethod.GET, "/api/payee-rules")).size());
    }

    /** Account id and card id. */
    private long[] setUp(String token) {
        long bankId = json(call(token, HttpMethod.GET, "/api/banks")).get(0).get("id").asLong();
        long accountId = json(call(token, HttpMethod.POST, "/api/accounts", Map.of("bankId", bankId, "nickname", "Main",
                "accountType", "SAVINGS", "currency", "INR"))).get("id").asLong();
        long cardId = json(call(token, HttpMethod.POST, "/api/credit-cards", Map.of("bankId", bankId, "cardName", "Card",
                "currency", "INR"))).get("id").asLong();
        return new long[]{accountId, cardId};
    }

    private long categoryId(String token, String name) {
        return first(list(json(call(token, HttpMethod.GET, "/api/categories"))), c -> c.get("name").asText().equals(name)).get("id").asLong();
    }

    private List<JsonNode> transactions(String token) {
        return list(json(call(token, HttpMethod.GET, "/api/transactions?size=200")).get("content"));
    }

    private void upload(String token, String field, long id, String name, String csv) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return name; }
        });
        body.add(field, String.valueOf(id));
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        ResponseEntity<String> r = rest.exchange("/api/statements/upload", HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        assertTrue(r.getStatusCode().is2xxSuccessful(), "upload " + name + " -> " + r.getStatusCode() + " " + r.getBody());
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url) {
        return call(token, method, url, null, true);
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url, Object body) {
        return call(token, method, url, body, true);
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url, Object body, boolean check) {
        HttpHeaders headers = auth(token);
        if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> r = rest.exchange(url, method, new HttpEntity<>(body, headers), String.class);
        if (check) assertTrue(r.getStatusCode().is2xxSuccessful(), method + " " + url + " -> " + r.getStatusCode() + " " + r.getBody());
        return r;
    }

    private JsonNode json(ResponseEntity<String> response) {
        return json.readTree(response.getBody());
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    private static JsonNode first(List<JsonNode> nodes, Predicate<JsonNode> predicate) {
        return nodes.stream().filter(predicate).findFirst().orElseThrow();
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
