package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.Granularity;

import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

/** Spend and income over any range, in day, week or month steps depending on its length. */
@Builder
public record Timeline(
        LocalDate from,
        LocalDate to,
        Granularity granularity,
        List<TimelineBucket> buckets) {
}
