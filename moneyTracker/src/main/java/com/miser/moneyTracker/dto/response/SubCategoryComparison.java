package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record SubCategoryComparison(
        Long subCategoryId,
        String subCategory,
        BigDecimal current,
        BigDecimal previous,
        Change change) {
}
