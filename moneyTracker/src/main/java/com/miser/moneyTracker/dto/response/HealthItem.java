package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

/** Spending in one sub-category (or a category without one) in the current and previous span. */
@Builder
public record HealthItem(
        Long categoryId,
        String category,
        Long subCategoryId,
        String subCategory,
        BigDecimal spent,
        BigDecimal previous,
        long transactionCount) {
}
