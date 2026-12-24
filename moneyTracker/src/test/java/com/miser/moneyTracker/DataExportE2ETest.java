package com.miser.moneyTracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import com.miser.moneyTracker.storage.StatementStorage;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

/** GET /api/me/export returns only the caller's data, as a ZIP. */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads")
class DataExportE2ETest {

    private static final String CSV = """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            01/04/2025,UPI-SWIGGY-swiggy@icici,450.00,,"12,550.00"
            03/04/2025,"ACME CORP, SALARY APR",,"85,000.00","97,550.00"
            """;

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private StatementStorage storage;
    @Autowired private JdbcClient jdbc;

    @Test
    void exportsOwnDataWithOptionalFiles() throws Exception {
        String token = TestJwtConfiguration.token("kc-export", "export@test.com", "Exporter");
        String other = TestJwtConfiguration.token("kc-export-other", "export-other@test.com", "Other");
        seed(token, "MINE");
        seed(other, "THEIRS");

        Map<String, byte[]> zip = download(token, "/api/me/export");
        assertTrue(zip.keySet().containsAll(java.util.List.of("README.txt", "profile.json", "accounts.json",
                "credit_cards.json", "statements.json", "transactions.json", "transactions.csv", "budgets.json",
                "goals.json", "goal_contributions.json", "suggestion_feedback.json")), zip.keySet().toString());
        assertTrue(zip.keySet().stream().noneMatch(k -> k.startsWith("statement-files/")));

        JsonNode profile = objectMapper.readTree(zip.get("profile.json"));
        assertEquals("export@test.com", profile.get(0).get("email").asText());
        assertNull(profile.get(0).get("password_hash"), "internal fields must not be exported");

        JsonNode transactions = objectMapper.readTree(zip.get("transactions.json"));
        assertEquals(2, transactions.size());
        assertEquals("2025-04-01", transactions.get(0).get("transaction_date").asText());
        String csv = new String(zip.get("transactions.csv"), StandardCharsets.UTF_8);
        assertEquals(3, csv.strip().split("\r?\n").length, "header + 2 rows");
        assertTrue(csv.contains("\"ACME CORP, SALARY APR\""), "commas are quoted");

        String all = new String(zip.get("accounts.json"), StandardCharsets.UTF_8)
                + new String(zip.get("goals.json"), StandardCharsets.UTF_8);
        assertTrue(all.contains("MINE") && !all.contains("THEIRS"), "only the caller's data");
        assertNull(objectMapper.readTree(zip.get("statements.json")).get(0).get("file_url"));

        Map<String, byte[]> withFiles = download(token, "/api/me/export?includeFiles=true");
        Map.Entry<String, byte[]> fileEntry = withFiles.entrySet().stream()
                .filter(e -> e.getKey().startsWith("statement-files/")).findFirst().orElseThrow();
        assertTrue(fileEntry.getKey().matches("statement-files/\\d+-s\\.csv"), fileEntry.getKey());
        byte[] file = fileEntry.getValue();
        assertTrue(new String(file, StandardCharsets.UTF_8).contains("UPI-SWIGGY"));
    }

    @Test
    void skipsAStatementFileThatIsMissingFromStorage() throws Exception {
        String token = TestJwtConfiguration.token("kc-export-missing", "export-missing@test.com", "Missing");
        seed(token, "FIRST");
        seed(token, "SECOND");
        java.util.List<String> keys = jdbc.sql("""
                select s.file_url from statements s join users u on u.id = s.user_id
                where u.email = 'export-missing@test.com' order by s.id""").query(String.class).list();
        assertEquals(2, keys.size());
        storage.delete(keys.get(0));

        Map<String, byte[]> zip = download(token, "/api/me/export?includeFiles=true");
        java.util.List<String> files = zip.keySet().stream().filter(k -> k.startsWith("statement-files/")).toList();
        assertEquals(1, files.size(), "the missing file is left out, the rest still export");
        assertTrue(new String(zip.get(files.get(0)), StandardCharsets.UTF_8).contains("#SECOND"));
        assertEquals(2, objectMapper.readTree(zip.get("statements.json")).size(), "both statements are still listed");
    }

    @Test
    void requiresAuthentication() {
        assertEquals(HttpStatus.UNAUTHORIZED, rest.getForEntity("/api/me/export", String.class).getStatusCode());
    }

    private Map<String, byte[]> download(String token, String url) throws Exception {
        ResponseEntity<byte[]> r = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(auth(token)), byte[].class);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals("application/zip", r.getHeaders().getContentType().toString());
        assertTrue(r.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).contains("miser-export-"));
        Map<String, byte[]> entries = new HashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(r.getBody()))) {
            for (ZipEntry e; (e = zip.getNextEntry()) != null; ) entries.put(e.getName(), zip.readAllBytes());
        }
        return entries;
    }

    private void seed(String token, String marker) throws Exception {
        long bankId = get(token, "/api/banks").get(0).get("id").asLong();
        long accountId = send(token, "/api/accounts", HttpMethod.POST,
                Map.of("bankId", bankId, "nickname", marker, "accountType", "SAVINGS", "currency", "INR")).get("id").asLong();
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource((CSV + "#" + marker).getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return "s.csv"; }
        });
        body.add("accountId", String.valueOf(accountId));
        assertEquals(HttpStatus.CREATED, rest.postForEntity("/api/statements/upload",
                new HttpEntity<>(body, headers), String.class).getStatusCode());
        send(token, "/api/goals", HttpMethod.POST, Map.of("name", marker + " goal", "targetAmount", 1000));
    }

    private JsonNode get(String token, String url) throws Exception {
        ResponseEntity<String> r = rest.exchange(url, HttpMethod.GET, new HttpEntity<>(auth(token)), String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode(), url);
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
