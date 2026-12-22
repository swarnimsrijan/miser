package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record BrandSpend(
        String brand,
        BigDecimal spent,
        long transactionCount) {
}
