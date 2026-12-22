package com.miser.moneyTracker.model;

import com.miser.moneyTracker.model.entity.Category;
import com.miser.moneyTracker.model.entity.SubCategory;

import lombok.Builder;

/** What a payee rule assigns to an imported transaction. */
@Builder
public record PayeeOverride(
        Category category,
        SubCategory subCategory,
        String brand) {
}
