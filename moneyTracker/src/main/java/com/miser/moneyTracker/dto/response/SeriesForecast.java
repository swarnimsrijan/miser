package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record SeriesForecast(
        String key,
        String label,
        Long categoryId,
        /** moving_average, seasonal_naive, holt_winters, fallback_average (too little history) or no_data. */
        String model,
        /** Complete months the model was trained on. */
        int historyMonths,
        /** Null for fallback_average and no_data. */
        ForecastAccuracy accuracy,
        List<ForecastPoint> points) {
}
