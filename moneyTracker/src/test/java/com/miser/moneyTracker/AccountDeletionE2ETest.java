package com.miser.moneyTracker;

import com.miser.moneyTracker.client.IdentityProviderAdmin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** DELETE /api/me removes everything the user owns and their identity. */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class, AccountDeletionE2ETest.FakeIdp.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class AccountDeletionE2ETest {

    @TestConfiguration(proxyBeanMethods = false)
    static class FakeIdp {
        @Bean @Primary
        RecordingIdp recordingIdp() { return new RecordingIdp(); }
    }

    static class RecordingIdp implements IdentityProviderAdmin {
        final List<String> deleted = new ArrayList<>();
        boolean enabled = true;
        @Override public boolean getEnabled() { return enabled; }
        @Override public void deleteIdentity(String subject) { deleted.add(subject); }
    }

    private static final String CSV = """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            01/04/2025,UPI-SWIGGY-swiggy@icici,450.00,,"12,550.00"
            03/04/2025,ACME CORP SALARY APR,,"85,000.00","97,550.00"
            """;

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private RecordingIdp idp;
    @Autowired private JdbcClient jdbc;

    @BeforeEach
    void reset() {
        idp.deleted.clear();
        idp.enabled = true;
    }

    @Test
    void deletesAllDataFilesAndIdentity() throws Exception {
        String token = TestJwtConfiguration.token("kc-delete-me", "deleteme@test.com", "Delete Me");
        String bystander = TestJwtConfiguration.token("kc-bystander", "bystander@test.com", "Bystander");
        long userId = seed(token);
        long bystanderId = seed(bystander);

        assertEquals(HttpStatus.NO_CONTENT, delete(token).getStatusCode());
        assertEquals(List.of("kc-delete-me"), idp.deleted);

        for (String table : List.of("transactions", "statements", "accounts", "budgets", "savings_goals")) {
            assertEquals(0, count(table, userId), table + " rows left behind");
            assertTrue(count(table, bystanderId) > 0, "other user's " + table + " must be untouched");
        }
        assertEquals(0L, jdbc.sql("select count(*) from users where id = :u").param("u", userId)
                .query(Long.class).single());

        // Signing in again (e.g. before the IdP deletion propagated) yields a fresh, empty account.
        JsonNode me = get(token, "/api/me");
        assertNotEquals(userId, me.get("id").asLong());
        assertEquals(0, get(token, "/api/transactions").get("content").size());
    }

    @Test
    void refusesWhenIdentityProviderIsNotConfiguredAndKeepsData() throws Exception {
        String token = TestJwtConfiguration.token("kc-keep-me", "keepme@test.com", "Keep Me");
        long userId = seed(token);
        idp.enabled = false;

        ResponseEntity<String> response = delete(token);
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals("IDENTITY_DELETE_FAILED", objectMapper.readTree(response.getBody()).get("code").asText());
        assertTrue(idp.deleted.isEmpty());
        assertTrue(count("transactions", userId) > 0, "nothing may be deleted when deletion can't complete");
    }

    @Test
    void requiresAuthentication() {
        assertEquals(HttpStatus.UNAUTHORIZED,
                rest.exchange("/api/me", HttpMethod.DELETE, HttpEntity.EMPTY, String.class).getStatusCode());
    }

    // --- helpers ---

    private long seed(String token) throws Exception {
        long userId = get(token, "/api/me").get("id").asLong();
        long bankId = get(token, "/api/banks").get(0).get("id").asLong();
        long accountId = send(token, "/api/accounts", HttpMethod.POST,
                Map.of("bankId", bankId, "nickname", "Main", "accountType", "SAVINGS", "currency", "INR")).get("id").asLong();

        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource((CSV + "#" + token.hashCode()).getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return "s.csv"; }
        });
        body.add("accountId", String.valueOf(accountId));
        assertEquals(HttpStatus.CREATED, rest.postForEntity("/api/statements/upload",
                new HttpEntity<>(body, headers), String.class).getStatusCode());

        long categoryId = get(token, "/api/categories").get(0).get("id").asLong();
        send(token, "/api/budgets/" + categoryId, HttpMethod.PUT, Map.of("monthlyLimit", 1000));
        send(token, "/api/goals", HttpMethod.POST, Map.of("name", "Trip", "targetAmount", 50000));
        return userId;
    }

    private long count(String table, long userId) {
        return jdbc.sql("select count(*) from " + table + " where user_id = :u").param("u", userId)
                .query(Long.class).single();
    }

    private ResponseEntity<String> delete(String token) {
        return rest.exchange("/api/me", HttpMethod.DELETE, new HttpEntity<>(auth(token)), String.class);
    }

    private JsonNode get(String token, String url) throws Exception {
        ResponseEntity<String> r = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(auth(token)), String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode(), url + " -> " + r.getBody());
        return objectMapper.readTree(r.getBody());
    }

    private JsonNode send(String token, String url, HttpMethod method, Object body) throws Exception {
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> r = rest.exchange(url, method, new HttpEntity<>(body, headers), String.class);
        assertTrue(r.getStatusCode().is2xxSuccessful(), url + " -> " + r.getBody());
        return objectMapper.readTree(r.getBody());
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
