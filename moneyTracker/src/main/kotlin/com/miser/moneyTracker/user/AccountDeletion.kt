package com.miser.moneyTracker.user

import com.miser.moneyTracker.storage.StatementStorage
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/**
 * Permanently deletes the signed-in user: all financial data, uploaded
 * statement files, the local user row, and finally the identity in Keycloak.
 * Local data goes first in one transaction. If the identity provider step
 * fails afterwards, the user can sign in again (an empty account is
 * provisioned) and retry, so nothing is left half-deleted.
 */
@Service
class AccountDeletionService(
    private val jdbc: JdbcClient,
    private val storage: StatementStorage,
    private val identityProvider: IdentityProviderAdmin,
    private val currentUser: CurrentUserService,
    private val transactions: TransactionTemplate,
    private val metrics: com.miser.moneyTracker.metrics.MiserMetrics,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun deleteCurrentAccount() {
        if (!identityProvider.enabled) {
            metrics.accountDeleted("not_configured")
            throw IdentityProviderException("Account deletion is not configured on this server")
        }
        val subject = (SecurityContextHolder.getContext().authentication as? JwtAuthenticationToken)?.token?.subject
            ?: throw AccessDeniedException("Not authenticated")
        val userId = currentUser.getCurrentUserId()

        val files = transactions.execute {
            val keys = jdbc.sql("select file_url from statements where user_id = :u")
                .param("u", userId).query(String::class.java).list()
            for (sql in listOf(
                "delete from transactions where user_id = :u",
                "delete from statements where user_id = :u",
                "delete from accounts where user_id = :u",
                "delete from credit_cards where user_id = :u",
                // budgets, savings_goals, goal_contributions, suggestion_feedback, payee_rules and upi_ids cascade from users
                "delete from users where id = :u",
            )) {
                jdbc.sql(sql).param("u", userId).update()
            }
            keys
        }.orEmpty()

        var failedFiles = 0
        files.filterNotNull().forEach { key ->
            try {
                storage.delete(key)
            } catch (e: RuntimeException) {
                failedFiles++
            }
        }
        if (failedFiles > 0) log.warn("Account {} deleted; {} statement file(s) could not be removed", userId, failedFiles)

        try {
            identityProvider.deleteIdentity(subject)
        } catch (e: IdentityProviderException) {
            metrics.accountDeleted("identity_failed")
            throw e
        }
        metrics.accountDeleted("deleted")
        log.info("Account {} deleted", userId)
    }
}

@RestController
@RequestMapping("/api/me")
class AccountDeletionController(private val deletion: AccountDeletionService) {

    /**
     * Permanently deletes the account and all its data (required by the App
     * Store and Play Store for apps with sign-up). Irreversible.
     */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteMe() = deletion.deleteCurrentAccount()

    @ExceptionHandler(IdentityProviderException::class)
    fun identityProviderFailure(e: IdentityProviderException): ResponseEntity<Map<String, Any>> =
        ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(
            mapOf("status" to 502, "code" to "IDENTITY_DELETE_FAILED",
                "message" to "Your data was not fully deleted. Please try again. (${e.message})")
        )
}
