package com.miser.moneyTracker.model;

import lombok.Builder;

/** A transaction's description and the normalized name of its merchant, if any. */
@Builder
public record TransactionPayee(
        String description,
        String merchantName) {
}
