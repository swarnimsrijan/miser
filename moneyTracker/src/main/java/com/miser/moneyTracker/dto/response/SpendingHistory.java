package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.time.YearMonth;
import java.util.List;

/**
 * Model-ready view of a user's history: the window it covers and whether the
 * last month is still in progress (forecasters and suggestion rules must not
 * treat a half month as a low-spend month).
 */
@Builder
public record SpendingHistory(
        YearMonth from,
        YearMonth to,
        /** True when {@code to} is the current calendar month (partial data). */
        boolean lastMonthPartial,
        MonthlySeries income,
        MonthlySeries expense,
        List<MonthlySeries> categories) {

    /** Complete months only, for training and backtesting. */
    public int completeMonths() {
        return income.months().size() - (lastMonthPartial ? 1 : 0);
    }
}
