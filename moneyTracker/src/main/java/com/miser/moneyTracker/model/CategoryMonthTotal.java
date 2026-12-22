package com.miser.moneyTracker.model;

import lombok.Builder;

import java.time.YearMonth;

/** Debits and credits of one category in one month (transfers excluded), in rupees. */
@Builder
public record CategoryMonthTotal(YearMonth month, Long categoryId, String category, double debit, double credit) {
}
