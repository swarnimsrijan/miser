package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record SourceMonthSpend(
        String key,
        BigDecimal spent) {
}
