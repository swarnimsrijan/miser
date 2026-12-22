package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record SubCategorySpend(
        Long subCategoryId,
        String subCategory,
        BigDecimal spent,
        long transactionCount,
        List<BrandSpend> brands) {
}
