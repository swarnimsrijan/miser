package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
