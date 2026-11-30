package com.miser.moneyTracker;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Statement files are encrypted at rest; originals can be discarded after parsing. */
class StatementEncryptionE2ETest {

    static final String CSV = """
            Date,Narration,Withdrawal Amt.,Deposit Amt.,Closing Balance
            01/04/2025,UPI-SWIGGY-SECRET-MARKER,450.00,,"12,550.00"
            """;

    @Nested
    @Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
    @AutoConfigureTestRestTemplate
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
            "app.upload-dir=${java.io.tmpdir}/moneytracker-enc-test",
            "app.storage.encryption.keys=k1:MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
            "app.storage.encryption.active-key=k1"})
    class Encrypted extends Support {
        @Value("${app.upload-dir}") String uploadDir;

        @Test
        void storedFileIsCiphertextButExportIsPlaintext() throws Exception {
            String token = TestJwtConfiguration.token("kc-enc", "enc@test.com", "Enc");
            long statementId = upload(token, "enc-1");
            String key = jdbc.sql("select file_url from statements where id = :id").param("id", statementId)
                    .query(String.class).single();
            byte[] onDisk = Files.readAllBytes(Path.of(uploadDir).toAbsolutePath().normalize().resolve(key));
            assertEquals("MSE1", new String(onDisk, 0, 4, StandardCharsets.US_ASCII));
            assertFalse(new String(onDisk, StandardCharsets.ISO_8859_1).contains("SECRET-MARKER"));

            String exported = exportedFiles(token);
            assertTrue(exported.contains("SECRET-MARKER"), "export decrypts the original");
        }
    }

    @Nested
    @Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
    @AutoConfigureTestRestTemplate
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
            "app.upload-dir=${java.io.tmpdir}/moneytracker-discard-test",
            "app.storage.retain-originals=false"})
    class DiscardOriginals extends Support {
        @Test
        void originalIsDeletedButTransactionsRemain() throws Exception {
            String token = TestJwtConfiguration.token("kc-discard", "discard@test.com", "Discard");
            long statementId = upload(token, "discard-1");
            assertNull(jdbc.sql("select file_url from statements where id = :id").param("id", statementId)
                    .query().singleRow().get("file_url"));
            assertEquals(1L, jdbc.sql("select count(*) from transactions where statement_id = :id")
                    .param("id", statementId).query(Long.class).single());
            assertEquals("", exportedFiles(token), "no files to export");
            // deleting a statement without a stored file still works
            assertEquals(HttpStatus.NO_CONTENT, rest.exchange("/api/statements/" + statementId, HttpMethod.DELETE,
                    new HttpEntity<>(auth(token)), String.class).getStatusCode());
        }
    }

    abstract static class Support {
        @Autowired TestRestTemplate rest;
        @Autowired ObjectMapper objectMapper;
        @Autowired JdbcClient jdbc;

        long upload(String token, String marker) throws Exception {
            HttpHeaders json = auth(token);
            json.setContentType(MediaType.APPLICATION_JSON);
            long bankId = objectMapper.readTree(rest.exchange("/api/banks", HttpMethod.GET,
                    new HttpEntity<>(auth(token)), String.class).getBody()).get(0).get("id").asLong();
            long accountId = objectMapper.readTree(rest.postForEntity("/api/accounts", new HttpEntity<>(Map.of(
                    "bankId", bankId, "nickname", marker, "accountType", "SAVINGS", "currency", "INR"), json),
                    String.class).getBody()).get("id").asLong();
            HttpHeaders headers = auth(token);
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource((CSV + "#" + marker).getBytes(StandardCharsets.UTF_8)) {
                @Override public String getFilename() { return "s.csv"; }
            });
            body.add("accountId", String.valueOf(accountId));
            ResponseEntity<String> r = rest.postForEntity("/api/statements/upload", new HttpEntity<>(body, headers), String.class);
            assertEquals(HttpStatus.CREATED, r.getStatusCode(), r.getBody());
            return objectMapper.readTree(r.getBody()).get("id").asLong();
        }

        String exportedFiles(String token) throws Exception {
            ResponseEntity<byte[]> r = rest.exchange("/api/me/export?includeFiles=true", HttpMethod.GET,
                    new HttpEntity<>(auth(token)), byte[].class);
            assertEquals(HttpStatus.OK, r.getStatusCode());
            StringBuilder files = new StringBuilder();
            try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(r.getBody()))) {
                for (ZipEntry e; (e = zip.getNextEntry()) != null; ) {
                    if (e.getName().startsWith("statement-files/")) files.append(new String(zip.readAllBytes(), StandardCharsets.UTF_8));
                }
            }
            return files.toString();
        }

        static HttpHeaders auth(String token) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            return headers;
        }
    }
}
