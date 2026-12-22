package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.GoalRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Savings goals and their contributions. Lookups and changes are scoped by the owner's user id. */
public interface GoalRepository {

    /** The user's goals, by priority then creation. */
    List<GoalRow> findAllByUserId(long userId);

    /** Id of the new goal. */
    long insert(long userId, String name, BigDecimal targetAmount, BigDecimal savedAmount, LocalDate targetDate,
                int priority);

    void update(long id, long userId, String name, BigDecimal targetAmount, LocalDate targetDate, int priority,
                String status);

    void insertContribution(long goalId, BigDecimal amount, String note);

    /** Callers check ownership first (the goal comes from {@link #findAllByUserId}). */
    void updateSaved(long id, BigDecimal savedAmount, String status);

    /** Number of rows deleted (0 when the goal isn't the user's). */
    int deleteByIdAndUserId(long id, long userId);
}
