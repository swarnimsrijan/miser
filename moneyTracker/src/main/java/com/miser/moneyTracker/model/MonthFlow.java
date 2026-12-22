package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Income and spending (transfers excluded) of one month. */
@Builder
public record MonthFlow(YearMonth month, BigDecimal income, BigDecimal expense) {

    public BigDecimal savings() {
        return income.subtract(expense);
    }
}
