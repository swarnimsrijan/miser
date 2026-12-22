package com.miser.moneyTracker.storage;

/**
 * Where uploaded statement files live (strategy: local disk or S3, wrapped by
 * {@link EncryptingStatementStorage}). Keys are opaque to callers.
 */
public interface StatementStorage {

    /** Qualifier for the underlying (plaintext) storage the encryption layer wraps. */
    String RAW_STORAGE = "rawStatementStorage";

    /** @return storage key to persist on the statement row */
    String store(long userId, String filename, byte[] content, String contentType);

    byte[] load(String key);

    void delete(String key);
}
