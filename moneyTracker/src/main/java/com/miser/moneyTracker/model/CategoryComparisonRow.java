package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;

/** Debit spend of one category and sub-category in the current and the previous span. */
@Builder
public record CategoryComparisonRow(
        Long categoryId,
        String category,
        Long subCategoryId,
        String subCategory,
        BigDecimal now,
        BigDecimal before) {
}
