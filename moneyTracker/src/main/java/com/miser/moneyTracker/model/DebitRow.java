package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One debit (transfers excluded), the input of recurring-payment detection. */
@Builder
public record DebitRow(LocalDate date, BigDecimal amount, String description, String merchant, String category) {
}
