package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.BudgetState;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.YearMonth;

@Builder
public record BudgetStatus(
        long categoryId,
        String category,
        YearMonth month,
        BigDecimal monthlyLimit,
        BigDecimal spent,
        BigDecimal remaining,
        BigDecimal percentUsed,
        /** Month-end spend at the current pace (equals spent for past months). */
        BigDecimal projectedSpend,
        BudgetState status) {
}
