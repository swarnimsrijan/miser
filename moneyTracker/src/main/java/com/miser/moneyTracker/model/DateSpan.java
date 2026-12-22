package com.miser.moneyTracker.model;

import lombok.Builder;

import java.time.LocalDate;

/** An inclusive span of days. */
@Builder
public record DateSpan(
        LocalDate start,
        LocalDate endInclusive) {
}
