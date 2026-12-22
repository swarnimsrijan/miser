package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.PeriodComparisonResponse;
import com.miser.moneyTracker.dto.response.Timeline;
import com.miser.moneyTracker.model.enums.ComparePeriod;

import java.time.LocalDate;

public interface PeriodComparisonService {

    /**
     * Week, month or year so far against the same stretch of the previous one,
     * overall and per category, for the current user. {@code date} defaults to today.
     */
    PeriodComparisonResponse compare(ComparePeriod period, LocalDate date);

    /** Spend and income between any two dates (at most ten years apart), in day, week or month steps. */
    Timeline timeline(LocalDate from, LocalDate to);
}
