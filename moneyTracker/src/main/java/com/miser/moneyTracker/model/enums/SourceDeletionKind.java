package com.miser.moneyTracker.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** A deletable source of transactions: its table, the transactions' column for it, and the 404 message. */
@Getter
@RequiredArgsConstructor
public enum SourceDeletionKind {
    ACCOUNT("accounts", "account_id", "Account not found"),
    CARD("credit_cards", "credit_card_id", "Card not found");

    private final String table;
    private final String column;
    private final String notFound;
}
