package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record Scenario(
        BigDecimal monthlyIncome,
        BigDecimal monthlyExpense,
        BigDecimal monthlySavings,
        BigDecimal totalSavings,
        List<ProjectedMonth> months) {
}
