package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.SpendingForecast;

import java.time.LocalDate;

/**
 * Forecasts income, total spending and each category for the next months.
 * Every series gets the model that did best in its own backtest; see
 * Architecture/predictions-and-suggestions.md.
 */
public interface SpendingForecastService {

    /** Two full seasons for Holt-Winters plus room for a backtest. */
    int TRAINING_MONTHS = 36;

    /** The current user's forecast for the next {@code horizon} months (1–12), as of today. */
    SpendingForecast forecast(int horizon);

    SpendingForecast forecast(long userId, int horizon, LocalDate today);
}
