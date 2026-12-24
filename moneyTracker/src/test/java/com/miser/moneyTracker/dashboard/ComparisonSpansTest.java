package com.miser.moneyTracker.dashboard;

import com.miser.moneyTracker.model.PeriodSpans;
import com.miser.moneyTracker.model.enums.ComparePeriod;
import com.miser.moneyTracker.model.enums.Granularity;
import com.miser.moneyTracker.rules.ComparisonSpans;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComparisonSpansTest {

    private static LocalDate d(String s) {
        return LocalDate.parse(s);
    }

    private static List<String> spans(ComparePeriod p, String date) {
        PeriodSpans it = ComparisonSpans.of(p, d(date));
        return Stream.of(it.first().start(), it.first().endInclusive(), it.second().start(), it.second().endInclusive())
                .map(LocalDate::toString).toList();
    }

    @Test
    @DisplayName("a month so far is compared with the same days of the month before")
    void aMonthSoFarIsComparedWithTheSameDaysOfTheMonthBefore() {
        assertEquals(List.of("2026-12-01", "2026-12-21", "2026-11-01", "2026-11-21"), spans(ComparePeriod.MONTH, "2026-12-21"));
    }

    @Test
    @DisplayName("a longer month is clipped to the shorter one before it")
    void aLongerMonthIsClippedToTheShorterOneBeforeIt() {
        assertEquals(List.of("2026-03-01", "2026-03-30", "2026-02-01", "2026-02-28"), spans(ComparePeriod.MONTH, "2026-03-30"));
    }

    @Test
    @DisplayName("a finished month is compared with the whole month before")
    void aFinishedMonthIsComparedWithTheWholeMonthBefore() {
        assertEquals(List.of("2026-11-01", "2026-11-30", "2026-10-01", "2026-10-31"), spans(ComparePeriod.MONTH, "2026-11-30"));
    }

    @Test
    @DisplayName("weeks run Monday to the same weekday")
    void weeksRunMondayToTheSameWeekday() {
        // 2026-12-24 is a Thursday.
        assertEquals(List.of("2026-12-21", "2026-12-24", "2026-12-14", "2026-12-17"), spans(ComparePeriod.WEEK, "2026-12-24"));
    }

    @Test
    @DisplayName("a year so far against last year up to the same date, leap day included")
    void aYearSoFarAgainstLastYearUpToTheSameDateLeapDayIncluded() {
        assertEquals(List.of("2026-01-01", "2026-12-21", "2025-01-01", "2025-12-21"), spans(ComparePeriod.YEAR, "2026-12-21"));
        assertEquals(List.of("2028-01-01", "2028-02-29", "2027-01-01", "2027-02-28"), spans(ComparePeriod.YEAR, "2028-02-29"));
    }

    @Test
    @DisplayName("timeline steps grow with the range")
    void timelineStepsGrowWithTheRange() {
        assertEquals(Granularity.DAY, ComparisonSpans.granularity(d("2026-11-01"), d("2026-12-31")));
        assertEquals(Granularity.WEEK, ComparisonSpans.granularity(d("2026-01-01"), d("2026-12-31")));
        assertEquals(Granularity.MONTH, ComparisonSpans.granularity(d("2025-01-01"), d("2026-12-31")));
    }
}
