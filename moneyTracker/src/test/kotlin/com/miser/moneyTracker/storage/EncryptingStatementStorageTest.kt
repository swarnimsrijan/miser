package com.miser.moneyTracker.storage

import com.miser.moneyTracker.exception.StatementEncryptionException
import com.miser.moneyTracker.storage.StorageKeys.storageKey
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Base64
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EncryptingStatementStorageTest {

    private class MemoryStorage : StatementStorage {
        val files = HashMap<String, ByteArray>()
        override fun store(userId: Long, filename: String?, content: ByteArray, contentType: String?) =
            storageKey(userId, filename).also { files[it] = content }
        override fun load(key: String) = files.getValue(key)
        override fun delete(key: String) { files.remove(key) }
    }

    private fun key() = Base64.getEncoder().encodeToString(Random.nextBytes(32))
    private val k1 = key()
    private val k2 = key()
    private val pdf = "%PDF-1.7 statement 01/04/2025 SWIGGY 450.00".toByteArray()

    @Test
    fun `round trips and never stores plaintext`() {
        val raw = MemoryStorage()
        val storage = EncryptingStatementStorage(raw, "k1:$k1", "")
        val id = storage.store(7, "s.pdf", pdf, "application/pdf")

        val onDisk = raw.files.getValue(id)
        assertTrue(EncryptingStatementStorage.isEncrypted(onDisk))
        assertFalse(String(onDisk, Charsets.ISO_8859_1).contains("SWIGGY"))
        assertContentEquals(pdf, storage.load(id))
        assertTrue(storage.encryptionEnabled)
    }

    @Test
    fun `same content encrypts differently each time`() {
        val raw = MemoryStorage()
        val storage = EncryptingStatementStorage(raw, "k1:$k1", "k1")
        val a = raw.files.getValue(storage.store(1, "a", pdf, null))
        val b = raw.files.getValue(storage.store(1, "a", pdf, null))
        assertFalse(a.contentEquals(b))
    }

    @Test
    fun `tampering is detected`() {
        val raw = MemoryStorage()
        val storage = EncryptingStatementStorage(raw, "k1:$k1", "")
        val id = storage.store(1, "s", pdf, null)
        raw.files.getValue(id).let { it[it.size - 1] = (it[it.size - 1].toInt() xor 1).toByte() }
        assertThrows<StatementEncryptionException> { storage.load(id) }
    }

    @Test
    fun `a file moved under another user's path does not decrypt`() {
        val raw = MemoryStorage()
        val storage = EncryptingStatementStorage(raw, "k1:$k1", "")
        val id = storage.store(1, "s", pdf, null)
        val moved = "2/" + id.substringAfter('/')
        raw.files[moved] = raw.files.getValue(id)
        assertThrows<StatementEncryptionException> { storage.load(moved) }
    }

    @Test
    fun `rotation reads old files with old key and writes with the active one`() {
        val raw = MemoryStorage()
        val old = EncryptingStatementStorage(raw, "k1:$k1", "k1").store(3, "old", pdf, null)
        val rotated = EncryptingStatementStorage(raw, "k1:$k1,k2:$k2", "k2")
        val new = rotated.store(3, "new", pdf, null)

        assertContentEquals(pdf, rotated.load(old))
        assertContentEquals(pdf, rotated.load(new))
        val withoutK1 = EncryptingStatementStorage(raw, "k2:$k2", "k2")
        assertThrows<StatementEncryptionException> { withoutK1.load(old) }
        assertContentEquals(pdf, withoutK1.load(new))
    }

    @Test
    fun `files stored before encryption are read unchanged`() {
        val raw = MemoryStorage()
        val legacy = raw.store(5, "legacy.csv", pdf, null)
        assertContentEquals(pdf, EncryptingStatementStorage(raw, "k1:$k1", "").load(legacy))
    }

    @Test
    fun `without keys it passes through and reports disabled`() {
        val raw = MemoryStorage()
        val storage = EncryptingStatementStorage(raw, "", "")
        val id = storage.store(1, "s", pdf, null)
        assertContentEquals(pdf, raw.files.getValue(id))
        assertFalse(storage.encryptionEnabled)
    }

    @Test
    fun `rejects bad key configuration`() {
        val raw = MemoryStorage()
        assertThrows<IllegalStateException> { EncryptingStatementStorage(raw, "k1:" + Base64.getEncoder().encodeToString(ByteArray(16)), "") }
        assertThrows<IllegalStateException> { EncryptingStatementStorage(raw, "k1:not-base64!!", "") }
        assertThrows<IllegalStateException> { EncryptingStatementStorage(raw, "k1:$k1,k2:$k2", "") }
        assertThrows<IllegalStateException> { EncryptingStatementStorage(raw, "k1:$k1", "k9") }
        assertEquals(true, EncryptingStatementStorage(raw, "k1:$k1,k2:$k2", "k2").encryptionEnabled)
    }
}
