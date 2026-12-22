package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record MethodSpend(
        String method,
        BigDecimal spent,
        long transactionCount) {
}
