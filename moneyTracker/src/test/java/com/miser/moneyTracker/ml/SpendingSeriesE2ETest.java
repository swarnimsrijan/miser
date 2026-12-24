package com.miser.moneyTracker.ml;

import com.miser.moneyTracker.TestJwtConfiguration;
import com.miser.moneyTracker.TestcontainersConfiguration;
import com.miser.moneyTracker.synthetic.SyntheticLedger;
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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Synthetic statements go through the real pipeline (upload → parse →
 * categorize → reconcile) and the model-input series must match the
 * generator's ground truth exactly.
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class SpendingSeriesE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;

    private final SyntheticLedger ledger = new SyntheticLedger(YearMonth.of(2024, 1), 14, 7);

    @Test
    @DisplayName("series match the synthetic ground truth")
    void seriesMatchTheSyntheticGroundTruth() {
        String token = TestJwtConfiguration.token("kc-series", "series@test.com", "Series");
        long bankId = get(token, "/api/banks").get(0).get("id").asLong();
        long accountId = post(token, "/api/accounts", Map.of("bankId", bankId, "nickname", "Main",
                "accountType", "SAVINGS", "currency", "INR")).get("id").asLong();
        long cardId = post(token, "/api/credit-cards", Map.of("bankId", bankId, "cardName", "Regalia",
                "currency", "INR")).get("id").asLong();
        upload(token, "accountId", accountId, "bank.csv", ledger.bankCsv());
        upload(token, "creditCardId", cardId, "card.csv", ledger.cardCsv());

        JsonNode history = get(token, "/api/insights/series?months=14");
        List<YearMonth> months = list(history.get("income").get("months")).stream().map(m -> YearMonth.parse(m.asText())).toList();
        assertEquals(IntStream.range(0, 14).mapToObj(i -> ledger.start().plusMonths(i)).toList(), months, "zero-filled 14-month window");
        assertFalse(history.get("lastMonthPartial").asBoolean());

        // Income: salary only (card payments are linked transfers, refunds are not income).
        Map<YearMonth, Double> income = ledger.expectedIncome();
        List<Double> expectedIncome = months.stream().map(m -> income.getOrDefault(m, 0.0)).toList();
        assertClose(expectedIncome, doubles(history.get("income").get("values")), "income");

        // Every category, every month.
        Map<String, Map<YearMonth, Double>> truth = ledger.expectedCategorySpend();
        Map<String, JsonNode> byLabel = new LinkedHashMap<>();
        for (JsonNode c : list(history.get("categories"))) byLabel.put(c.get("label").asText(), c);
        assertEquals(truth.keySet(), byLabel.keySet(), "same categories");
        truth.forEach((category, perMonth) -> {
            List<Double> expected = months.stream().map(m -> atLeastZero(perMonth.getOrDefault(m, 0.0))).toList();
            assertClose(expected, doubles(byLabel.get(category).get("values")), category);
        });

        // Spending excludes the card-bill transfers: sum of categories, not of all debits.
        List<Double> expense = doubles(history.get("expense").get("values"));
        List<Double> categorySum = new ArrayList<>();
        for (int i = 0; i < months.size(); i++) {
            double sum = 0.0;
            for (JsonNode c : byLabel.values()) sum += c.get("values").get(i).asDouble();
            categorySum.add(sum);
        }
        assertClose(categorySum, expense, "expense = sum of categories");
        double allDebits = 0.0;
        for (SyntheticLedger.Txn t : ledger.transactions()) if (t.debit()) allDebits += t.amount();
        double expenseTotal = 0.0;
        for (double e : expense) expenseTotal += e;
        assertTrue(expenseTotal < allDebits - 10_000, "transfers are not counted as spending");

        // Festive spike is visible in the model input (Oct/Nov shopping above the yearly median).
        List<Double> shopping = doubles(byLabel.get("Shopping").get("values"));
        double median = shopping.stream().sorted().toList().get(shopping.size() / 2);
        assertTrue(shopping.get(months.indexOf(YearMonth.of(2024, 10))) > median * 1.5, "festive spike");
    }

    /** Like Kotlin's {@code coerceAtLeast(0.0)}. */
    private static double atLeastZero(double v) {
        return v < 0.0 ? 0.0 : v;
    }

    private static void assertClose(List<Double> expected, List<Double> actual, String what) {
        assertEquals(expected.size(), actual.size(), what);
        for (int i = 0; i < expected.size(); i++) {
            double e = expected.get(i);
            double a = actual.get(i);
            assertTrue(Math.abs(e - a) < 0.011, what + " month " + i + ": expected " + e + " got " + a);
        }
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

    private JsonNode get(String token, String url) {
        ResponseEntity<String> r = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(auth(token)), String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode(), url + " -> " + r.getBody());
        return json.readTree(r.getBody());
    }

    private JsonNode post(String token, String url, Object body) {
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> r = rest.exchange(url, HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        assertTrue(r.getStatusCode().is2xxSuccessful(), url + " -> " + r.getBody());
        return json.readTree(r.getBody());
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    private static List<Double> doubles(JsonNode node) {
        return list(node).stream().map(JsonNode::asDouble).toList();
    }

    private static List<JsonNode> list(JsonNode node) {
        return IntStream.range(0, node.size()).mapToObj(node::get).toList();
    }
}
