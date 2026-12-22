package com.miser.moneyTracker.model;

import lombok.Builder;

/** What happened to one candidate model on one series (for metrics). */
@Builder
public record ModelRun(String model, boolean ok, BacktestScore score, Throwable error) {
}
