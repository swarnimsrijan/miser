package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Spend and income in the timeline step that starts on {@code start}. */
@Builder
public record BucketSpendIncome(
        LocalDate start,
        BigDecimal spent,
        BigDecimal income) {
}
