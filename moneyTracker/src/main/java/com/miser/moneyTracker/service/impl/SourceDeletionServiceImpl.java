package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.response.SourceUsage;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.model.enums.SourceDeletionKind;
import com.miser.moneyTracker.repository.SourceDeletionRepository;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.SourceDeletionService;
import com.miser.moneyTracker.storage.StatementStorage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class SourceDeletionServiceImpl implements SourceDeletionService {

    private final SourceDeletionRepository repository;
    private final StatementStorage storage;
    private final TransactionTemplate tx;
    private final CurrentUserService currentUser;

    @Override
    public SourceUsage usage(SourceDeletionKind kind, long id) {
        long userId = currentUser.getCurrentUserId();
        requireOwned(userId, kind, id);
        return SourceUsage.builder()
                .statements(repository.countStatements(userId, kind, id))
                .transactions(repository.countTransactions(userId, kind, id))
                .upiIds(repository.countUpiIds(userId, kind, id))
                .build();
    }

    @Audited("source.delete")
    @Override
    public void delete(SourceDeletionKind kind, long id) {
        long userId = currentUser.getCurrentUserId();
        List<String> keys = tx.execute(status -> {
            requireOwned(userId, kind, id);
            List<String> fileKeys = repository.findStatementFileKeys(userId, kind, id);
            repository.deleteWithContents(userId, kind, id);
            return fileKeys;
        });
        List<String> files = keys == null ? List.of() : keys.stream().filter(Objects::nonNull).toList();

        int failed = 0;
        for (String key : files) {
            try {
                storage.delete(key);
            } catch (Throwable e) {
                failed++;
            }
        }
        if (failed > 0) log.warn("{} {} deleted; {} statement file(s) could not be removed", kind, id, failed);
    }

    private void requireOwned(long userId, SourceDeletionKind kind, long id) {
        if (!repository.isOwned(userId, kind, id)) throw new ResourceNotFoundException(kind.getNotFound());
    }
}
