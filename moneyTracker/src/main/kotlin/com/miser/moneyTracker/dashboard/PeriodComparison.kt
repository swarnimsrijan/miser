package com.miser.moneyTracker.dashboard

import com.miser.moneyTracker.service.CurrentUserService
import io.swagger.v3.oas.annotations.Operation
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** Week starts Monday; a year is the calendar year. */
enum class ComparePeriod { WEEK, MONTH, YEAR }

/** A span of days with what went out and came in (transfers between own accounts left out). */
data class PeriodTotals(
    val from: LocalDate,
    val to: LocalDate,
    val spent: BigDecimal,
    val income: BigDecimal,
    val transactionCount: Long,
)

/** current − previous, and that as a percent of previous (null when there was nothing before). */
data class Change(val amount: BigDecimal, val percent: BigDecimal?)

data class SubCategoryComparison(
    val subCategoryId: Long?,
    val subCategory: String,
    val current: BigDecimal,
    val previous: BigDecimal,
    val change: Change,
)

data class CategoryComparison(
    val categoryId: Long?,
    val category: String,
    val current: BigDecimal,
    val previous: BigDecimal,
    val change: Change,
    val subCategories: List<SubCategoryComparison>,
)

/** Spend in one whole period, oldest first, for a small trend chart. */
data class PeriodPoint(val from: LocalDate, val to: LocalDate, val spent: BigDecimal)

/**
 * This week, month or year so far against the same stretch of the one before:
 * on the 21st, the 1st–21st against last month's 1st–21st, so a period that has
 * only just begun isn't made to look thrifty. A period that has ended compares
 * against the whole of the previous one.
 */
data class PeriodComparisonResponse(
    val period: ComparePeriod,
    val current: PeriodTotals,
    val previous: PeriodTotals,
    val spentChange: Change,
    val incomeChange: Change,
    /** Every category spent on in either span, the biggest current spend first. */
    val categories: List<CategoryComparison>,
    /** The last [HISTORY] whole periods before this one, then this one so far. */
    val history: List<PeriodPoint>,
)

enum class Granularity { DAY, WEEK, MONTH }

data class TimelineBucket(val from: LocalDate, val to: LocalDate, val spent: BigDecimal, val income: BigDecimal)

/** Spend and income over any range, in day, week or month steps depending on its length. */
data class Timeline(val from: LocalDate, val to: LocalDate, val granularity: Granularity, val buckets: List<TimelineBucket>)

/** The two spans to compare for [period] as of [date]. Pure, so it is easy to test. */
object ComparisonSpans {
    fun of(period: ComparePeriod, date: LocalDate): Pair<ClosedRange<LocalDate>, ClosedRange<LocalDate>> {
        val start = startOf(period, date)
        val prevStart = minusOne(period, start)
        val prevEnd = if (date == endOf(period, date)) {
            endOf(period, prevStart) // a finished period: compare whole with whole
        } else when (period) {
            // The same weekday, the same day of the month (clipped to a shorter month), the same date last year.
            ComparePeriod.WEEK -> date.minusWeeks(1)
            ComparePeriod.MONTH -> date.minusMonths(1)
            ComparePeriod.YEAR -> date.minusYears(1)
        }
        return (start..date) to (prevStart..prevEnd)
    }

    fun startOf(period: ComparePeriod, date: LocalDate): LocalDate = when (period) {
        ComparePeriod.WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        ComparePeriod.MONTH -> date.withDayOfMonth(1)
        ComparePeriod.YEAR -> date.withDayOfYear(1)
    }

    fun endOf(period: ComparePeriod, date: LocalDate): LocalDate = when (period) {
        ComparePeriod.WEEK -> startOf(period, date).plusDays(6)
        ComparePeriod.MONTH -> date.with(TemporalAdjusters.lastDayOfMonth())
        ComparePeriod.YEAR -> date.with(TemporalAdjusters.lastDayOfYear())
    }

    fun minusOne(period: ComparePeriod, start: LocalDate): LocalDate = when (period) {
        ComparePeriod.WEEK -> start.minusWeeks(1)
        ComparePeriod.MONTH -> start.minusMonths(1)
        ComparePeriod.YEAR -> start.minusYears(1)
    }

    /** Day steps up to two months, week steps up to a year, month steps beyond. */
    fun granularity(from: LocalDate, to: LocalDate): Granularity {
        val days = ChronoUnit.DAYS.between(from, to) + 1
        return when {
            days <= 62 -> Granularity.DAY
            days <= 366 -> Granularity.WEEK
            else -> Granularity.MONTH
        }
    }
}

@Service
class PeriodComparisonService(private val jdbc: JdbcClient) {

    @Transactional(readOnly = true)
    fun compare(userId: Long, period: ComparePeriod, date: LocalDate): PeriodComparisonResponse {
        val (cur, prev) = ComparisonSpans.of(period, date)
        val current = totals(userId, cur)
        val previous = totals(userId, prev)
        return PeriodComparisonResponse(
            period = period,
            current = current,
            previous = previous,
            spentChange = change(current.spent, previous.spent),
            incomeChange = change(current.income, previous.income),
            categories = categories(userId, cur, prev),
            history = history(userId, period, date),
        )
    }

    @Transactional(readOnly = true)
    fun timeline(userId: Long, from: LocalDate, to: LocalDate): Timeline {
        val g = ComparisonSpans.granularity(from, to)
        val unit = when (g) { Granularity.DAY -> "day"; Granularity.WEEK -> "week"; Granularity.MONTH -> "month" }
        val rows = jdbc.sql(
            """
            select date_trunc('$unit', t.transaction_date)::date as b,
                   coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0) as spent,
                   coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0) as income
            from transactions t
            where t.user_id = :u and t.is_transfer = false and t.transaction_date between :from and :to
            group by 1
            """
        ).param("u", userId).param("from", from).param("to", to)
            .query { rs, _ -> rs.getObject("b", LocalDate::class.java) to (rs.getBigDecimal("spent") to rs.getBigDecimal("income")) }
            .list().toMap()
        // Every step in the range, empty ones too, each clipped to the range.
        val step: (LocalDate) -> LocalDate = when (g) {
            Granularity.DAY -> { d -> d.plusDays(1) }
            Granularity.WEEK -> { d -> d.plusWeeks(1) }
            Granularity.MONTH -> { d -> d.plusMonths(1) }
        }
        val first = when (g) {
            Granularity.DAY -> from
            Granularity.WEEK -> ComparisonSpans.startOf(ComparePeriod.WEEK, from)
            Granularity.MONTH -> from.withDayOfMonth(1)
        }
        val buckets = generateSequence(first, step).takeWhile { it <= to }.map { start ->
            val (spent, income) = rows[start] ?: (BigDecimal.ZERO to BigDecimal.ZERO)
            TimelineBucket(maxOf(start, from), minOf(step(start).minusDays(1), to), spent, income)
        }.toList()
        return Timeline(from, to, g, buckets)
    }

    private fun totals(userId: Long, span: ClosedRange<LocalDate>): PeriodTotals = jdbc.sql(
        """
        select coalesce(sum(t.amount) filter (where t.transaction_type = 'DEBIT'), 0) as spent,
               coalesce(sum(t.amount) filter (where t.transaction_type = 'CREDIT'), 0) as income,
               count(*) filter (where t.transaction_type = 'DEBIT') as n
        from transactions t
        where t.user_id = :u and t.is_transfer = false and t.transaction_date between :from and :to
        """
    ).param("u", userId).param("from", span.start).param("to", span.endInclusive).query { rs, _ ->
        PeriodTotals(span.start, span.endInclusive, rs.getBigDecimal("spent"), rs.getBigDecimal("income"), rs.getLong("n"))
    }.single()

    private fun categories(userId: Long, cur: ClosedRange<LocalDate>, prev: ClosedRange<LocalDate>): List<CategoryComparison> {
        data class Row(val catId: Long?, val cat: String, val subId: Long?, val sub: String?, val now: BigDecimal, val before: BigDecimal)
        val rows = jdbc.sql(
            """
            select c.id as cat_id, coalesce(c.name, 'Uncategorized') as cat, sc.id as sub_id, sc.name as sub,
                   coalesce(sum(t.amount) filter (where t.transaction_date between :cf and :ct), 0) as now,
                   coalesce(sum(t.amount) filter (where t.transaction_date between :pf and :pt), 0) as before
            from transactions t
            left join categories c on c.id = t.category_id
            left join sub_categories sc on sc.id = t.sub_category_id
            where t.user_id = :u and t.transaction_type = 'DEBIT' and t.is_transfer = false
              and (t.transaction_date between :cf and :ct or t.transaction_date between :pf and :pt)
            group by c.id, c.name, sc.id, sc.name
            """
        ).param("u", userId)
            .param("cf", cur.start).param("ct", cur.endInclusive)
            .param("pf", prev.start).param("pt", prev.endInclusive)
            .query { rs, _ ->
                Row(rs.getObject("cat_id") as Long?, rs.getString("cat"), rs.getObject("sub_id") as Long?, rs.getString("sub"),
                    rs.getBigDecimal("now"), rs.getBigDecimal("before"))
            }.list()
        return rows.groupBy { it.catId to it.cat }.map { (cat, catRows) ->
            val now = catRows.sumOf { it.now }
            val before = catRows.sumOf { it.before }
            val subs = catRows.map {
                SubCategoryComparison(it.subId, it.sub ?: "No subcategory", it.now, it.before, change(it.now, it.before))
            }.sortedWith(compareByDescending<SubCategoryComparison> { it.current }.thenByDescending { it.previous })
            CategoryComparison(cat.first, cat.second, now, before, change(now, before), subs)
        }.sortedWith(compareByDescending<CategoryComparison> { it.current }.thenByDescending { it.previous })
    }

    private fun history(userId: Long, period: ComparePeriod, date: LocalDate): List<PeriodPoint> {
        val thisStart = ComparisonSpans.startOf(period, date)
        val starts = generateSequence(thisStart) { ComparisonSpans.minusOne(period, it) }.take(HISTORY + 1).toList().reversed()
        val unit = period.name.lowercase()
        val spent = jdbc.sql(
            """
            select date_trunc('$unit', t.transaction_date)::date as b, sum(t.amount) as spent
            from transactions t
            where t.user_id = :u and t.transaction_type = 'DEBIT' and t.is_transfer = false
              and t.transaction_date between :from and :to
            group by 1
            """
        ).param("u", userId).param("from", starts.first()).param("to", date)
            .query { rs, _ -> rs.getObject("b", LocalDate::class.java) to rs.getBigDecimal("spent") }.list().toMap()
        return starts.map { s ->
            val end = if (s == thisStart) date else ComparisonSpans.endOf(period, s)
            PeriodPoint(s, end, spent[s] ?: BigDecimal.ZERO)
        }
    }

    private fun change(now: BigDecimal, before: BigDecimal): Change = Change(
        now.subtract(before),
        if (before.signum() == 0) null
        else now.subtract(before).multiply(BigDecimal(100)).divide(before, 1, RoundingMode.HALF_UP),
    )

    companion object {
        const val HISTORY = 6
    }
}

@RestController
@RequestMapping("/api/dashboard")
class PeriodComparisonController(private val service: PeriodComparisonService, private val currentUser: CurrentUserService) {

    /** Week, month or year so far against the same stretch of the previous one, overall and per category. */
    @Operation(operationId = "comparePeriods")
    @GetMapping("/compare")
    fun compare(
        @RequestParam(defaultValue = "MONTH") period: ComparePeriod,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate?,
    ): PeriodComparisonResponse = service.compare(currentUser.getCurrentUserId(), period, date ?: LocalDate.now())

    /** Spend and income between any two dates, in day, week or month steps. */
    @Operation(operationId = "spendingTimeline")
    @GetMapping("/timeline")
    fun timeline(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate,
    ): Timeline {
        require(!to.isBefore(from)) { "to must not be before from" }
        require(ChronoUnit.DAYS.between(from, to) <= 366L * 10) { "Pick at most ten years" }
        return service.timeline(currentUser.getCurrentUserId(), from, to)
    }
}
