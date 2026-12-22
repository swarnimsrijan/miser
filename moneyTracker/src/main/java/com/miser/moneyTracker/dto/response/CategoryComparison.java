package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record CategoryComparison(
        Long categoryId,
        String category,
        BigDecimal current,
        BigDecimal previous,
        Change change,
        List<SubCategoryComparison> subCategories) {
}
