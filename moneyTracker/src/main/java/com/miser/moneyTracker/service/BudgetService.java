package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.BudgetRequest;
import com.miser.moneyTracker.dto.response.BudgetResponse;
import com.miser.moneyTracker.dto.response.BudgetStatus;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Monthly spending caps per category, and how this month is going against them. */
public interface BudgetService {

    /** The current user's budgets. */
    List<BudgetResponse> list();

    List<BudgetResponse> list(long userId);

    /** Create or replace the current user's monthly cap for a category. */
    BudgetResponse upsert(long categoryId, BudgetRequest request);

    void delete(long categoryId);

    /** Spend vs cap for a month (default: latest statement month) for the current user. */
    List<BudgetStatus> status(YearMonth month);

    List<BudgetStatus> status(long userId, YearMonth month, LocalDate today);
}
