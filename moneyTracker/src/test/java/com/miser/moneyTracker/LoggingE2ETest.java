package com.miser.moneyTracker;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Production log format (ECS JSON) with request ids, and proof that secrets
 * and statement contents never reach the logs.
 */
@ExtendWith(OutputCaptureExtension.class)
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.upload-dir=${java.io.tmpdir}/moneytracker-test-uploads",
        "logging.structured.format.console=ecs",
        "logging.structured.ecs.service.name=miser-backend"})
class LoggingE2ETest {

    private static final String PDF_PASSWORD = "Pdf-Pass-5ecret!";
    private static final String WRONG_PASSWORD = "Wr0ng-Guess-XYZ";
    private static final String NARRATION = "CONFIDENTIAL-NARRATION-MARKER";

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void logsAreJsonWithRequestIdsAndNeverContainSecrets(CapturedOutput output) throws Exception {
        String token = TestJwtConfiguration.token("kc-logging", "logging-user@test.com", "Log User");
        long accountId = account(token);
        byte[] pdf = encryptedPdf();

        // wrong password (logged as a failure), then a garbage file, then success
        ResponseEntity<String> wrong = upload(token, accountId, pdf, WRONG_PASSWORD, "a.pdf");
        assertEquals(422, wrong.getStatusCode().value());
        String requestId = wrong.getHeaders().getFirst("X-Request-Id");
        assertNotNull(requestId);
        assertEquals(422, upload(token, accountId, "garbage".getBytes(), null, "b.pdf").getStatusCode().value());
        assertEquals(HttpStatus.CREATED, upload(token, accountId, pdf, PDF_PASSWORD, "c.pdf").getStatusCode());

        // a client-supplied id is reused only when it is a safe token
        HttpHeaders custom = new HttpHeaders();
        custom.set("X-Request-Id", "caddy-1234567890");
        assertEquals("caddy-1234567890", rest.exchange("/readyz", HttpMethod.GET, new HttpEntity<>(custom), String.class)
                .getHeaders().getFirst("X-Request-Id"));
        custom.set("X-Request-Id", "bad id <script>\"} injected");
        assertNotEquals("bad id <script>\"} injected", rest.exchange("/readyz", HttpMethod.GET, new HttpEntity<>(custom), String.class)
                .getHeaders().getFirst("X-Request-Id"));

        String logs = output.getAll();
        for (String secret : new String[]{PDF_PASSWORD, WRONG_PASSWORD, token, NARRATION, "logging-user@test.com"}) {
            assertFalse(logs.contains(secret), "secret or statement content leaked into logs");
        }

        // the failure is logged as structured JSON carrying the request id
        JsonNode failure = logs.lines().filter(l -> l.startsWith("{") && l.contains("Failed to parse statement"))
                .map(objectMapper::readTree).findFirst().orElseThrow();
        assertEquals("miser-backend", failure.at("/service/name").asText(failure.path("service.name").asText()));
        assertEquals("WARN", failure.path("log.level").asText(failure.at("/log/level").asText()));
        assertTrue(failure.toString().contains(requestId), "request id in the log event: " + failure);
    }

    private ResponseEntity<String> upload(String token, long accountId, byte[] bytes, String password, String name) {
        HttpHeaders headers = auth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(bytes) {
            @Override public String getFilename() { return name; }
        });
        body.add("accountId", String.valueOf(accountId));
        if (password != null) body.add("password", password);
        return rest.postForEntity("/api/statements/upload", new HttpEntity<>(body, headers), String.class);
    }

    private long account(String token) throws Exception {
        HttpHeaders json = auth(token);
        json.setContentType(MediaType.APPLICATION_JSON);
        long bankId = objectMapper.readTree(rest.exchange("/api/banks", HttpMethod.GET, new HttpEntity<>(auth(token)),
                String.class).getBody()).get(0).get("id").asLong();
        return objectMapper.readTree(rest.postForEntity("/api/accounts", new HttpEntity<>(Map.of("bankId", bankId,
                "nickname", "L", "accountType", "SAVINGS", "currency", "INR"), json), String.class).getBody())
                .get("id").asLong();
    }

    private static byte[] encryptedPdf() throws Exception {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream c = new PDPageContentStream(doc, page)) {
                c.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                String[] lines = {"HDFC BANK", "02/04/2025 " + NARRATION + " 450.00 9,550.00"};
                float y = 750;
                for (String line : lines) {
                    c.beginText(); c.newLineAtOffset(40, y); c.showText(line); c.endText(); y -= 14;
                }
            }
            StandardProtectionPolicy policy = new StandardProtectionPolicy("owner-x", PDF_PASSWORD, new AccessPermission());
            policy.setEncryptionKeyLength(128);
            doc.protect(policy);
            doc.save(out);
            return out.toByteArray();
        }
    }

    private static HttpHeaders auth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
