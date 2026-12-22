package com.miser.moneyTracker.mapper;

import com.miser.moneyTracker.dto.response.CategoryResponse;
import com.miser.moneyTracker.dto.response.SubCategoryResponse;
import com.miser.moneyTracker.model.entity.Category;
import com.miser.moneyTracker.model.entity.SubCategory;

import org.springframework.stereotype.Component;

/** Maps categories and sub-categories onto their API responses. */
@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder().id(category.getId()).name(category.getName()).build();
    }

    public SubCategoryResponse toResponse(SubCategory subCategory) {
        return SubCategoryResponse.builder().id(subCategory.getId()).name(subCategory.getName()).build();
    }
}
