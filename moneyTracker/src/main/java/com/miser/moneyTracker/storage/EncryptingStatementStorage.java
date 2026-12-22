package com.miser.moneyTracker.storage;

import com.miser.moneyTracker.exception.StatementEncryptionException;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypts statement files before they reach disk / S3 with AES-256-GCM
 * (decorator around the raw {@link StatementStorage}).
 *
 * <p>Format: "MSE1" | keyIdLength (1 byte) | keyId | 12-byte IV | ciphertext+tag.
 * The key id lets keys rotate: new files use the active key, old files are
 * read with whichever key they name. The owning user id is bound as
 * associated data, so a file can't be moved under another user's storage path.
 * Files written before encryption existed (no magic header) are returned
 * unchanged, so turning this on needs no migration.
 *
 * <p>Keys: STATEMENT_ENCRYPTION_KEYS="k1:&lt;base64 32 bytes&gt;,k2:&lt;...&gt;",
 * STATEMENT_ENCRYPTION_ACTIVE_KEY="k2". Without keys, files are stored
 * in plaintext and a warning is logged (development only).
 */
@Slf4j
@Component
@Primary
public class EncryptingStatementStorage implements StatementStorage {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final byte[] MAGIC = "MSE1".getBytes(StandardCharsets.US_ASCII);
    private static final Pattern KEY_ID = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    private final StatementStorage delegate;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, SecretKeySpec> keyring;
    private final String active;

    public EncryptingStatementStorage(
            @Qualifier(RAW_STORAGE) StatementStorage delegate,
            @Value("${app.storage.encryption.keys:}") String keys,
            @Value("${app.storage.encryption.active-key:}") String activeKey) {
        this.delegate = delegate;
        this.keyring = parseKeys(keys);
        if (keyring.isEmpty()) {
            this.active = null;
        } else if (activeKey.isBlank() && keyring.size() == 1) {
            this.active = keyring.keySet().iterator().next();
        } else if (keyring.containsKey(activeKey)) {
            this.active = activeKey;
        } else {
            throw new IllegalStateException("app.storage.encryption.active-key must name one of the configured keys");
        }
        if (active == null) log.warn("Statement encryption is OFF: set STATEMENT_ENCRYPTION_KEYS (required in production)");
    }

    public boolean getEncryptionEnabled() {
        return active != null;
    }

    @Override
    public String store(long userId, String filename, byte[] content, String contentType) {
        if (active == null) return delegate.store(userId, filename, content, contentType);
        // The storage key is created by the delegate, so the user id (its first segment) is bound instead.
        return delegate.store(userId, filename, encrypt(active, content, aad(userId)), "application/octet-stream");
    }

    @Override
    public byte[] load(String key) {
        byte[] stored = delegate.load(key);
        if (!isEncrypted(stored)) return stored;
        return decrypt(stored, aad(userIdOf(key)));
    }

    @Override
    public void delete(String key) {
        delegate.delete(key);
    }

    // JCA exceptions propagate unchanged (not wrapped).
    @SneakyThrows
    byte[] encrypt(String keyId, byte[] plaintext, byte[] aad) {
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, keyring.get(keyId), new GCMParameterSpec(TAG_BITS, iv));
        cipher.updateAAD(aad);
        byte[] ciphertext = cipher.doFinal(plaintext);
        byte[] id = keyId.getBytes(StandardCharsets.US_ASCII);
        return ByteBuffer.allocate(MAGIC.length + 1 + id.length + IV_BYTES + ciphertext.length)
                .put(MAGIC).put((byte) id.length).put(id).put(iv).put(ciphertext).array();
    }

    @SneakyThrows
    byte[] decrypt(byte[] stored, byte[] aad) {
        ByteBuffer buffer = ByteBuffer.wrap(stored, MAGIC.length, stored.length - MAGIC.length);
        int idLength = buffer.get() & 0xFF;
        if (idLength == 0 || buffer.remaining() < idLength + IV_BYTES + TAG_BITS / 8) {
            throw new StatementEncryptionException("Corrupt encrypted statement");
        }
        byte[] idBytes = new byte[idLength];
        buffer.get(idBytes);
        String keyId = new String(idBytes, StandardCharsets.US_ASCII);
        SecretKeySpec key = keyring.get(keyId);
        if (key == null) throw new StatementEncryptionException("Missing encryption key '" + keyId + "'");
        byte[] iv = new byte[IV_BYTES];
        buffer.get(iv);
        byte[] ciphertext = new byte[buffer.remaining()];
        buffer.get(ciphertext);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        cipher.updateAAD(aad);
        try {
            return cipher.doFinal(ciphertext);
        } catch (AEADBadTagException e) {
            throw new StatementEncryptionException("Encrypted statement failed integrity check", e);
        }
    }

    static boolean isEncrypted(byte[] bytes) {
        if (bytes.length <= MAGIC.length) return false;
        for (int i = 0; i < MAGIC.length; i++) {
            if (bytes[i] != MAGIC[i]) return false;
        }
        return true;
    }

    private static byte[] aad(long userId) {
        return ("miser-statement:user:" + userId).getBytes(StandardCharsets.US_ASCII);
    }

    /** Storage keys are "&lt;userId&gt;/&lt;uuid&gt;-&lt;name&gt;". */
    private static long userIdOf(String key) {
        int slash = key.indexOf('/');
        String first = slash >= 0 ? key.substring(0, slash) : key;
        try {
            return Long.parseLong(first);
        } catch (NumberFormatException e) {
            throw new StatementEncryptionException("Unexpected storage key");
        }
    }

    static Map<String, SecretKeySpec> parseKeys(String spec) {
        Map<String, SecretKeySpec> keys = new LinkedHashMap<>();
        for (String raw : spec.split(",")) {
            String entry = raw.trim();
            if (entry.isEmpty()) continue;
            String[] parts = entry.split(":", 2);
            if (parts.length != 2) throw new IllegalStateException("Encryption keys must look like id:base64");
            String id = parts[0];
            if (!KEY_ID.matcher(id).matches()) throw new IllegalArgumentException("Invalid encryption key id");
            byte[] bytes;
            try {
                bytes = Base64.getDecoder().decode(parts[1]);
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Encryption key '" + id + "' is not valid base64");
            }
            if (bytes.length != 32) {
                throw new IllegalStateException("Encryption key '" + id + "' must be 32 bytes (AES-256), got " + bytes.length);
            }
            keys.put(id, new SecretKeySpec(bytes, "AES"));
        }
        return Collections.unmodifiableMap(keys);
    }
}
