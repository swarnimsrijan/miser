package com.miser.moneyTracker.dashboard;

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

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Period comparisons and the any-range timeline, on a made-up statement with known totals. */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class PeriodComparisonE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper json;

    // Oct 1–10: food 500, commute 100. Nov 1–10: food 800, salary 50000. Nov 11–30: commute 300.
    private static final String CSV = """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            05/10/2026,UPI-SWIGGY-swiggy@okbank-1,500.00,,99500.00
            06/10/2026,UPI-UBER INDIA-uber@okbank-2,100.00,,99400.00
            03/11/2026,UPI-ZOMATO-zomato@okbank-3,800.00,,98600.00
            07/11/2026,NEFT SALARY EXAMPLE CORP,,50000.00,148600.00
            20/11/2026,UPI-UBER INDIA-uber@okbank-4,300.00,,148300.00""";

    @Test
    @DisplayName("month so far, category changes, history and timeline")
    void monthSoFarCategoryChangesHistoryAndTimeline() {
        String token = TestJwtConfiguration.token("kc-compare", "compare@test.com", "Compare");
        String other = TestJwtConfiguration.token("kc-compare-2", "compare2@test.com", "Other");
        long bank = json(call(token, HttpMethod.GET, "/api/banks")).get(0).get("id").asLong();
        long account = json(call(token, HttpMethod.POST, "/api/accounts", Map.of(
                "bankId", bank, "nickname", "Main", "accountType", "SAVINGS", "currency", "INR"
        ))).get("id").asLong();
        upload(token, account);

        // Nov 1–10 against Oct 1–10.
        JsonNode mom = json(call(token, HttpMethod.GET, "/api/dashboard/compare?period=MONTH&date=2026-11-10"));
        assertEquals("2026-11-01", mom.get("current").get("from").asText());
        assertEquals("2026-10-10", mom.get("previous").get("to").asText());
        assertMoney(800, mom.get("current").get("spent"));
        assertMoney(600, mom.get("previous").get("spent"));
        assertMoney(50000, mom.get("current").get("income"));
        assertMoney(200, mom.get("spentChange").get("amount"));
        assertEquals(33.3, mom.get("spentChange").get("percent").asDouble());
        assertTrue(mom.get("incomeChange").get("percent").isNull(), "nothing came in before, so no percent");

        Map<String, JsonNode> byCat = new LinkedHashMap<>();
        for (JsonNode c : list(mom.get("categories"))) byCat.put(c.get("category").asText(), c);
        assertMoney(800, byCat.get("Food").get("current"));
        assertMoney(500, byCat.get("Food").get("previous"));
        assertEquals(60.0, byCat.get("Food").get("change").get("percent").asDouble());
        // Commute was spent on only before: it still shows, as a drop to zero.
        assertMoney(0, byCat.get("Commute").get("current"));
        assertEquals(-100.0, byCat.get("Commute").get("change").get("percent").asDouble());
        assertEquals("Food", mom.get("categories").get(0).get("category").asText(), "biggest current spend first");
        JsonNode delivery = list(byCat.get("Food").get("subCategories")).stream()
                .filter(s -> s.get("subCategory").asText().equals("Delivery")).findFirst().orElseThrow();
        assertMoney(800, delivery.get("current"));

        // A finished month against the whole previous one.
        JsonNode full = json(call(token, HttpMethod.GET, "/api/dashboard/compare?period=MONTH&date=2026-11-30"));
        assertEquals("2026-10-31", full.get("previous").get("to").asText());
        assertMoney(1100, full.get("current").get("spent"));
        List<JsonNode> history = list(full.get("history"));
        assertEquals(7, history.size());
        assertEquals("2026-11-01", history.getLast().get("from").asText());
        assertMoney(1100, history.getLast().get("spent"));
        assertMoney(600, history.get(history.size() - 2).get("spent"));

        // Year so far: nothing last year.
        JsonNode yoy = json(call(token, HttpMethod.GET, "/api/dashboard/compare?period=YEAR&date=2026-11-30"));
        assertMoney(1700, yoy.get("current").get("spent"));
        assertTrue(yoy.get("spentChange").get("percent").isNull());

        // Any range, in steps that fit it.
        JsonNode days = json(call(token, HttpMethod.GET, "/api/dashboard/timeline?from=2026-11-01&to=2026-11-30"));
        assertEquals("DAY", days.get("granularity").asText());
        assertEquals(30, days.get("buckets").size());
        assertMoney(800, days.get("buckets").get(2).get("spent"));
        JsonNode months = json(call(token, HttpMethod.GET, "/api/dashboard/timeline?from=2025-12-15&to=2026-11-30"));
        assertEquals("WEEK", months.get("granularity").asText());
        assertEquals("2025-12-15", months.get("buckets").get(0).get("from").asText(), "the first step is clipped to the range");
        BigDecimal spentInBuckets = BigDecimal.ZERO;
        for (JsonNode b : list(months.get("buckets"))) spentInBuckets = spentInBuckets.add(b.get("spent").decimalValue());
        assertMoney(1700, json.valueToTree(spentInBuckets));
        assertEquals(HttpStatus.BAD_REQUEST, call(token, HttpMethod.GET, "/api/dashboard/timeline?from=2026-11-30&to=2026-11-01", null, false).getStatusCode());

        // Another user sees none of it.
        JsonNode theirs = json(call(other, HttpMethod.GET, "/api/dashboard/compare?period=MONTH&date=2026-11-10"));
        assertMoney(0, theirs.get("current").get("spent"));
        assertTrue(theirs.get("categories").isEmpty());
    }

    private static void assertMoney(int expected, JsonNode node) {
        assertEquals(0, node.decimalValue().compareTo(new BigDecimal(expected)), "expected " + expected + ", got " + node);
    }

    private void upload(String token, long accountId) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(CSV.getBytes(StandardCharsets.UTF_8)) {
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
        return call(token, method, url, null, true);
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url, Object body) {
        return call(token, method, url, body, true);
    }

    private ResponseEntity<String> call(String token, HttpMethod method, String url, Object body, boolean check) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> r = rest.exchange(url, method, new HttpEntity<>(body, headers), String.class);
        if (check) assertTrue(r.getStatusCode().is2xxSuccessful(), method + " " + url + " -> " + r.getStatusCode() + " " + r.getBody());
        return r;
    }

    private JsonNode json(ResponseEntity<String> response) {
        return json.readTree(response.getBody());
    }

    private static List<JsonNode> list(JsonNode node) {
        return IntStream.range(0, node.size()).mapToObj(node::get).toList();
    }
}
