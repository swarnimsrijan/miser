package com.miser.moneyTracker.dashboard

import com.miser.moneyTracker.model.enums.ComparePeriod
import com.miser.moneyTracker.model.enums.Granularity
import com.miser.moneyTracker.rules.ComparisonSpans
import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlin.test.assertEquals

class ComparisonSpansTest {
    private fun d(s: String) = LocalDate.parse(s)
    private fun spans(p: ComparePeriod, date: String) = ComparisonSpans.of(p, d(date)).let {
        listOf(it.first.start, it.first.endInclusive, it.second.start, it.second.endInclusive).map(LocalDate::toString)
    }

    @Test
    fun `a month so far is compared with the same days of the month before`() {
        assertEquals(listOf("2026-12-01", "2026-12-21", "2026-11-01", "2026-11-21"), spans(ComparePeriod.MONTH, "2026-12-21"))
    }

    @Test
    fun `a longer month is clipped to the shorter one before it`() {
        assertEquals(listOf("2026-03-01", "2026-03-30", "2026-02-01", "2026-02-28"), spans(ComparePeriod.MONTH, "2026-03-30"))
    }

    @Test
    fun `a finished month is compared with the whole month before`() {
        assertEquals(listOf("2026-11-01", "2026-11-30", "2026-10-01", "2026-10-31"), spans(ComparePeriod.MONTH, "2026-11-30"))
    }

    @Test
    fun `weeks run Monday to the same weekday`() {
        // 2026-12-24 is a Thursday.
        assertEquals(listOf("2026-12-21", "2026-12-24", "2026-12-14", "2026-12-17"), spans(ComparePeriod.WEEK, "2026-12-24"))
    }

    @Test
    fun `a year so far against last year up to the same date, leap day included`() {
        assertEquals(listOf("2026-01-01", "2026-12-21", "2025-01-01", "2025-12-21"), spans(ComparePeriod.YEAR, "2026-12-21"))
        assertEquals(listOf("2028-01-01", "2028-02-29", "2027-01-01", "2027-02-28"), spans(ComparePeriod.YEAR, "2028-02-29"))
    }

    @Test
    fun `timeline steps grow with the range`() {
        assertEquals(Granularity.DAY, ComparisonSpans.granularity(d("2026-11-01"), d("2026-12-31")))
        assertEquals(Granularity.WEEK, ComparisonSpans.granularity(d("2026-01-01"), d("2026-12-31")))
        assertEquals(Granularity.MONTH, ComparisonSpans.granularity(d("2025-01-01"), d("2026-12-31")))
    }
}
