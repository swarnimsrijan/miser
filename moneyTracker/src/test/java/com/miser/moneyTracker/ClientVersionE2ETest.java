package com.miser.moneyTracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.client.min-version=1.2.0", "app.client.latest-version=1.4.0",
        "app.client.android-store-url=https://play.google.com/store/apps/details?id=com.example"})
class ClientVersionE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void configIsPublic() throws Exception {
        ResponseEntity<String> r = rest.getForEntity("/api/app/config", String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        JsonNode body = objectMapper.readTree(r.getBody());
        assertEquals("1.2.0", body.get("minSupportedVersion").asText());
        assertEquals("1.4.0", body.get("latestVersion").asText());
        assertTrue(body.get("storeUrls").get("android").asText().startsWith("https://play.google.com"));
    }

    @Test
    void outdatedAppsGet426BeforeAuthAndCurrentOnesPassThrough() throws Exception {
        String token = TestJwtConfiguration.token("kc-version", "version@test.com", "V");

        ResponseEntity<String> old = call("/api/me", token, "1.1.9+3");
        assertEquals(426, old.getStatusCode().value());
        assertEquals("UPGRADE_REQUIRED", objectMapper.readTree(old.getBody()).get("code").asText());
        assertEquals(426, call("/api/me", null, "1.0.0").getStatusCode().value(), "even without a token");

        assertEquals(HttpStatus.OK, call("/api/me", token, "1.2.0").getStatusCode());
        assertEquals(HttpStatus.OK, call("/api/me", token, null).getStatusCode(), "web sends no version");
        assertEquals(HttpStatus.OK, call("/api/app/config", null, "0.1.0").getStatusCode(),
                "old apps can still read the config to show the update screen");
    }

    private ResponseEntity<String> call(String url, String token, String version) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        if (version != null) headers.set("X-App-Version", version);
        return rest.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
    }
}
