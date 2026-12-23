package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.client.IdentityProviderAdmin;
import com.miser.moneyTracker.exception.IdentityProviderException;
import com.miser.moneyTracker.metrics.MiserMetrics;
import com.miser.moneyTracker.repository.UserDataRepository;
import com.miser.moneyTracker.service.AccountDeletionService;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.storage.StatementStorage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * Local data goes first in one transaction. If the identity provider step
 * fails afterwards, the user can sign in again (an empty account is
 * provisioned) and retry, so nothing is left half-deleted.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountDeletionServiceImpl implements AccountDeletionService {

    private final UserDataRepository userDataRepository;
    private final StatementStorage storage;
    private final IdentityProviderAdmin identityProvider;
    private final CurrentUserService currentUser;
    private final TransactionTemplate transactions;
    private final MiserMetrics metrics;

    @Audited("user.delete")
    @Override
    public void deleteCurrentAccount() {
        if (!identityProvider.getEnabled()) {
            metrics.accountDeleted("not_configured");
            throw new IdentityProviderException("Account deletion is not configured on this server");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String subject = authentication instanceof JwtAuthenticationToken jwt ? jwt.getToken().getSubject() : null;
        if (subject == null) throw new AccessDeniedException("Not authenticated");
        long userId = currentUser.getCurrentUserId();

        List<String> files = transactions.execute(status -> {
            List<String> keys = userDataRepository.findStatementFileKeys(userId);
            userDataRepository.deleteAllUserData(userId);
            return keys;
        });

        int failedFiles = 0;
        for (String key : files != null ? files : List.<String>of()) {
            if (key == null) continue;
            try {
                storage.delete(key);
            } catch (RuntimeException e) {
                failedFiles++;
            }
        }
        if (failedFiles > 0) log.warn("Account {} deleted; {} statement file(s) could not be removed", userId, failedFiles);

        try {
            identityProvider.deleteIdentity(subject);
        } catch (IdentityProviderException e) {
            metrics.accountDeleted("identity_failed");
            throw e;
        }
        metrics.accountDeleted("deleted");
        log.info("Account {} deleted", userId);
    }
}
