package com.miser.moneyTracker.user

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatusCode
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

/** Operations on the user's identity in the identity provider (Keycloak). */
interface IdentityProviderAdmin {
    /** True when credentials for the admin API are configured. */
    val enabled: Boolean

    /** Deletes the identity with this OIDC subject. Already-deleted identities count as success. */
    fun deleteIdentity(subject: String)
}

class IdentityProviderException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/**
 * Keycloak admin REST client authenticating as the confidential `miser-backend`
 * client (client-credentials grant). Its service account only holds
 * realm-management/manage-users. Talks to Keycloak's internal URL so the
 * admin API never has to be exposed publicly.
 */
@Component
class KeycloakAdminClient(
    @Value("\${app.keycloak.admin.url:}") baseUrl: String,
    @Value("\${app.keycloak.realm:miser}") private val realm: String,
    @Value("\${app.keycloak.admin.client-id:miser-backend}") private val clientId: String,
    @Value("\${app.keycloak.admin.client-secret:}") private val clientSecret: String,
) : IdentityProviderAdmin {

    private val log = LoggerFactory.getLogger(javaClass)
    private val http = RestClient.builder().baseUrl(baseUrl.trimEnd('/')).build()

    override val enabled: Boolean = baseUrl.isNotBlank() && clientSecret.isNotBlank()

    private data class TokenResponse(val access_token: String)

    override fun deleteIdentity(subject: String) {
        if (!enabled) throw IdentityProviderException("Identity provider admin access is not configured")
        require(subject.matches(Regex("[A-Za-z0-9-]{1,64}"))) { "Unexpected subject format" }
        val token = try {
            val form = LinkedMultiValueMap<String, String>().apply {
                add("grant_type", "client_credentials")
                add("client_id", clientId)
                add("client_secret", clientSecret)
            }
            http.post().uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve().body<TokenResponse>()?.access_token
                ?: throw IdentityProviderException("Empty token response")
        } catch (e: IdentityProviderException) {
            throw e
        } catch (e: Exception) {
            throw IdentityProviderException("Could not authenticate to the identity provider", e)
        }
        try {
            http.delete().uri("/admin/realms/{realm}/users/{id}", realm, subject)
                .header("Authorization", "Bearer $token")
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError) { _, response ->
                    if (response.statusCode.value() != 404) {
                        throw IdentityProviderException("Identity provider refused deletion: ${response.statusCode.value()}")
                    }
                    log.info("Identity already absent in the identity provider")
                }
                .toBodilessEntity()
        } catch (e: IdentityProviderException) {
            throw e
        } catch (e: HttpClientErrorException) {
            throw IdentityProviderException("Identity provider refused deletion: ${e.statusCode.value()}", e)
        } catch (e: Exception) {
            throw IdentityProviderException("Could not reach the identity provider", e)
        }
    }
}
