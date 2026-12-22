package com.miser.moneyTracker.model;

import lombok.Builder;

import java.util.List;

/** One-step-ahead errors of a model over the last few months of history. */
@Builder
public record BacktestScore(
        double mae,
        /** Mean absolute percentage error over months with spend; null if every actual was 0. */
        Double mape,
        int origins,
        List<Double> absErrors) {
}
