package com.miser.moneyTracker.model;

import lombok.Builder;

/** One saved payee rule, as loaded for matching an import. */
@Builder
public record PayeeRuleEntry(
        String pattern,
        long categoryId,
        Long subCategoryId,
        String brand) {
}
