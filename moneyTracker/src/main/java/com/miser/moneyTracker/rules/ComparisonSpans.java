package com.miser.moneyTracker.rules;

import com.miser.moneyTracker.model.DateSpan;
import com.miser.moneyTracker.model.PeriodSpans;
import com.miser.moneyTracker.model.enums.ComparePeriod;
import com.miser.moneyTracker.model.enums.Granularity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

/** The two spans to compare for a period as of a date. Pure, so it is easy to test. */
public final class ComparisonSpans {

    private ComparisonSpans() {
    }

    public static PeriodSpans of(ComparePeriod period, LocalDate date) {
        LocalDate start = startOf(period, date);
        LocalDate prevStart = minusOne(period, start);
        LocalDate prevEnd;
        if (date.equals(endOf(period, date))) {
            prevEnd = endOf(period, prevStart); // a finished period: compare whole with whole
        } else {
            // The same weekday, the same day of the month (clipped to a shorter month), the same date last year.
            prevEnd = switch (period) {
                case WEEK -> date.minusWeeks(1);
                case MONTH -> date.minusMonths(1);
                case YEAR -> date.minusYears(1);
            };
        }
        return new PeriodSpans(new DateSpan(start, date), new DateSpan(prevStart, prevEnd));
    }

    public static LocalDate startOf(ComparePeriod period, LocalDate date) {
        return switch (period) {
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.withDayOfMonth(1);
            case YEAR -> date.withDayOfYear(1);
        };
    }

    public static LocalDate endOf(ComparePeriod period, LocalDate date) {
        return switch (period) {
            case WEEK -> startOf(period, date).plusDays(6);
            case MONTH -> date.with(TemporalAdjusters.lastDayOfMonth());
            case YEAR -> date.with(TemporalAdjusters.lastDayOfYear());
        };
    }

    public static LocalDate minusOne(ComparePeriod period, LocalDate start) {
        return switch (period) {
            case WEEK -> start.minusWeeks(1);
            case MONTH -> start.minusMonths(1);
            case YEAR -> start.minusYears(1);
        };
    }

    /** Day steps up to two months, week steps up to a year, month steps beyond. */
    public static Granularity granularity(LocalDate from, LocalDate to) {
        long days = ChronoUnit.DAYS.between(from, to) + 1;
        if (days <= 62) return Granularity.DAY;
        if (days <= 366) return Granularity.WEEK;
        return Granularity.MONTH;
    }
}
