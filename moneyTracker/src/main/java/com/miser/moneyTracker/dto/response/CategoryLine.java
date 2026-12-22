package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CategoryLine(Long categoryId, String category, BigDecimal baselineMonthly, BigDecimal scenarioMonthly) {
}
