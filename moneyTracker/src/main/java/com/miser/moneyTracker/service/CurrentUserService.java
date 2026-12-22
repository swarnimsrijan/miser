package com.miser.moneyTracker.service;

import com.miser.moneyTracker.model.entity.User;

/**
 * The local user for the Keycloak access token on the current request (the
 * JWT {@code sub}). The only place the current user comes from.
 */
public interface CurrentUserService {

    long getCurrentUserId();

    /** The current user, creating the user row on first sign-in. */
    User getCurrentUser();
}
