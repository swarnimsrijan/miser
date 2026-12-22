package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Debit spend in the period that starts on {@code start}. */
@Builder
public record BucketSpend(
        LocalDate start,
        BigDecimal spent) {
}
