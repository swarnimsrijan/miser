package com.miser.moneyTracker.account

import com.miser.moneyTracker.common.exception.ResourceNotFoundException
import com.miser.moneyTracker.storage.StatementStorage
import com.miser.moneyTracker.user.CurrentUserService
import io.swagger.v3.oas.annotations.Operation
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/** What deleting an account or card would take with it, so the user can confirm knowingly. */
data class SourceUsage(val statements: Long, val transactions: Long, val upiIds: Long)

/**
 * Deletes one bank account, wallet or credit card with everything filed under it:
 * its statements (and their stored files), its transactions and its UPI IDs.
 * A transfer matched against one of its transactions on another account stops
 * being a transfer, so that money shows up as spending or income again.
 */
@Service
class SourceDeletionService(
    private val jdbc: JdbcClient,
    private val storage: StatementStorage,
    private val tx: TransactionTemplate,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    enum class Kind(val table: String, val column: String, val notFound: String) {
        ACCOUNT("accounts", "account_id", "Account not found"),
        CARD("credit_cards", "credit_card_id", "Card not found"),
    }

    fun usage(userId: Long, kind: Kind, id: Long): SourceUsage {
        requireOwned(userId, kind, id)
        fun count(table: String) = jdbc.sql("select count(*) from $table where ${kind.column} = :id and user_id = :u")
            .param("id", id).param("u", userId).query(Long::class.java).single()
        return SourceUsage(count("statements"), count("transactions"), count("upi_ids"))
    }

    fun delete(userId: Long, kind: Kind, id: Long) {
        val files = tx.execute {
            requireOwned(userId, kind, id)
            val p = mapOf("id" to id, "u" to userId)
            val keys = jdbc.sql("select file_url from statements where ${kind.column} = :id and user_id = :u and file_url is not null")
                .params(p).query(String::class.java).list()
            // Partners elsewhere were only "not spending" because of the pair; they count again.
            jdbc.sql(
                """
                update transactions set is_transfer = false, transfer_pair_id = null
                where user_id = :u and transfer_pair_id in (select id from transactions where ${kind.column} = :id and user_id = :u)
                """
            ).params(p).update()
            jdbc.sql("delete from transactions where ${kind.column} = :id and user_id = :u").params(p).update()
            jdbc.sql("delete from statements where ${kind.column} = :id and user_id = :u").params(p).update()
            // upi_ids cascade.
            jdbc.sql("delete from ${kind.table} where id = :id and user_id = :u").params(p).update()
            keys
        }.orEmpty().filterNotNull()

        val failed = files.count { key ->
            runCatching { storage.delete(key) }.isFailure
        }
        if (failed > 0) log.warn("{} {} deleted; {} statement file(s) could not be removed", kind, id, failed)
    }

    private fun requireOwned(userId: Long, kind: Kind, id: Long) {
        val owned = jdbc.sql("select count(*) from ${kind.table} where id = :id and user_id = :u")
            .param("id", id).param("u", userId).query(Long::class.java).single() > 0
        if (!owned) throw ResourceNotFoundException(kind.notFound)
    }
}

@RestController
class SourceDeletionController(private val service: SourceDeletionService, private val currentUser: CurrentUserService) {

    @Operation(operationId = "accountUsage")
    @GetMapping("/api/accounts/{id}/usage")
    fun accountUsage(@PathVariable id: Long) = service.usage(currentUser.getCurrentUserId(), SourceDeletionService.Kind.ACCOUNT, id)

    @Operation(operationId = "deleteAccount")
    @DeleteMapping("/api/accounts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteAccount(@PathVariable id: Long) = service.delete(currentUser.getCurrentUserId(), SourceDeletionService.Kind.ACCOUNT, id)

    @Operation(operationId = "creditCardUsage")
    @GetMapping("/api/credit-cards/{id}/usage")
    fun cardUsage(@PathVariable id: Long) = service.usage(currentUser.getCurrentUserId(), SourceDeletionService.Kind.CARD, id)

    @Operation(operationId = "deleteCreditCard")
    @DeleteMapping("/api/credit-cards/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteCard(@PathVariable id: Long) = service.delete(currentUser.getCurrentUserId(), SourceDeletionService.Kind.CARD, id)
}
