package com.miser.moneyTracker.client.impl;

import com.miser.moneyTracker.client.IdentityProviderAdmin;
import com.miser.moneyTracker.exception.IdentityProviderException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.regex.Pattern;

/**
 * Keycloak admin REST client authenticating as the confidential {@code miser-backend}
 * client (client-credentials grant). Its service account only holds
 * realm-management/manage-users. Talks to Keycloak's internal URL so the
 * admin API never has to be exposed publicly.
 */
@Slf4j
@Component
public class KeycloakAdminClient implements IdentityProviderAdmin {

    private static final Pattern SUBJECT = Pattern.compile("[A-Za-z0-9-]{1,64}");

    private final String realm;
    private final String clientId;
    private final String clientSecret;
    private final RestClient http;
    private final boolean enabled;

    public KeycloakAdminClient(
            @Value("${app.keycloak.admin.url:}") String baseUrl,
            @Value("${app.keycloak.realm:miser}") String realm,
            @Value("${app.keycloak.admin.client-id:miser-backend}") String clientId,
            @Value("${app.keycloak.admin.client-secret:}") String clientSecret) {
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.http = RestClient.builder().baseUrl(baseUrl.replaceAll("/+$", "")).build();
        this.enabled = !baseUrl.isBlank() && !clientSecret.isBlank();
    }

    record TokenResponse(String access_token) {
    }

    @Override
    public boolean getEnabled() {
        return enabled;
    }

    @Override
    public void deleteIdentity(String subject) {
        if (!enabled) throw new IdentityProviderException("Identity provider admin access is not configured");
        if (!SUBJECT.matcher(subject).matches()) throw new IllegalArgumentException("Unexpected subject format");
        String token;
        try {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            TokenResponse response = http.post().uri("/realms/{realm}/protocol/openid-connect/token", realm)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve().body(TokenResponse.class);
            token = response != null ? response.access_token() : null;
            if (token == null) throw new IdentityProviderException("Empty token response");
        } catch (IdentityProviderException e) {
            throw e;
        } catch (Exception e) {
            throw new IdentityProviderException("Could not authenticate to the identity provider", e);
        }
        try {
            http.delete().uri("/admin/realms/{realm}/users/{id}", realm, subject)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        if (response.getStatusCode().value() != 404) {
                            throw new IdentityProviderException(
                                    "Identity provider refused deletion: " + response.getStatusCode().value());
                        }
                        log.info("Identity already absent in the identity provider");
                    })
                    .toBodilessEntity();
        } catch (IdentityProviderException e) {
            throw e;
        } catch (HttpClientErrorException e) {
            throw new IdentityProviderException("Identity provider refused deletion: " + e.getStatusCode().value(), e);
        } catch (Exception e) {
            throw new IdentityProviderException("Could not reach the identity provider", e);
        }
    }
}
