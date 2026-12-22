package com.miser.moneyTracker.ml

import com.miser.moneyTracker.common.money
import com.miser.moneyTracker.metrics.MiserMetrics
import com.miser.moneyTracker.service.CurrentUserService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

data class ForecastPoint(
    val month: YearMonth,
    val amount: BigDecimal,
    /** 80% range, from the chosen model's backtest errors. */
    val low: BigDecimal,
    val high: BigDecimal,
)

data class ForecastAccuracy(
    /** Mean absolute error of one-month-ahead forecasts in the backtest, in rupees. */
    val mae: BigDecimal,
    /** Same, as a percentage of actual spend; null if those months had no spend. */
    val mapePercent: BigDecimal?,
    /** How many past months the model was tested on. */
    val backtestMonths: Int,
)

data class SeriesForecast(
    val key: String,
    val label: String,
    val categoryId: Long?,
    /** moving_average, seasonal_naive, holt_winters, fallback_average (too little history) or no_data. */
    val model: String,
    /** Complete months the model was trained on. */
    val historyMonths: Int,
    /** Null for fallback_average and no_data. */
    val accuracy: ForecastAccuracy?,
    val points: List<ForecastPoint>,
)

data class SpendingForecast(
    /** First and last complete months used for training (null without data). */
    val trainedFrom: YearMonth?,
    val trainedTo: YearMonth?,
    val historyMonths: Int,
    /** True when the latest month is still in progress; it's forecast, not trained on. */
    val lastMonthPartial: Boolean,
    val income: SeriesForecast,
    val expense: SeriesForecast,
    val categories: List<SeriesForecast>,
)

/**
 * Forecasts income, total spending and each category for the next months.
 * Every series gets the model that did best in its own backtest; see
 * Architecture/predictions-and-suggestions.md.
 */
@Service
class SpendingForecastService(
    private val series: SpendingSeriesService,
    private val metrics: MiserMetrics,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val selector = ModelSelector()

    @Transactional(readOnly = true)
    fun forecast(userId: Long, horizon: Int = 3, today: LocalDate = LocalDate.now()): SpendingForecast {
        require(horizon in 1..12) { "horizon must be between 1 and 12" }
        val history = series.history(userId, TRAINING_MONTHS, today)
        // Train on complete months only, starting at the first month with any activity
        // (leading empty months are "before the user's statements", not zero spend).
        val complete = history.completeMonths()
        val first = (0 until complete).firstOrNull { history.income.values[it] != 0.0 || history.expense.values[it] != 0.0 }
        val trainRange = if (first == null) IntRange.EMPTY else first until complete
        // The training window is 36 months, so there is always at least one complete month.
        val nextMonth = history.income.months[complete - 1].plusMonths(1)
        val horizonMonths = (0 until horizon).map { nextMonth.plusMonths(it.toLong()) }

        val models = mutableMapOf<String, Int>()
        fun predict(s: MonthlySeries): SeriesForecast {
            val y = trainRange.map { s.values[it] }.toDoubleArray()
            val p = selector.predict(y, horizon)
            for (run in p.runs) {
                metrics.forecastRun(run.model, if (run.ok) "ok" else "failed")
                run.score?.let { metrics.forecastBacktestError(run.model, it.mae, it.mape) }
                run.error?.let { log.error("Forecast model {} failed", run.model, it) }
            }
            metrics.forecastModelSelected(p.model)
            models.merge(p.model, 1, Int::plus)
            return SeriesForecast(
                key = s.key,
                label = s.label,
                categoryId = s.categoryId,
                model = p.model,
                historyMonths = y.size,
                accuracy = p.score?.let {
                    ForecastAccuracy(it.mae.toBigDecimal().money(), it.mape?.toBigDecimal()?.setScale(1, java.math.RoundingMode.HALF_UP), it.origins)
                },
                points = horizonMonths.indices.map { h ->
                    ForecastPoint(horizonMonths[h], p.values[h].toBigDecimal().money(),
                        p.low[h].toBigDecimal().money(), p.high[h].toBigDecimal().money())
                },
            )
        }

        val result = SpendingForecast(
            trainedFrom = if (trainRange.isEmpty()) null else history.income.months[trainRange.first],
            trainedTo = if (trainRange.isEmpty()) null else history.income.months[trainRange.last],
            historyMonths = trainRange.count(),
            lastMonthPartial = history.lastMonthPartial,
            income = predict(history.income),
            expense = predict(history.expense),
            categories = history.categories.map(::predict),
        )
        // One line per request: shape only, never amounts or category names.
        log.info("Spending forecast: {} series, {} months of history, models {}",
            2 + result.categories.size, result.historyMonths, models.toSortedMap())
        return result
    }

    companion object {
        /** Two full seasons for Holt-Winters plus room for a backtest. */
        const val TRAINING_MONTHS = 36
    }
}

@RestController
@RequestMapping("/api/predictions")
class PredictionController(
    private val forecasts: SpendingForecastService,
    private val currentUser: CurrentUserService,
) {
    /**
     * Forecast of income, total spending and each category for the next [months]
     * months (1–12), with an 80% range and the backtest accuracy of the chosen model.
     */
    @GetMapping("/spending")
    fun spending(@RequestParam(defaultValue = "3") months: Int): SpendingForecast =
        forecasts.forecast(currentUser.getCurrentUserId(), months.coerceIn(1, 12))
}
