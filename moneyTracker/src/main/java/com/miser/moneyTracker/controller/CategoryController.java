package com.miser.moneyTracker.controller;

import com.miser.moneyTracker.dto.response.CategoryResponse;
import com.miser.moneyTracker.dto.response.SubCategoryResponse;
import com.miser.moneyTracker.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(operationId = "getAll_3")
    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAll();
    }

    @GetMapping("/{id}/subcategories")
    public List<SubCategoryResponse> getSubCategories(@PathVariable Long id) {
        return categoryService.getSubCategories(id);
    }
}
