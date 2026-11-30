package com.miser.moneyTracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

/** The published OpenAPI spec matches the real API (the Dart client is generated from it). */
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenApiContractTest {

    @Autowired private TestRestTemplate rest;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void specDescribesTheRealContract() throws Exception {
        JsonNode spec = objectMapper.readTree(rest.getForObject("/v3/api-docs", String.class));

        JsonNode upload = spec.at("/paths/~1api~1statements~1upload/post");
        assertTrue(upload.path("parameters").isEmpty(), "upload takes no query parameters (password never in URL)");
        JsonNode form = upload.at("/requestBody/content/multipart~1form-data/schema");
        JsonNode formSchema = form.has("$ref")
                ? spec.at("/components/schemas/" + form.get("$ref").asText().replace("#/components/schemas/", ""))
                : form;
        assertEquals("binary", formSchema.at("/properties/file/format").asText());
        assertTrue(formSchema.at("/properties/password").isObject());
        assertTrue(formSchema.at("/properties/accountId").isObject());

        assertEquals("bearer", spec.at("/components/securitySchemes/keycloak/scheme").asText());
        assertTrue(spec.at("/security/0").has("keycloak"), "global bearer requirement");
        assertTrue(spec.at("/paths/~1api~1app~1config/get/security").isArray(), "public endpoint overrides security");
        assertTrue(spec.at("/paths/~1api~1app~1config/get/security").isEmpty());

        assertTrue(spec.at("/paths/~1api~1dashboard~1summary/get/responses/200/content/*~1*/schema/$ref").asText()
                .endsWith("/Summary"), "dashboard responses are typed");
        assertEquals("binary", spec.at("/paths/~1api~1me~1export/get/responses/200/content/application~1zip/schema/format").asText());
    }
}
