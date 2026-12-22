package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.TipSeverity;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record Tip(String type, TipSeverity severity, String title, String message, BigDecimal amount) {
}
