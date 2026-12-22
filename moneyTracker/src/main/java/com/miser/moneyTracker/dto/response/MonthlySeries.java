package com.miser.moneyTracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.time.YearMonth;
import java.util.List;

/**
 * One monthly time series, oldest month first, with every month present
 * (missing months are 0). Values are rupees as doubles: this is model input,
 * not money to display or store.
 */
@Builder
public record MonthlySeries(
        /** Stable key: "income", "expense", or "category:<id>" / "category:uncategorized". */
        String key,
        String label,
        Long categoryId,
        List<YearMonth> months,
        List<Double> values) {

    public MonthlySeries {
        if (months.size() != values.size()) throw new IllegalArgumentException("months and values must align");
    }

    @JsonProperty("total")
    public double total() {
        double sum = 0.0;
        for (double v : values) sum += v;
        return sum;
    }

    @JsonProperty("nonZeroMonths")
    public int nonZeroMonths() {
        int count = 0;
        for (double v : values) if (v != 0.0) count++;
        return count;
    }
}
