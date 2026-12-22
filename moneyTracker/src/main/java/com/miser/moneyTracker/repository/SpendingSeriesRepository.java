package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.CategoryMonthTotal;

import java.time.LocalDate;
import java.util.List;

/** Monthly per-category totals of one user's transactions, the input of forecasting and suggestions. */
public interface SpendingSeriesRepository {

    /** Debits and credits per month and category in [from, to], transfers excluded. */
    List<CategoryMonthTotal> findCategoryMonthTotals(long userId, LocalDate from, LocalDate to);
}
