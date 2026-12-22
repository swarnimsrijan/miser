package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.ComparePeriod;

import lombok.Builder;

import java.util.List;

/**
 * This week, month or year so far against the same stretch of the one before:
 * on the 21st, the 1st&ndash;21st against last month's 1st&ndash;21st, so a period that has
 * only just begun isn't made to look thrifty. A period that has ended compares
 * against the whole of the previous one.
 */
@Builder
public record PeriodComparisonResponse(
        ComparePeriod period,
        PeriodTotals current,
        PeriodTotals previous,
        Change spentChange,
        Change incomeChange,
        /** Every category spent on in either span, the biggest current spend first. */
        List<CategoryComparison> categories,
        /** The last {@code HISTORY} whole periods before this one, then this one so far. */
        List<PeriodPoint> history) {
}
