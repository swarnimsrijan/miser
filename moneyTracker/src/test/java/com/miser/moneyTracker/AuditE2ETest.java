package com.miser.moneyTracker;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The audit trail, access log and security counters: every change is one audit
 * event with its outcome, someone else's resource is recorded as denied, failed
 * sign-ins are counted, and none of it carries emails or request bodies.
 */
@ExtendWith(OutputCaptureExtension.class)
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class AuditE2ETest {

    private static final String NICKNAME = "Audit-Nickname-Marker";

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private MeterRegistry registry;

    @Test
    void recordsChangesOutcomesAndAuthFailures(CapturedOutput output) throws Exception {
        String owner = TestJwtConfiguration.token("kc-audit-owner", "audit-owner@test.com", "Owner");
        String other = TestJwtConfiguration.token("kc-audit-other", "audit-other@test.com", "Other");
        double createdBefore = count("miser.audit.events", "action", "account.create", "outcome", "success");
        double deniedBefore = count("miser.audit.events", "action", "account.update", "outcome", "denied");
        double missingBefore = count("miser.auth.failures", "reason", "missing_token");
        double invalidBefore = count("miser.auth.failures", "reason", "invalid_token");
        double exportsBefore = count("miser.data.exports", "files", "false");

        long accountId = account(owner);

        // Someone else's account: 404, recorded as denied.
        HttpHeaders json = auth(other);
        json.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> denied = rest.exchange("/api/accounts/" + accountId, HttpMethod.PUT,
                new HttpEntity<>(Map.of("bankId", bankId(other), "nickname", "x", "accountType", "SAVINGS",
                        "currency", "INR"), json), String.class);
        assertEquals(HttpStatus.NOT_FOUND, denied.getStatusCode());

        // No token, then a forged one.
        assertEquals(HttpStatus.UNAUTHORIZED, rest.getForEntity("/api/accounts", String.class).getStatusCode());
        ResponseEntity<String> forged = rest.exchange("/api/accounts", HttpMethod.GET,
                new HttpEntity<>(auth("not.a.jwt")), String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, forged.getStatusCode());
        assertTrue(forged.getHeaders().containsHeader(HttpHeaders.WWW_AUTHENTICATE), "bearer error header kept");

        // An export is audited and counted.
        assertEquals(HttpStatus.OK, rest.exchange("/api/me/export", HttpMethod.GET, new HttpEntity<>(auth(owner)),
                byte[].class).getStatusCode());

        assertEquals(createdBefore + 1, count("miser.audit.events", "action", "account.create", "outcome", "success"));
        assertEquals(deniedBefore + 1, count("miser.audit.events", "action", "account.update", "outcome", "denied"));
        assertEquals(missingBefore + 1, count("miser.auth.failures", "reason", "missing_token"));
        assertEquals(invalidBefore + 1, count("miser.auth.failures", "reason", "invalid_token"));
        assertEquals(exportsBefore + 1, count("miser.data.exports", "files", "false"));

        String logs = output.getAll();
        assertTrue(logs.contains("audit action=account.create outcome=success"), "create audited");
        assertTrue(logs.contains("resourceId=" + accountId), "with the new account id");
        assertTrue(logs.contains("audit action=account.update outcome=denied")
                && logs.contains("resourceId=" + accountId + " "), "denied update audited");
        assertTrue(logs.contains("audit action=user.export outcome=success"), "export audited");
        assertTrue(logs.contains("POST /api/accounts 201"), "access log uses the route");
        assertTrue(logs.contains("PUT /api/accounts/{id} 404"), "route pattern, not the raw id");
        for (String secret : new String[]{"audit-owner@test.com", "audit-other@test.com", NICKNAME, owner, other}) {
            assertFalse(logs.contains(secret), "no emails, request bodies or tokens in logs");
        }
    }

    private double count(String name, String... tags) {
        var counter = registry.find(name).tags(tags).counter();
        return counter == null ? 0 : counter.count();
    }

    private long bankId(String token) throws Exception {
        return objectMapper.readTree(rest.exchange("/api/banks", HttpMethod.GET, new HttpEntity<>(auth(token)),
                String.class).getBody()).get(0).get("id").asLong();
    }

    private long account(String token) throws Exception {
        HttpHeaders json = auth(token);
        json.setContentType(MediaType.APPLICATION_JSON);
        return objectMapper.readTree(rest.postForEntity("/api/accounts", new HttpEntity<>(Map.of(
                "bankId", bankId(token), "nickname", NICKNAME, "accountType", "SAVINGS", "currency", "INR"), json),
                String.class).getBody()).get("id").asLong();
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
