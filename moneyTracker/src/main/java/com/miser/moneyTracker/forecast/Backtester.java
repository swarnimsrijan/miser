package com.miser.moneyTracker.forecast;

import com.miser.moneyTracker.model.BacktestScore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Rolling-origin backtest: for each of the last {@code maxOrigins} months, train on
 * everything before it and forecast it. Needs at least {@link #MIN_ORIGINS} origins.
 */
public final class Backtester {

    public static final int MIN_ORIGINS = 3;

    private Backtester() {
    }

    public static BacktestScore score(Forecaster model, double[] y) {
        return score(model, y, 6);
    }

    public static BacktestScore score(Forecaster model, double[] y, int maxOrigins) {
        int first = Math.max(model.minHistory(), y.length - maxOrigins);
        if (y.length - first < MIN_ORIGINS) return null;
        List<Double> errors = new ArrayList<>();
        List<Double> pct = new ArrayList<>();
        for (int origin = first; origin < y.length; origin++) {
            double predicted = ForecastMath.atLeast(model.forecast(Arrays.copyOfRange(y, 0, origin), 1)[0], 0.0);
            double e = Math.abs(y[origin] - predicted);
            errors.add(e);
            if (y[origin] > 0) pct.add(e / y[origin] * 100);
        }
        return BacktestScore.builder()
                .mae(ForecastMath.average(errors))
                .mape(pct.isEmpty() ? null : ForecastMath.average(pct))
                .origins(errors.size())
                .absErrors(errors)
                .build();
    }
}
