package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.model.entity.User;
import com.miser.moneyTracker.repository.UserRepository;
import com.miser.moneyTracker.service.CurrentUserService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Objects;

/**
 * Resolves the local user for the Keycloak access token on the current
 * request, creating the user row on first sign-in. Provisioning runs in its
 * own write transaction so it also works when called from read-only services.
 */
@Service
public class CurrentUserServiceImpl implements CurrentUserService {

    private final UserRepository userRepository;
    private final TransactionTemplate provisioning;

    public CurrentUserServiceImpl(UserRepository userRepository, PlatformTransactionManager transactionManager) {
        this.userRepository = userRepository;
        this.provisioning = new TransactionTemplate(transactionManager);
        this.provisioning.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    @Override
    public User getCurrentUser() {
        Jwt jwt = currentJwt();
        return userRepository.findByExternalId(jwt.getSubject()).orElseGet(() -> provisionOnce(jwt));
    }

    /**
     * A new user's first screen sends several requests at once, and each finds no
     * row and tries to create it. One insert wins; the others hit the unique
     * constraint and read back the row the winner committed.
     */
    private User provisionOnce(Jwt jwt) {
        try {
            return provision(jwt);
        } catch (DataIntegrityViolationException e) {
            return userRepository.findByExternalId(jwt.getSubject()).orElseThrow(() -> e);
        }
    }

    private static Jwt currentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken auth)) {
            throw new AccessDeniedException("Not authenticated");
        }
        // A missing subject must never reach findByExternalId: Spring Data turns a
        // null argument into "IS NULL" and would match legacy users without an identity.
        String subject = auth.getToken().getSubject();
        if (subject == null || subject.isBlank()) throw new AccessDeniedException("Token has no subject");
        return auth.getToken();
    }

    private User provision(Jwt jwt) {
        return Objects.requireNonNull(provisioning.execute(status -> {
            User provisioned = userRepository.findByExternalId(jwt.getSubject()).orElse(null);
            if (provisioned != null) return provisioned;

            String email = jwt.getClaimAsString("email");
            if (email == null) throw new AccessDeniedException("Identity token has no email claim");
            User existing = userRepository.findByEmail(email).orElse(null);
            if (existing != null) {
                // Link a pre-existing local account only when the IdP vouches for the email.
                if (existing.getExternalId() != null || !Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))) {
                    throw new AccessDeniedException("Email is already linked to another sign-in");
                }
                existing.setExternalId(jwt.getSubject());
                return userRepository.save(existing);
            }
            String name = jwt.getClaimAsString("name");
            if (name == null) name = jwt.getClaimAsString("preferred_username");
            if (name == null) name = email;
            return userRepository.save(User.builder()
                    .externalId(jwt.getSubject())
                    .email(email)
                    .name(name)
                    .build());
        }));
    }
}
