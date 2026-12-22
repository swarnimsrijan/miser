package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Spend from one account or card in one month. */
@Builder
public record MonthSourceCell(
        YearMonth month,
        String key,
        BigDecimal spent) {
}
