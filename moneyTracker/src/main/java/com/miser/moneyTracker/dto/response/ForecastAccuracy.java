package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ForecastAccuracy(
        /** Mean absolute error of one-month-ahead forecasts in the backtest, in rupees. */
        BigDecimal mae,
        /** Same, as a percentage of actual spend; null if those months had no spend. */
        BigDecimal mapePercent,
        /** How many past months the model was tested on. */
        int backtestMonths) {
}
