package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.YearMonth;

@Builder
public record ProjectedMonth(
        YearMonth month,
        BigDecimal income,
        BigDecimal expense,
        BigDecimal savings,
        BigDecimal cumulativeSavings) {
}
