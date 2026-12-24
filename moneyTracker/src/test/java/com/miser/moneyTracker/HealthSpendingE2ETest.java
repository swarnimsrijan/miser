package com.miser.moneyTracker;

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
import java.util.Map;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Healthy vs unhealthy spending: default labels, a user's own labels, the
 * month-so-far comparison, and that labels and spending are per user.
 * All data is made up.
 */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class HealthSpendingE2ETest {

    private static final String CSV = """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            06/10/2026,UPI-CULTFIT MEMBERSHIP,1500.00,,"50,000.00"
            09/10/2026,UPI-CORNER STALL-OCT,100.00,,"49,900.00"
            05/11/2026,UPI-CULTFIT MEMBERSHIP,1500.00,,"48,400.00"
            08/11/2026,MUSCLEBLAZE ORDER,2000.00,,"46,400.00"
            10/11/2026,UPI-SWIGGY ORDER,600.00,,"45,800.00"
            12/11/2026,UPI-CORNER STALL-NOV,300.00,,"45,500.00"
            25/11/2026,UPI-SWIGGY ORDER,999.00,,"44,501.00"
            """;

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void labelsAndMonthSoFarComparison() throws Exception {
        String token = TestJwtConfiguration.token("kc-health", "health@test.com", "Health");
        String other = TestJwtConfiguration.token("kc-health-other", "health-other@test.com", "Other");
        upload(token, account(token));

        // The stall payments have no rule; file them as Tea & smokes › Paan (unhealthy by default).
        JsonNode labels = get(token, "/api/health-labels");
        long paan = subId(labels, "Tea & smokes", "Paan");
        long delivery = subId(labels, "Food", "Delivery");
        long teaAndSmokes = node(labels, "Tea & smokes", "Paan").get("categoryId").asLong();
        assertEquals("UNHEALTHY", node(labels, "Tea & smokes", "Cigarettes").get("label").asText());
        assertEquals("NEUTRAL", node(labels, "Tea & smokes", "Tea").get("label").asText());
        assertEquals("NEUTRAL", node(labels, "Food", "Delivery").get("label").asText());
        assertEquals("HEALTHY", node(labels, "Medical", "Supplements").get("label").asText());
        assertEquals("HEALTHY", node(labels, "Sports & hobbies", "Gym").get("label").asText());
        for (JsonNode t : get(token, "/api/transactions?from=2026-10-01&to=2026-11-30&size=50").get("content")) {
            if (t.get("description").asText().contains("CORNER STALL")) {
                assertEquals(HttpStatus.OK, send(token, HttpMethod.PATCH, "/api/transactions/" + t.get("id").asLong()
                        + "/category", Map.of("categoryId", teaAndSmokes, "subCategoryId", paan)).getStatusCode());
            }
        }

        // 1–20 Nov against 1–20 Oct; the 25 Nov order is after the date.
        JsonNode health = get(token, "/api/insights/health?date=2026-11-20");
        assertEquals("2026-11-01", health.get("from").asText());
        assertEquals("2026-10-20", health.get("previousTo").asText());
        assertAmount("3500", health.get("healthy"));
        assertAmount("300", health.get("unhealthy"));
        assertAmount("600", health.get("neutral"));
        assertAmount("4400", health.get("total"));
        assertAmount("6.8", health.get("unhealthyShare"));
        assertAmount("200", health.at("/unhealthyChange/amount"));
        assertAmount("200.0", health.at("/unhealthyChange/percent"));
        assertAmount("133.3", health.at("/healthyChange/percent"));
        assertEquals("Paan", health.at("/topUnhealthy/0/subCategory").asText());
        assertAmount("100", health.at("/topUnhealthy/0/previous"));
        assertEquals("Supplements", health.at("/topHealthy/0/subCategory").asText());
        assertEquals("Gym", health.at("/topHealthy/1/subCategory").asText());

        // The user's own label moves delivery to unhealthy; picking the default again clears the override.
        JsonNode set = objectMapper.readTree(send(token, HttpMethod.PUT, "/api/health-labels/" + delivery,
                Map.of("label", "UNHEALTHY")).getBody());
        assertTrue(set.get("custom").asBoolean());
        assertAmount("900", get(token, "/api/insights/health?date=2026-11-20").get("unhealthy"));
        assertFalse(node(get(other, "/api/health-labels"), "Food", "Delivery").get("custom").asBoolean(),
                "labels are per user");
        assertAmount("0", get(other, "/api/insights/health?date=2026-11-20").get("total"));
        JsonNode back = objectMapper.readTree(send(token, HttpMethod.PUT, "/api/health-labels/" + delivery,
                Map.of("label", "NEUTRAL")).getBody());
        assertFalse(back.get("custom").asBoolean());

        JsonNode neutralPaan = objectMapper.readTree(send(token, HttpMethod.PUT, "/api/health-labels/" + paan,
                Map.of("label", "NEUTRAL")).getBody());
        assertEquals("NEUTRAL", neutralPaan.get("label").asText());
        assertAmount("0", get(token, "/api/insights/health?date=2026-11-20").get("unhealthy"));
        JsonNode reset = objectMapper.readTree(send(token, HttpMethod.DELETE, "/api/health-labels/" + paan, null).getBody());
        assertEquals("UNHEALTHY", reset.get("label").asText());
        assertFalse(reset.get("custom").asBoolean());

        assertEquals(HttpStatus.BAD_REQUEST, send(token, HttpMethod.PUT, "/api/health-labels/" + paan,
                Map.of("label", "TASTY")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, send(token, HttpMethod.PUT, "/api/health-labels/" + paan,
                Map.of()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, send(token, HttpMethod.PUT, "/api/health-labels/999999",
                Map.of("label", "HEALTHY")).getStatusCode());
    }

    private static void assertAmount(String expected, JsonNode actual) {
        assertEquals(0, new java.math.BigDecimal(expected).compareTo(actual.decimalValue()),
                "expected " + expected + " but was " + actual);
    }

    private static JsonNode node(JsonNode labels, String category, String subCategory) {
        return StreamSupport.stream(labels.spliterator(), false)
                .filter(l -> l.get("category").asText().equals(category) && l.get("subCategory").asText().equals(subCategory))
                .findFirst().orElseThrow(() -> new AssertionError(category + " › " + subCategory + " missing"));
    }

    private static long subId(JsonNode labels, String category, String subCategory) {
        return node(labels, category, subCategory).get("subCategoryId").asLong();
    }

    private JsonNode get(String token, String path) throws Exception {
        ResponseEntity<String> response = rest.exchange(path, HttpMethod.GET, new HttpEntity<>(auth(token)), String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode(), path + ": " + response.getBody());
        return objectMapper.readTree(response.getBody());
    }

    private ResponseEntity<String> send(String token, HttpMethod method, String path, Object body) {
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange(path, method, new HttpEntity<>(body, headers), String.class);
    }

    private long account(String token) throws Exception {
        long bankId = get(token, "/api/banks").get(0).get("id").asLong();
        return objectMapper.readTree(send(token, HttpMethod.POST, "/api/accounts", Map.of("bankId", bankId,
                "nickname", "H", "accountType", "SAVINGS", "currency", "INR")).getBody()).get("id").asLong();
    }

    private void upload(String token, long accountId) {
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(CSV.getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return "h.csv"; }
        });
        body.add("accountId", String.valueOf(accountId));
        assertEquals(HttpStatus.CREATED, rest.postForEntity("/api/statements/upload",
                new HttpEntity<>(body, headers), String.class).getStatusCode());
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
