package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A span of days with what went out and came in (transfers between own accounts left out). */
@Builder
public record PeriodTotals(
        LocalDate from,
        LocalDate to,
        BigDecimal spent,
        BigDecimal income,
        long transactionCount) {
}
