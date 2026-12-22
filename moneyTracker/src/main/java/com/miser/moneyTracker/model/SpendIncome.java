package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;

/** What went out and came in during one step of a timeline. */
@Builder
public record SpendIncome(
        BigDecimal spent,
        BigDecimal income) {
}
