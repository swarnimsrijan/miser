package com.miser.moneyTracker.exception;

/** An encrypted statement file is corrupt, was tampered with, or names a key that isn't configured. */
public class StatementEncryptionException extends RuntimeException {

    public StatementEncryptionException(String message) {
        super(message);
    }

    public StatementEncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
