package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

/**
 * UPI spend from one account or card, with the UPI IDs linked to it. Statements
 * don't say which of several UPI IDs on one account was used, so they share it.
 */
@Builder
public record UpiSourceSpend(
        String sourceKey,
        String sourceName,
        BigDecimal spent,
        long transactionCount,
        List<UpiHandle> upiIds) {
}
