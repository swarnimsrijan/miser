package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Builder
public record WhatIfResponse(
        /** Months of history the averages are based on. */
        List<YearMonth> basedOn,
        Scenario baseline,
        Scenario scenario,
        BigDecimal monthlySavingsDelta,
        List<CategoryLine> categories,
        List<GoalEta> goals) {
}
