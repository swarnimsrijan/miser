package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;

/** Net spend of one category over a period (not the dashboard's CategorySpend response). */
@Builder
public record CategorySpend(Long categoryId, String category, BigDecimal amount) {
}
