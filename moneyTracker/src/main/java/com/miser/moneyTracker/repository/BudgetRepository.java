package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.dto.response.BudgetResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Monthly category caps. Every query is scoped by the owner's user id. */
public interface BudgetRepository {

    /** The user's budgets, by category name. */
    List<BudgetResponse> findAllByUserId(long userId);

    Optional<String> findCategoryName(long categoryId);

    /** Creates or replaces the user's cap for a category. */
    void upsert(long userId, long categoryId, BigDecimal monthlyLimit, int alertThresholdPercent);

    /** Number of rows deleted (0 when the user has no budget for the category). */
    int deleteByUserIdAndCategoryId(long userId, long categoryId);
}
