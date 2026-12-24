package com.miser.moneyTracker.ml;

import com.miser.moneyTracker.TestJwtConfiguration;
import com.miser.moneyTracker.TestcontainersConfiguration;
import com.miser.moneyTracker.synthetic.SyntheticLedger;
import io.micrometer.core.instrument.Counter;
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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Uploads 24 months of synthetic statements, forecasts the next 3 and checks
 * them against the generator's months 25–27 (same seed, so the first 24 months
 * are identical).
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class SpendingForecastE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;
    @Autowired private MeterRegistry registry;

    private final YearMonth start = YearMonth.of(2023, 1);
    private final SyntheticLedger ledger = new SyntheticLedger(start, 24, 11);
    private final SyntheticLedger future = new SyntheticLedger(start, 27, 11);

    @Test
    @DisplayName("forecast tracks the synthetic future and stays private")
    void forecastTracksTheSyntheticFutureAndStaysPrivate() {
        String token = TestJwtConfiguration.token("kc-forecast", "forecast@test.com", "Forecast");
        long bankId = get(token, "/api/banks").get(0).get("id").asLong();
        long accountId = post(token, "/api/accounts", Map.of("bankId", bankId, "nickname", "Main",
                "accountType", "SAVINGS", "currency", "INR")).get("id").asLong();
        long cardId = post(token, "/api/credit-cards", Map.of("bankId", bankId, "cardName", "Regalia",
                "currency", "INR")).get("id").asLong();
        upload(token, "accountId", accountId, "bank.csv", ledger.bankCsv());
        upload(token, "creditCardId", cardId, "card.csv", ledger.cardCsv());

        JsonNode f = get(token, "/api/predictions/spending?months=3");
        assertEquals(start.toString(), f.get("trainedFrom").asText());
        assertEquals(ledger.end().toString(), f.get("trainedTo").asText());
        assertEquals(24, f.get("historyMonths").asInt());
        List<YearMonth> horizon = IntStream.rangeClosed(1, 3).mapToObj(i -> ledger.end().plusMonths(i)).toList();

        JsonNode expense = f.get("expense");
        assertTrue(Set.of("moving_average", "seasonal_naive", "holt_winters").contains(expense.get("model").asText()),
                expense.get("model").asText());
        assertTrue(expense.get("accuracy").get("backtestMonths").asInt() >= 3);
        assertEquals(horizon.stream().map(YearMonth::toString).toList(),
                list(expense.get("points")).stream().map(p -> p.get("month").asText()).toList());

        // Ground truth for months 25-27: the sum of category spend in the longer ledger.
        Map<String, Map<YearMonth, Double>> truth = future.expectedCategorySpend();
        List<Double> actualSpend = new ArrayList<>();
        for (YearMonth m : horizon) {
            double sum = 0.0;
            for (Map<YearMonth, Double> perMonth : truth.values()) sum += atLeastZero(perMonth.getOrDefault(m, 0.0));
            actualSpend.add(sum);
        }
        List<JsonNode> points = list(expense.get("points"));
        int pairs = Math.min(points.size(), actualSpend.size());
        List<Double> pctErrors = new ArrayList<>();
        int inRange = 0;
        for (int i = 0; i < pairs; i++) {
            JsonNode p = points.get(i);
            double a = actualSpend.get(i);
            pctErrors.add(Math.abs(p.get("amount").asDouble() - a) / a);
            if (a >= p.get("low").asDouble() && a <= p.get("high").asDouble()) inRange++;
        }
        double errorSum = 0.0;
        for (double e : pctErrors) errorSum += e;
        double averageError = pctErrors.isEmpty() ? Double.NaN : errorSum / pctErrors.size();
        assertTrue(averageError < 0.15, "spending forecast within 15% on average: " + pctErrors);
        assertTrue(inRange >= 2, "at least 2 of 3 actuals inside the 80% range (" + inRange + ")");

        // Salary is steady apart from the yearly 8% raise in month 25: income within 10%.
        Map<YearMonth, Double> futureIncome = future.expectedIncome();
        List<Double> salary = horizon.stream().map(m -> futureIncome.getOrDefault(m, 0.0)).toList();
        List<JsonNode> incomePoints = list(f.get("income").get("points"));
        for (int i = 0; i < Math.min(incomePoints.size(), salary.size()); i++) {
            JsonNode p = incomePoints.get(i);
            double a = salary.get(i);
            assertTrue(Math.abs(p.get("amount").asDouble() - a) / a < 0.10, "income " + p.get("amount") + " vs " + a);
        }

        // One forecast per category, labelled like the series endpoint.
        assertEquals(truth.keySet(), list(f.get("categories")).stream().map(c -> c.get("label").asText()).collect(Collectors.toSet()));

        // Metrics were recorded (low-cardinality tags only).
        double selected = 0.0;
        for (Counter c : registry.find("miser.forecast.model.selected").counters()) selected += c.count();
        assertTrue(selected >= 2 + truth.size());
        assertTrue(!registry.find("miser.forecast.runs").tag("outcome", "ok").counters().isEmpty());

        // Another user sees nothing of this.
        String other = TestJwtConfiguration.token("kc-forecast-2", "forecast2@test.com", "Other");
        JsonNode empty = get(other, "/api/predictions/spending");
        assertEquals(0, empty.get("historyMonths").asInt());
        assertEquals("no_data", empty.get("expense").get("model").asText());
        assertEquals(0, empty.get("categories").size());
        assertEquals(3, empty.get("expense").get("points").size(), "default horizon");
    }

    @Test
    @DisplayName("requires a login")
    void requiresALogin() {
        ResponseEntity<String> r = rest.getForEntity("/api/predictions/spending", String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, r.getStatusCode());
    }

    /** Like Kotlin's {@code coerceAtLeast(0.0)}. */
    private static double atLeastZero(double v) {
        return v < 0.0 ? 0.0 : v;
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

    private static List<JsonNode> list(JsonNode node) {
        return IntStream.range(0, node.size()).mapToObj(node::get).toList();
    }
}
