package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.enums.SourceDeletionKind;

import java.util.List;

/** Reads and deletes one of the user's accounts or cards with everything filed under it. */
public interface SourceDeletionRepository {

    boolean isOwned(long userId, SourceDeletionKind kind, long id);

    long countStatements(long userId, SourceDeletionKind kind, long id);

    long countTransactions(long userId, SourceDeletionKind kind, long id);

    long countUpiIds(long userId, SourceDeletionKind kind, long id);

    /** Storage keys of the source's statement files (entries may be null). */
    List<String> findStatementFileKeys(long userId, SourceDeletionKind kind, long id);

    /**
     * Unpairs transfers matched against the source's transactions, then deletes
     * its transactions, its statements and the source itself (its UPI IDs cascade).
     */
    void deleteWithContents(long userId, SourceDeletionKind kind, long id);
}
