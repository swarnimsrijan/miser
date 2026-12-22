package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.CategoryResponse;
import com.miser.moneyTracker.dto.response.SubCategoryResponse;
import com.miser.moneyTracker.mapper.CategoryMapper;
import com.miser.moneyTracker.repository.CategoryRepository;
import com.miser.moneyTracker.repository.SubCategoryRepository;
import com.miser.moneyTracker.service.CategoryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implements {@link CategoryService}. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(categoryMapper::toResponse).toList();
    }

    @Override
    public List<SubCategoryResponse> getSubCategories(Long categoryId) {
        return subCategoryRepository.findByCategoryId(categoryId).stream().map(categoryMapper::toResponse).toList();
    }
}
