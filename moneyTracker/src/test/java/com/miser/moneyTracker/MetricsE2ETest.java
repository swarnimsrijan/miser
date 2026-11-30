package com.miser.moneyTracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Prometheus metrics on the internal management port, business counters, and no actuator on the API port. */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class MetricsE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;
    @LocalManagementPort private int managementPort;

    @Test
    void exposesPrometheusOnlyOnTheManagementPort() throws Exception {
        String token = TestJwtConfiguration.token("kc-metrics", "metrics@test.com", "M");
        long accountId = account(token);
        assertEquals(HttpStatus.CREATED, upload(token, accountId, """
                Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
                01/04/2025,UPI-SWIGGY,450.00,,"12,550.00"
                """).getStatusCode());
        assertEquals(422, upload(token, accountId, "no,header,here\n1,2,3\n").getStatusCode().value());

        String metrics = RestClient.create("http://127.0.0.1:" + managementPort)
                .get().uri("/actuator/prometheus").retrieve().body(String.class);
        assertTrue(metrics.contains("miser_statements_uploaded_total{"), "upload counter exported");
        assertTrue(metrics.lines().anyMatch(l -> l.startsWith("miser_statements_uploaded_total{")
                && l.contains("result=\"parsed\"") && l.contains("layout=\"table-csv\"")), metrics);
        assertTrue(metrics.lines().anyMatch(l -> l.startsWith("miser_statements_parse_failures_total{")
                && l.contains("reason=\"parse_error\"") && l.contains("issuer=\"HDFC\"")));
        assertTrue(metrics.contains("http_server_requests_seconds_bucket"), "latency histogram for p95");
        assertFalse(metrics.contains("metrics@test.com"), "no user data in metrics");

        // The API port has no actuator, only the probes.
        ResponseEntity<String> onApiPort = rest.getForEntity("/actuator/prometheus", String.class);
        assertTrue(onApiPort.getStatusCode().is4xxClientError(), "not served on the API port");
        assertTrue(onApiPort.getBody() == null || !onApiPort.getBody().contains("miser_"));
        assertEquals(HttpStatus.OK, rest.getForEntity("/readyz", String.class).getStatusCode());
        assertEquals(HttpStatus.OK, rest.getForEntity("/livez", String.class).getStatusCode());
    }

    private long account(String token) throws Exception {
        HttpHeaders json = auth(token);
        json.setContentType(MediaType.APPLICATION_JSON);
        long bankId = objectMapper.readTree(rest.exchange("/api/banks", HttpMethod.GET, new HttpEntity<>(auth(token)),
                String.class).getBody()).get(0).get("id").asLong();
        return objectMapper.readTree(rest.postForEntity("/api/accounts", new HttpEntity<>(Map.of("bankId", bankId,
                "nickname", "M", "accountType", "SAVINGS", "currency", "INR"), json), String.class).getBody())
                .get("id").asLong();
    }

    private ResponseEntity<String> upload(String token, long accountId, String csv) {
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return "s.csv"; }
        });
        body.add("accountId", String.valueOf(accountId));
        return rest.postForEntity("/api/statements/upload", new HttpEntity<>(body, headers), String.class);
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
