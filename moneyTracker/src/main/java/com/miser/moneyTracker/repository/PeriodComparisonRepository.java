package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.dto.response.PeriodTotals;
import com.miser.moneyTracker.model.BucketSpend;
import com.miser.moneyTracker.model.BucketSpendIncome;
import com.miser.moneyTracker.model.CategoryComparisonRow;

import java.time.LocalDate;
import java.util.List;

/**
 * Spend and income of one user over spans of days, transfers between own
 * accounts left out. {@code unit} is a Postgres {@code date_trunc} unit
 * ("day", "week", "month", "year") chosen by the service, never user input.
 */
public interface PeriodComparisonRepository {

    PeriodTotals totals(long userId, LocalDate from, LocalDate to);

    /** Debit spend per category and sub-category in the current and the previous span. */
    List<CategoryComparisonRow> categoryComparison(long userId, LocalDate currentFrom, LocalDate currentTo,
                                                   LocalDate previousFrom, LocalDate previousTo);

    /** Spend and income per {@code unit} step that has any. */
    List<BucketSpendIncome> spendAndIncomeBy(String unit, long userId, LocalDate from, LocalDate to);

    /** Debit spend per {@code unit} step that has any. */
    List<BucketSpend> spendBy(String unit, long userId, LocalDate from, LocalDate to);
}
