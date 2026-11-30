package com.miser.moneyTracker.storage

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import java.nio.ByteBuffer
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Qualifier for the underlying (plaintext) storage the encryption layer wraps. */
const val RAW_STORAGE = "rawStatementStorage"

class StatementEncryptionException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/**
 * Encrypts statement files before they reach disk / S3 with AES-256-GCM.
 *
 * Format: "MSE1" | keyIdLength (1 byte) | keyId | 12-byte IV | ciphertext+tag.
 * The key id lets keys rotate: new files use the active key, old files are
 * read with whichever key they name. The owning user id is bound as
 * associated data, so a file can't be moved under another user's storage path.
 * Files written before encryption existed (no magic header) are returned
 * unchanged, so turning this on needs no migration.
 *
 * Keys: STATEMENT_ENCRYPTION_KEYS="k1:<base64 32 bytes>,k2:<...>",
 *       STATEMENT_ENCRYPTION_ACTIVE_KEY="k2". Without keys, files are stored
 * in plaintext and a warning is logged (development only).
 */
@Component
@Primary
class EncryptingStatementStorage(
    @Qualifier(RAW_STORAGE) private val delegate: StatementStorage,
    @Value("\${app.storage.encryption.keys:}") keys: String,
    @Value("\${app.storage.encryption.active-key:}") activeKey: String,
) : StatementStorage {

    private val log = LoggerFactory.getLogger(javaClass)
    private val random = SecureRandom()
    private val keyring: Map<String, SecretKeySpec> = parseKeys(keys)
    private val active: String? = when {
        keyring.isEmpty() -> null
        activeKey.isBlank() && keyring.size == 1 -> keyring.keys.single()
        activeKey in keyring -> activeKey
        else -> throw IllegalStateException("app.storage.encryption.active-key must name one of the configured keys")
    }

    init {
        if (active == null) log.warn("Statement encryption is OFF: set STATEMENT_ENCRYPTION_KEYS (required in production)")
    }

    val encryptionEnabled: Boolean get() = active != null

    override fun store(userId: Long, filename: String?, content: ByteArray, contentType: String?): String {
        val keyId = active ?: return delegate.store(userId, filename, content, contentType)
        // The storage key is created by the delegate, so the user id (its first segment) is bound instead.
        return delegate.store(userId, filename, encrypt(keyId, content, aad(userId)), "application/octet-stream")
    }

    override fun load(key: String): ByteArray {
        val stored = delegate.load(key)
        if (!isEncrypted(stored)) return stored
        return decrypt(stored, aad(userIdOf(key)))
    }

    override fun delete(key: String) = delegate.delete(key)

    internal fun encrypt(keyId: String, plaintext: ByteArray, aad: ByteArray): ByteArray {
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keyring.getValue(keyId), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(aad)
        val ciphertext = cipher.doFinal(plaintext)
        val id = keyId.toByteArray(Charsets.US_ASCII)
        return ByteBuffer.allocate(MAGIC.size + 1 + id.size + IV_BYTES + ciphertext.size)
            .put(MAGIC).put(id.size.toByte()).put(id).put(iv).put(ciphertext).array()
    }

    internal fun decrypt(stored: ByteArray, aad: ByteArray): ByteArray {
        val buffer = ByteBuffer.wrap(stored, MAGIC.size, stored.size - MAGIC.size)
        val idLength = buffer.get().toInt() and 0xFF
        if (idLength == 0 || buffer.remaining() < idLength + IV_BYTES + TAG_BITS / 8) {
            throw StatementEncryptionException("Corrupt encrypted statement")
        }
        val keyId = ByteArray(idLength).also { buffer.get(it) }.toString(Charsets.US_ASCII)
        val key = keyring[keyId] ?: throw StatementEncryptionException("Missing encryption key '$keyId'")
        val iv = ByteArray(IV_BYTES).also { buffer.get(it) }
        val ciphertext = ByteArray(buffer.remaining()).also { buffer.get(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(aad)
        return try {
            cipher.doFinal(ciphertext)
        } catch (e: AEADBadTagException) {
            throw StatementEncryptionException("Encrypted statement failed integrity check", e)
        }
    }

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_BYTES = 12
        private const val TAG_BITS = 128
        private val MAGIC = "MSE1".toByteArray(Charsets.US_ASCII)

        internal fun isEncrypted(bytes: ByteArray) =
            bytes.size > MAGIC.size && MAGIC.indices.all { bytes[it] == MAGIC[it] }

        private fun aad(userId: Long) = "miser-statement:user:$userId".toByteArray(Charsets.US_ASCII)

        /** Storage keys are "<userId>/<uuid>-<name>". */
        private fun userIdOf(key: String): Long =
            key.substringBefore('/').toLongOrNull() ?: throw StatementEncryptionException("Unexpected storage key")

        internal fun parseKeys(spec: String): Map<String, SecretKeySpec> =
            spec.split(',').map(String::trim).filter(String::isNotEmpty).associate { entry ->
                val (id, b64) = entry.split(':', limit = 2).takeIf { it.size == 2 }
                    ?: throw IllegalStateException("Encryption keys must look like id:base64")
                require(id.matches(Regex("[A-Za-z0-9_-]{1,32}"))) { "Invalid encryption key id" }
                val bytes = try { Base64.getDecoder().decode(b64) } catch (e: IllegalArgumentException) {
                    throw IllegalStateException("Encryption key '$id' is not valid base64")
                }
                check(bytes.size == 32) { "Encryption key '$id' must be 32 bytes (AES-256), got ${bytes.size}" }
                id to SecretKeySpec(bytes, "AES")
            }
    }
}
