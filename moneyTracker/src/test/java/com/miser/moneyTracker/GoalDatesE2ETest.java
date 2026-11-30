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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Goal target dates: accepted formats and clearing. */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GoalDatesE2ETest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;
    private final String token = TestJwtConfiguration.token("kc-goal-dates", "goaldates@test.com", "G");

    @Test
    void acceptsPlainDatesAndTheAppsLocalMidnightFormat() throws Exception {
        assertEquals("2030-12-01", create("2030-12-01").get("targetDate").asText());
        // Dart's DateTime(2030, 12, 1).toIso8601String(), which the generated client sends.
        assertEquals("2030-12-01", create("2030-12-01T00:00:00.000").get("targetDate").asText());
    }

    @Test
    void targetDateCanBeClearedButIsKeptWhenOmitted() throws Exception {
        long id = create("2031-06-30").get("id").asLong();

        JsonNode renamed = patch(id, Map.of("name", "Renamed"));
        assertEquals("2031-06-30", renamed.get("targetDate").asText(), "omitted date is unchanged");

        JsonNode cleared = patch(id, Map.of("clearTargetDate", true));
        assertTrue(cleared.get("targetDate").isNull());
        assertTrue(cleared.get("requiredMonthly").isNull());
        assertTrue(cleared.get("onTrack").isNull());

        assertEquals("2032-01-31", patch(id, Map.of("targetDate", "2032-01-31")).get("targetDate").asText());

        HttpHeaders headers = json();
        ResponseEntity<String> both = rest.exchange("/api/goals/" + id, HttpMethod.PATCH,
                new HttpEntity<>(Map.of("targetDate", "2033-01-01", "clearTargetDate", true), headers), String.class);
        assertEquals(HttpStatus.BAD_REQUEST, both.getStatusCode());
    }

    private JsonNode create(String date) throws Exception {
        ResponseEntity<String> r = rest.postForEntity("/api/goals",
                new HttpEntity<>(Map.of("name", "Trip", "targetAmount", 100000, "targetDate", date), json()), String.class);
        assertEquals(HttpStatus.CREATED, r.getStatusCode(), r.getBody());
        return objectMapper.readTree(r.getBody());
    }

    private JsonNode patch(long id, Map<String, Object> body) throws Exception {
        ResponseEntity<String> r = rest.exchange("/api/goals/" + id, HttpMethod.PATCH, new HttpEntity<>(body, json()), String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode(), r.getBody());
        return objectMapper.readTree(r.getBody());
    }

    private HttpHeaders json() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
