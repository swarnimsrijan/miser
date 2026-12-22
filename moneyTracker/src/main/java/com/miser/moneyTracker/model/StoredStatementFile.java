package com.miser.moneyTracker.model;

/** A statement row's id and the storage key of its original uploaded file. */
public record StoredStatementFile(long statementId, String storageKey) {
}
