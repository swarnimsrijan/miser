package com.miser.moneyTracker.model;

import com.miser.moneyTracker.model.entity.Category;
import com.miser.moneyTracker.model.entity.Merchant;
import com.miser.moneyTracker.model.entity.SubCategory;

public record CategorizationResult(Merchant merchant, Category category, SubCategory subCategory) {
}
