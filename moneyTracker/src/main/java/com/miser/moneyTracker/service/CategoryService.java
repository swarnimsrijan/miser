package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.CategoryResponse;
import com.miser.moneyTracker.dto.response.SubCategoryResponse;

import java.util.List;

/** The fixed category tree transactions are filed under. */
public interface CategoryService {

    List<CategoryResponse> getAll();

    List<SubCategoryResponse> getSubCategories(Long categoryId);
}
