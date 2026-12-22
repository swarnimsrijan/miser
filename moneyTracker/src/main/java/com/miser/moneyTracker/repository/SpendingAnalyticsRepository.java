package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.CategorySpend;
import com.miser.moneyTracker.model.DebitRow;
import com.miser.moneyTracker.model.MonthFlow;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Read-side aggregates over one user's transactions. Transfers between own
 * accounts are always excluded; category spend is net of refunds in the same category.
 */
public interface SpendingAnalyticsRepository {

    /** Date of the user's most recent transaction. */
    Optional<LocalDate> findLatestTransactionDate(long userId);

    /** Income and spending per month with any transactions in [from, to], oldest first. */
    List<MonthFlow> findMonthlyFlows(long userId, LocalDate from, LocalDate to);

    /** Net spend per category (debits minus same-category refunds) in [from, to], largest first. */
    List<CategorySpend> findCategorySpend(long userId, LocalDate from, LocalDate to);

    /** Debits in [from, to], oldest first, amounts rounded to paise. */
    List<DebitRow> findDebits(long userId, LocalDate from, LocalDate to);
}
