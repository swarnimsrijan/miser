package com.miser.moneyTracker.model;

import com.miser.moneyTracker.model.enums.HealthLabel;
import lombok.Builder;

import java.math.BigDecimal;

/** Spending in one place a transaction can be filed, with its effective label, for two spans. */
@Builder
public record HealthSpendRow(
        Long categoryId,
        String category,
        Long subCategoryId,
        String subCategory,
        HealthLabel label,
        BigDecimal spent,
        BigDecimal previous,
        long transactionCount) {
}
