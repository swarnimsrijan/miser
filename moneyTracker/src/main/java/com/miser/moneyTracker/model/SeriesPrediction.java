package com.miser.moneyTracker.model;

import lombok.Builder;

import java.util.List;

@Builder
public record SeriesPrediction(
        String model,
        List<Double> values,
        List<Double> low,
        List<Double> high,
        /** Backtest of the chosen model; null for the fallback. */
        BacktestScore score,
        List<ModelRun> runs) {
}
