package com.miser.moneyTracker.client;

/** Operations on the user's identity in the identity provider (Keycloak). */
public interface IdentityProviderAdmin {

    /** True when credentials for the admin API are configured. */
    boolean getEnabled();

    /** Deletes the identity with this OIDC subject. Already-deleted identities count as success. */
    void deleteIdentity(String subject);
}
