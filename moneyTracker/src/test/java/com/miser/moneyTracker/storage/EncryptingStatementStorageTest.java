package com.miser.moneyTracker.storage;

import com.miser.moneyTracker.exception.StatementEncryptionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import static com.miser.moneyTracker.storage.StorageKeys.storageKey;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EncryptingStatementStorageTest {

    private static final class MemoryStorage implements StatementStorage {
        final Map<String, byte[]> files = new HashMap<>();

        @Override
        public String store(long userId, String filename, byte[] content, String contentType) {
            String key = storageKey(userId, filename);
            files.put(key, content);
            return key;
        }

        @Override
        public byte[] load(String key) {
            return file(key);
        }

        @Override
        public void delete(String key) {
            files.remove(key);
        }

        byte[] file(String key) {
            byte[] content = files.get(key);
            if (content == null) throw new NoSuchElementException("Key " + key + " is missing in the map.");
            return content;
        }
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    private static String key() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private final String k1 = key();
    private final String k2 = key();
    private final byte[] pdf = "%PDF-1.7 statement 01/04/2025 SWIGGY 450.00".getBytes(StandardCharsets.UTF_8);

    @Test
    @DisplayName("round trips and never stores plaintext")
    void roundTripsAndNeverStoresPlaintext() {
        MemoryStorage raw = new MemoryStorage();
        EncryptingStatementStorage storage = new EncryptingStatementStorage(raw, "k1:" + k1, "");
        String id = storage.store(7, "s.pdf", pdf, "application/pdf");

        byte[] onDisk = raw.file(id);
        assertTrue(EncryptingStatementStorage.isEncrypted(onDisk));
        assertFalse(new String(onDisk, StandardCharsets.ISO_8859_1).contains("SWIGGY"));
        assertArrayEquals(pdf, storage.load(id));
        assertTrue(storage.getEncryptionEnabled());
    }

    @Test
    @DisplayName("same content encrypts differently each time")
    void sameContentEncryptsDifferentlyEachTime() {
        MemoryStorage raw = new MemoryStorage();
        EncryptingStatementStorage storage = new EncryptingStatementStorage(raw, "k1:" + k1, "k1");
        byte[] a = raw.file(storage.store(1, "a", pdf, null));
        byte[] b = raw.file(storage.store(1, "a", pdf, null));
        assertFalse(Arrays.equals(a, b));
    }

    @Test
    @DisplayName("tampering is detected")
    void tamperingIsDetected() {
        MemoryStorage raw = new MemoryStorage();
        EncryptingStatementStorage storage = new EncryptingStatementStorage(raw, "k1:" + k1, "");
        String id = storage.store(1, "s", pdf, null);
        byte[] stored = raw.file(id);
        stored[stored.length - 1] = (byte) (stored[stored.length - 1] ^ 1);
        assertThrows(StatementEncryptionException.class, () -> storage.load(id));
    }

    @Test
    @DisplayName("a file moved under another user's path does not decrypt")
    void aFileMovedUnderAnotherUsersPathDoesNotDecrypt() {
        MemoryStorage raw = new MemoryStorage();
        EncryptingStatementStorage storage = new EncryptingStatementStorage(raw, "k1:" + k1, "");
        String id = storage.store(1, "s", pdf, null);
        String moved = "2/" + id.substring(id.indexOf('/') + 1);
        raw.files.put(moved, raw.file(id));
        assertThrows(StatementEncryptionException.class, () -> storage.load(moved));
    }

    @Test
    @DisplayName("rotation reads old files with old key and writes with the active one")
    void rotationReadsOldFilesWithOldKeyAndWritesWithTheActiveOne() {
        MemoryStorage raw = new MemoryStorage();
        String old = new EncryptingStatementStorage(raw, "k1:" + k1, "k1").store(3, "old", pdf, null);
        EncryptingStatementStorage rotated = new EncryptingStatementStorage(raw, "k1:" + k1 + ",k2:" + k2, "k2");
        String fresh = rotated.store(3, "new", pdf, null);

        assertArrayEquals(pdf, rotated.load(old));
        assertArrayEquals(pdf, rotated.load(fresh));
        EncryptingStatementStorage withoutK1 = new EncryptingStatementStorage(raw, "k2:" + k2, "k2");
        assertThrows(StatementEncryptionException.class, () -> withoutK1.load(old));
        assertArrayEquals(pdf, withoutK1.load(fresh));
    }

    @Test
    @DisplayName("files stored before encryption are read unchanged")
    void filesStoredBeforeEncryptionAreReadUnchanged() {
        MemoryStorage raw = new MemoryStorage();
        String legacy = raw.store(5, "legacy.csv", pdf, null);
        assertArrayEquals(pdf, new EncryptingStatementStorage(raw, "k1:" + k1, "").load(legacy));
    }

    @Test
    @DisplayName("without keys it passes through and reports disabled")
    void withoutKeysItPassesThroughAndReportsDisabled() {
        MemoryStorage raw = new MemoryStorage();
        EncryptingStatementStorage storage = new EncryptingStatementStorage(raw, "", "");
        String id = storage.store(1, "s", pdf, null);
        assertArrayEquals(pdf, raw.file(id));
        assertFalse(storage.getEncryptionEnabled());
    }

    @Test
    @DisplayName("rejects bad key configuration")
    void rejectsBadKeyConfiguration() {
        MemoryStorage raw = new MemoryStorage();
        assertThrows(IllegalStateException.class,
                () -> new EncryptingStatementStorage(raw, "k1:" + Base64.getEncoder().encodeToString(new byte[16]), ""));
        assertThrows(IllegalStateException.class, () -> new EncryptingStatementStorage(raw, "k1:not-base64!!", ""));
        assertThrows(IllegalStateException.class, () -> new EncryptingStatementStorage(raw, "k1:" + k1 + ",k2:" + k2, ""));
        assertThrows(IllegalStateException.class, () -> new EncryptingStatementStorage(raw, "k1:" + k1, "k9"));
        assertEquals(true, new EncryptingStatementStorage(raw, "k1:" + k1 + ",k2:" + k2, "k2").getEncryptionEnabled());
    }
}
