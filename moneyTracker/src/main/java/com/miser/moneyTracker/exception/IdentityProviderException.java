package com.miser.moneyTracker.exception;

/** The identity provider (Keycloak) admin API is not configured, unreachable, or refused the call. */
public class IdentityProviderException extends RuntimeException {

    public IdentityProviderException(String message) {
        super(message);
    }

    public IdentityProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
