package com.miser.moneyTracker.service;

import com.miser.moneyTracker.model.Baseline;
import com.miser.moneyTracker.model.CategorySpend;
import com.miser.moneyTracker.model.DebitRow;
import com.miser.moneyTracker.model.MonthFlow;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Read-side aggregates over transactions. Transfers between own accounts are
 * always excluded; category spend is net of refunds in the same category.
 */
public interface SpendingAnalyticsService {

    /** Month of the most recent transaction, or the current month if none. */
    YearMonth anchorMonth(long userId);

    List<MonthFlow> monthlyFlows(long userId, YearMonth from, YearMonth to);

    /** Net spend per category (debits minus same-category refunds) in [from, to]. */
    List<CategorySpend> categorySpend(long userId, LocalDate from, LocalDate to);

    /** {@link #baseline(long, int)} over the last 3 months. */
    Baseline baseline(long userId);

    /**
     * Averages over the last {@code months} months that have data, ending at the
     * most recent statement month.
     */
    Baseline baseline(long userId, int months);

    List<DebitRow> debits(long userId, LocalDate from, LocalDate to);
}
