package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record BudgetResponse(
        long categoryId,
        String category,
        BigDecimal monthlyLimit,
        int alertThresholdPercent) {
}
