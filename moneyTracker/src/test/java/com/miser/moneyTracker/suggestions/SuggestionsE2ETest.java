package com.miser.moneyTracker.suggestions;

import com.miser.moneyTracker.TestJwtConfiguration;
import com.miser.moneyTracker.TestcontainersConfiguration;
import com.miser.moneyTracker.synthetic.SyntheticLedger;
import io.micrometer.core.instrument.MeterRegistry;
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
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Synthetic statements through the real pipeline, then the suggestions API:
 * ranking, evidence, feedback (dismiss hides, accept marks), validation and
 * isolation between users.
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class SuggestionsE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;
    @Autowired private MeterRegistry registry;

    private final SyntheticLedger ledger = new SyntheticLedger(YearMonth.of(2024, 1), 14, 5);

    @Test
    @DisplayName("suggestions are ranked, explained and respect feedback")
    void suggestionsAreRankedExplainedAndRespectFeedback() {
        String token = TestJwtConfiguration.token("kc-sugg", "sugg@test.com", "Sugg");
        long bankId = json(call(token, HttpMethod.GET, "/api/banks")).get(0).get("id").asLong();
        long accountId = json(call(token, HttpMethod.POST, "/api/accounts", Map.of("bankId", bankId, "nickname", "Main",
                "accountType", "SAVINGS", "currency", "INR"))).get("id").asLong();
        long cardId = json(call(token, HttpMethod.POST, "/api/credit-cards", Map.of("bankId", bankId, "cardName", "Regalia",
                "currency", "INR"))).get("id").asLong();
        upload(token, "accountId", accountId, "bank.csv", ledger.bankCsv());
        upload(token, "creditCardId", cardId, "card.csv", ledger.cardCsv());
        // An off-track goal: far too much, too soon.
        call(token, HttpMethod.POST, "/api/goals", Map.of("name", "House", "targetAmount", 50_000_000,
                "targetDate", LocalDate.now().plusMonths(6).toString()));

        List<JsonNode> list = list(json(call(token, HttpMethod.GET, "/api/suggestions")));
        Set<String> rules = list.stream().map(s -> s.get("rule").asText()).collect(Collectors.toSet());
        assertTrue(rules.contains("subscription_review"), "subscriptions found: " + rules);
        assertTrue(rules.contains("delivery_to_groceries"), "delivery found: " + rules);
        assertTrue(rules.contains("goal_gap"), "goal found: " + rules);
        assertFalse(rules.contains("budget_pace"), "no budgets set");
        List<Double> scores = list.stream().map(s -> s.get("estimatedMonthlySaving").asDouble() * s.get("confidence").asDouble()).toList();
        assertEquals(scores.stream().sorted(Comparator.reverseOrder()).toList(), scores, "ranked by saving × confidence");
        for (JsonNode s : list) {
            assertTrue(s.get("evidence").size() > 0, "evidence for " + s.get("key"));
            assertTrue(s.get("message").asText().contains("₹"), s.get("message").asText());
            assertTrue(s.get("status").isNull() || s.get("status").isMissingNode());
        }

        // Dismiss one → hidden; accept another → shown as accepted.
        String dismissed = first(list, s -> s.get("rule").asText().equals("subscription_review")).get("key").asText();
        String accepted = first(list, s -> s.get("rule").asText().equals("delivery_to_groceries")).get("key").asText();
        assertEquals(HttpStatus.OK, feedback(token, dismissed, "DISMISSED").getStatusCode());
        assertEquals(HttpStatus.OK, feedback(token, accepted, "ACCEPTED").getStatusCode());
        List<JsonNode> after = list(json(call(token, HttpMethod.GET, "/api/suggestions")));
        assertFalse(after.stream().anyMatch(s -> s.get("key").asText().equals(dismissed)), "dismissed is hidden");
        assertEquals("ACCEPTED", first(after, s -> s.get("key").asText().equals(accepted)).get("status").asText());

        // Validation: unknown key 404, bad action 400.
        assertEquals(HttpStatus.NOT_FOUND, feedback(token, "subscription_review:not-a-thing", "DONE").getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, feedback(token, accepted, "MAYBE").getStatusCode());

        // Another user can't see or touch these.
        String other = TestJwtConfiguration.token("kc-sugg-2", "sugg2@test.com", "Other");
        assertEquals(0, json(call(other, HttpMethod.GET, "/api/suggestions")).size());
        assertEquals(HttpStatus.NOT_FOUND, feedback(other, accepted, "DISMISSED").getStatusCode());
        assertEquals("ACCEPTED", first(list(json(call(token, HttpMethod.GET, "/api/suggestions"))),
                s -> s.get("key").asText().equals(accepted)).get("status").asText());

        // Metrics, tagged by rule only.
        assertTrue(registry.find("miser.suggestions.generated").tag("rule", "goal_gap").counter().count() >= 1);
        assertEquals(1.0, registry.find("miser.suggestions.feedback").tags("rule", "subscription_review", "action", "dismissed").counter().count());
        assertTrue(!registry.find("miser.suggestions.estimated.saving.rupees").summaries().isEmpty());

        assertEquals(HttpStatus.UNAUTHORIZED, rest.getForEntity("/api/suggestions", String.class).getStatusCode());
    }

    private ResponseEntity<String> feedback(String token, String key, String action) {
        return call(token, HttpMethod.POST, "/api/suggestions/" + key + "/feedback", Map.of("action", action), false);
    }

    private void upload(String token, String field, long id, String name, String csv) {
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return name; }
        });
        body.add(field, String.valueOf(id));
        ResponseEntity<String> r = rest.postForEntity("/api/statements/upload", new HttpEntity<>(body, headers), String.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode(), r.getBody());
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

    private static List<JsonNode> list(JsonNode node) {
        return IntStream.range(0, node.size()).mapToObj(node::get).toList();
    }
}
