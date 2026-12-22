package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/** Baseline monthly averages computed from recent history. */
@Builder
public record Baseline(
        List<YearMonth> months,
        BigDecimal avgIncome,
        BigDecimal avgExpense,
        List<CategorySpend> categories) {

    public BigDecimal avgSavings() {
        return avgIncome.subtract(avgExpense);
    }
}
