package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;

/** UPI spend from one account or card ({@code key} is "ACCOUNT-3" / "CARD-7"). */
@Builder
public record SourceSpend(
        String key,
        BigDecimal spent,
        long count) {
}
