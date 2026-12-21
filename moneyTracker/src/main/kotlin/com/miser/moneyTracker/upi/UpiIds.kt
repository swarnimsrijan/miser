package com.miser.moneyTracker.upi

import com.miser.moneyTracker.common.exception.ResourceNotFoundException
import com.miser.moneyTracker.user.CurrentUserService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.dao.DuplicateKeyException
import org.springframework.http.HttpStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.Locale

data class UpiIdRequest(
    /** The VPA, e.g. name@okhdfcbank. */
    @field:NotBlank
    @field:Size(max = 100)
    @field:Pattern(regexp = "^[A-Za-z0-9._-]{2,64}@[A-Za-z0-9.-]{2,32}$", message = "Looks like name@bank")
    val handle: String?,
    /** Google Pay, PhonePe, Paytm, BHIM, CRED, slice, ... */
    @field:Size(max = 40) val app: String? = null,
    /** Exactly one of these: what the UPI ID pays from. */
    val accountId: Long? = null,
    val creditCardId: Long? = null,
)

data class UpiIdResponse(
    val id: Long,
    val handle: String,
    val app: String?,
    val accountId: Long?,
    val creditCardId: Long?,
    /** "ACCOUNT-3" / "CARD-7", matching the home breakdown's source keys. */
    val sourceKey: String,
    val createdAt: LocalDateTime,
)

/** The user's UPI IDs. Each pays from one bank account, wallet or (RuPay) credit card. */
@Service
class UpiIdService(private val jdbc: JdbcClient) {

    @Transactional(readOnly = true)
    fun list(userId: Long): List<UpiIdResponse> =
        jdbc.sql("select * from upi_ids where user_id = :u order by handle").param("u", userId).query(::toResponse).list()

    @Transactional
    fun create(userId: Long, request: UpiIdRequest): UpiIdResponse {
        requireOwnedSource(userId, request)
        val id = try {
            jdbc.sql(
                """
                insert into upi_ids (user_id, handle, app, account_id, credit_card_id)
                values (:u, :h, :a, :acc, :card) returning id
                """
            ).param("u", userId).param("h", request.handle!!.trim().lowercase(Locale.ENGLISH))
                .param("a", request.app?.trim()?.takeIf { it.isNotEmpty() })
                .param("acc", request.accountId).param("card", request.creditCardId)
                .query(Long::class.java).single()
        } catch (e: DuplicateKeyException) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "You already added this UPI ID")
        }
        return jdbc.sql("select * from upi_ids where id = :id").param("id", id).query(::toResponse).single()
    }

    @Transactional
    fun update(userId: Long, id: Long, request: UpiIdRequest): UpiIdResponse {
        val source = requireOwnedSource(userId, request)
        val n = try {
            jdbc.sql(
                """
                update upi_ids set handle = :h, app = :a, account_id = :acc, credit_card_id = :card
                where id = :id and user_id = :u
                """
            ).param("id", id).param("u", userId)
                .param("h", request.handle!!.trim().lowercase(Locale.ENGLISH))
                .param("a", request.app?.trim()?.takeIf { it.isNotEmpty() })
                .param("acc", source.first).param("card", source.second)
                .update()
        } catch (e: DuplicateKeyException) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "You already added this UPI ID")
        }
        if (n == 0) throw ResourceNotFoundException("UPI ID not found")
        return jdbc.sql("select * from upi_ids where id = :id").param("id", id).query(::toResponse).single()
    }

    /** The one account or card the UPI ID pays from, checked to be the user's own. */
    private fun requireOwnedSource(userId: Long, request: UpiIdRequest): Pair<Long?, Long?> {
        require((request.accountId == null) != (request.creditCardId == null)) {
            "Link the UPI ID to exactly one account or card"
        }
        val owns = if (request.accountId != null) {
            jdbc.sql("select count(*) from accounts where id = :id and user_id = :u").param("id", request.accountId)
        } else {
            jdbc.sql("select count(*) from credit_cards where id = :id and user_id = :u").param("id", request.creditCardId)
        }.param("u", userId).query(Int::class.java).single() > 0
        if (!owns) throw ResourceNotFoundException(if (request.accountId != null) "Account not found" else "Card not found")
        return request.accountId to request.creditCardId
    }

    @Transactional
    fun delete(userId: Long, id: Long) {
        val n = jdbc.sql("delete from upi_ids where id = :id and user_id = :u").param("id", id).param("u", userId).update()
        if (n == 0) throw ResourceNotFoundException("UPI ID not found")
    }

    private fun toResponse(rs: java.sql.ResultSet, @Suppress("UNUSED_PARAMETER") row: Int): UpiIdResponse {
        val account = rs.getObject("account_id") as Long?
        val card = rs.getObject("credit_card_id") as Long?
        return UpiIdResponse(
            id = rs.getLong("id"),
            handle = rs.getString("handle"),
            app = rs.getString("app"),
            accountId = account,
            creditCardId = card,
            sourceKey = if (account != null) "ACCOUNT-$account" else "CARD-$card",
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
        )
    }
}

@RestController
@RequestMapping("/api/upi-ids")
class UpiIdController(private val service: UpiIdService, private val currentUser: CurrentUserService) {

    @Operation(operationId = "listUpiIds")
    @GetMapping
    fun list(): List<UpiIdResponse> = service.list(currentUser.getCurrentUserId())

    @Operation(operationId = "createUpiId")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: UpiIdRequest): UpiIdResponse =
        service.create(currentUser.getCurrentUserId(), request)

    @Operation(operationId = "updateUpiId")
    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: UpiIdRequest): UpiIdResponse =
        service.update(currentUser.getCurrentUserId(), id, request)

    @Operation(operationId = "deleteUpiId")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) = service.delete(currentUser.getCurrentUserId(), id)
}
