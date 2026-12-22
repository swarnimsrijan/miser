package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.YearMonth;

@Builder
public record ForecastPoint(
        YearMonth month,
        BigDecimal amount,
        /** 80% range, from the chosen model's backtest errors. */
        BigDecimal low,
        BigDecimal high) {
}
