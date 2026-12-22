package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;

/** Spend of one category, sub-category and brand in a period. */
@Builder
public record CategorySpendRow(
        Long categoryId,
        String category,
        Long subCategoryId,
        String subCategory,
        String brand,
        BigDecimal spent,
        long count) {
}
