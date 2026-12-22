package com.miser.moneyTracker.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documents that every API call needs a Keycloak bearer token (except endpoints marked otherwise). */
@Configuration
public class OpenApiConfig {

    public static final String BEARER = "keycloak";

    @Bean
    public OpenAPI miserOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Miser API").version("v1"))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                        .description("Keycloak access token (authorization code + PKCE)")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
