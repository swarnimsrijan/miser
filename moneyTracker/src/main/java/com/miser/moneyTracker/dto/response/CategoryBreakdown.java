package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record CategoryBreakdown(
        Long categoryId,
        String category,
        BigDecimal spent,
        long transactionCount,
        List<SubCategorySpend> subCategories) {
}
