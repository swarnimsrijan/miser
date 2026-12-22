package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Spend in one whole period, oldest first, for a small trend chart. */
@Builder
public record PeriodPoint(
        LocalDate from,
        LocalDate to,
        BigDecimal spent) {
}
