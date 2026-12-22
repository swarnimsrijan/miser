package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.time.YearMonth;
import java.util.List;

@Builder
public record SpendingForecast(
        /** First and last complete months used for training (null without data). */
        YearMonth trainedFrom,
        YearMonth trainedTo,
        int historyMonths,
        /** True when the latest month is still in progress; it's forecast, not trained on. */
        boolean lastMonthPartial,
        SeriesForecast income,
        SeriesForecast expense,
        List<SeriesForecast> categories) {
}
