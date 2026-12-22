package com.miser.moneyTracker.ml

import com.miser.moneyTracker.insights.SpendingAnalytics
import com.miser.moneyTracker.service.CurrentUserService
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.time.YearMonth

/**
 * One monthly time series, oldest month first, with every month present
 * (missing months are 0). Values are rupees as doubles: this is model input,
 * not money to display or store.
 */
data class MonthlySeries(
    /** Stable key: "income", "expense", or "category:<id>" / "category:uncategorized". */
    val key: String,
    val label: String,
    val categoryId: Long?,
    val months: List<YearMonth>,
    val values: List<Double>,
) {
    init {
        require(months.size == values.size) { "months and values must align" }
    }

    val total: Double get() = values.sum()
    val nonZeroMonths: Int get() = values.count { it != 0.0 }
}

/**
 * Model-ready view of a user's history: the window it covers and whether the
 * last month is still in progress (forecasters and suggestion rules must not
 * treat a half month as a low-spend month).
 */
data class SpendingHistory(
    val from: YearMonth,
    val to: YearMonth,
    /** True when `to` is the current calendar month (partial data). */
    val lastMonthPartial: Boolean,
    val income: MonthlySeries,
    val expense: MonthlySeries,
    val categories: List<MonthlySeries>,
) {
    /** Complete months only, for training and backtesting. */
    fun completeMonths(): Int = income.months.size - if (lastMonthPartial) 1 else 0
}

/**
 * Builds the time series that forecasting and suggestions run on, straight
 * from transactions:
 *  - transfers between own accounts are excluded (no double counting);
 *  - category spend is net of refunds in the same category, floored at 0;
 *  - income is credits outside transfers and outside spend-category refunds;
 *  - every month in the window is present, zero-filled.
 */
@Service
class SpendingSeriesService(private val jdbc: JdbcClient, private val analytics: SpendingAnalytics) {

    @Transactional(readOnly = true)
    fun history(userId: Long, months: Int = 24, today: LocalDate = LocalDate.now()): SpendingHistory {
        require(months in 1..120) { "months must be between 1 and 120" }
        val to = analytics.anchorMonth(userId)
        val from = to.minusMonths(months.toLong() - 1)
        val window = generateSequence(from) { it.plusMonths(1) }.takeWhile { !it.isAfter(to) }.toList()
        val index = window.withIndex().associate { (i, m) -> m to i }

        data class Row(val month: YearMonth, val categoryId: Long?, val category: String?, val debit: Double, val credit: Double)
        val rows = jdbc.sql(
            """
            select date_trunc('month', t.transaction_date)::date as m, t.category_id, c.name as category,
                   coalesce(sum(case when t.transaction_type = 'DEBIT' then t.amount end), 0) as debit,
                   coalesce(sum(case when t.transaction_type = 'CREDIT' then t.amount end), 0) as credit
            from transactions t left join categories c on c.id = t.category_id
            where t.user_id = :u and not t.is_transfer and t.transaction_date between :from and :to
            group by 1, t.category_id, c.name
            """
        ).param("u", userId).param("from", from.atDay(1)).param("to", to.atEndOfMonth())
            .query { rs, _ ->
                Row(YearMonth.from(rs.getObject("m", LocalDate::class.java)),
                    rs.getObject("category_id", java.lang.Long::class.java)?.toLong(),
                    rs.getString("category"), rs.getBigDecimal("debit").toDouble(), rs.getBigDecimal("credit").toDouble())
            }.list()

        // A category with any debit in the window is a spend category: its credits are refunds.
        val spendCategories = rows.filter { it.debit > 0 }.map { it.categoryId }.toSet()
        val income = DoubleArray(window.size)
        val expense = DoubleArray(window.size)
        val byCategory = LinkedHashMap<Long?, Pair<String, DoubleArray>>()
        for (r in rows) {
            val i = index[r.month] ?: continue
            if (r.categoryId in spendCategories) {
                val (_, arr) = byCategory.getOrPut(r.categoryId) { (r.category ?: "Uncategorized") to DoubleArray(window.size) }
                arr[i] += r.debit - r.credit
            } else {
                income[i] += r.credit
            }
        }
        val categories = byCategory.map { (id, pair) ->
            val values = pair.second.map { round2(it.coerceAtLeast(0.0)) }
            MonthlySeries(if (id == null) "category:uncategorized" else "category:$id", pair.first, id, window, values)
        }.filter { it.total > 0 }.sortedByDescending { it.total }
        for (c in categories) c.values.forEachIndexed { i, v -> expense[i] += v }

        return SpendingHistory(
            from = from,
            to = to,
            lastMonthPartial = to == YearMonth.from(today) && today.dayOfMonth < today.lengthOfMonth(),
            income = MonthlySeries("income", "Income", null, window, income.map(::round2)),
            expense = MonthlySeries("expense", "Spending", null, window, expense.map(::round2)),
            categories = categories,
        )
    }

    private fun round2(v: Double) = Math.round(v * 100.0) / 100.0
}

@RestController
@RequestMapping("/api/insights/series")
class SpendingSeriesController(
    private val series: SpendingSeriesService,
    private val currentUser: CurrentUserService,
) {
    /** Monthly income, spending and per-category series (model input; also handy for charts). */
    @GetMapping
    fun history(@RequestParam(defaultValue = "24") months: Int): SpendingHistory =
        series.history(currentUser.getCurrentUserId(), months.coerceIn(1, 120))
}
