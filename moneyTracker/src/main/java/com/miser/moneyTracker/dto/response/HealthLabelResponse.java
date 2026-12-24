package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.HealthLabel;
import lombok.Builder;

/** A sub-category's health label: the app's default and the one in effect for this user. */
@Builder
public record HealthLabelResponse(
        Long categoryId,
        String category,
        Long subCategoryId,
        String subCategory,
        HealthLabel defaultLabel,
        HealthLabel label,
        /** True when the user changed the default. */
        boolean custom) {
}
