package com.miser.moneyTracker.forecast;

/**
 * A monthly forecasting model. Implementations are pure and stateless: they
 * get the training history (oldest first, complete months only) and return
 * point forecasts for the next {@code horizon} months.
 */
public interface Forecaster {

    /** Stable id, used in the API response and as a metric tag. */
    String name();

    /** Fewest training months the model needs to forecast at all. */
    int minHistory();

    double[] forecast(double[] history, int horizon);
}
