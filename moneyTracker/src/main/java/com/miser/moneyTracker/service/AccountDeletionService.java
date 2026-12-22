package com.miser.moneyTracker.service;

/**
 * Permanently deletes the signed-in user: all financial data, uploaded
 * statement files, the local user row, and finally the identity in Keycloak.
 */
public interface AccountDeletionService {

    /**
     * Deletes the current account. Throws {@link com.miser.moneyTracker.exception.IdentityProviderException}
     * when deletion isn't configured or the identity provider step fails.
     */
    void deleteCurrentAccount();
}
