package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.entity.SubCategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {
    List<SubCategory> findByCategoryId(Long categoryId);
}
