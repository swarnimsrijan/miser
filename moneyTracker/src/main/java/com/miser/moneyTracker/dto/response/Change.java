package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

/** current &minus; previous, and that as a percent of previous (null when there was nothing before). */
@Builder
public record Change(
        BigDecimal amount,
        BigDecimal percent) {
}
