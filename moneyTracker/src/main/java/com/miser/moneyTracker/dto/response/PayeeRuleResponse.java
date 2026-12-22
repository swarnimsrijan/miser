package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PayeeRuleResponse(
        long id,
        String pattern,
        long categoryId,
        String category,
        Long subCategoryId,
        String subCategory,
        String brand,
        LocalDateTime updatedAt) {
}
