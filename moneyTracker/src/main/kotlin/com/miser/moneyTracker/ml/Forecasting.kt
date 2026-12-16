package com.miser.moneyTracker.ml

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.sqrt

/**
 * A monthly forecasting model. Implementations are pure and stateless: they
 * get the training history (oldest first, complete months only) and return
 * point forecasts for the next [horizon] months.
 */
interface Forecaster {
    /** Stable id, used in the API response and as a metric tag. */
    val name: String

    /** Fewest training months the model needs to forecast at all. */
    val minHistory: Int

    fun forecast(history: DoubleArray, horizon: Int): DoubleArray
}

/** Average of the last [window] months. The simplest model and the fallback. */
class MovingAverage(private val window: Int = 3) : Forecaster {
    override val name = "moving_average"
    override val minHistory = 1

    override fun forecast(history: DoubleArray, horizon: Int): DoubleArray {
        require(history.isNotEmpty()) { "empty history" }
        val mean = history.takeLast(window).average()
        return DoubleArray(horizon) { mean }
    }
}

/** Same month last year: captures festive seasons, annual fees and the like. */
class SeasonalNaive(private val period: Int = 12) : Forecaster {
    override val name = "seasonal_naive"
    override val minHistory = period

    override fun forecast(history: DoubleArray, horizon: Int): DoubleArray {
        require(history.size >= period) { "needs $period months" }
        return DoubleArray(horizon) { h -> history[history.size - period + h % period] }
    }
}

/**
 * Additive Holt-Winters (level, trend, yearly seasonality). Smoothing
 * parameters are picked by a small grid search on one-step-ahead squared
 * error over the training data; the trend is damped so a few rising months
 * don't extrapolate into a runaway forecast.
 */
class HoltWinters(private val period: Int = 12) : Forecaster {
    override val name = "holt_winters"
    override val minHistory = 2 * period

    private val alphas = doubleArrayOf(0.1, 0.3, 0.5, 0.7)
    private val betas = doubleArrayOf(0.0, 0.05, 0.15)
    private val gammas = doubleArrayOf(0.05, 0.2, 0.4)
    private val damping = 0.9

    private class Fit(val sse: Double, val level: Double, val trend: Double, val season: DoubleArray)

    override fun forecast(history: DoubleArray, horizon: Int): DoubleArray {
        require(history.size >= minHistory) { "needs $minHistory months" }
        var best: Fit? = null
        for (a in alphas) for (b in betas) for (g in gammas) {
            val fit = fit(history, a, b, g)
            if (best == null || fit.sse < best.sse) best = fit
        }
        val fit = best!!
        val n = history.size
        var dampSum = 0.0
        return DoubleArray(horizon) { h ->
            dampSum += Math.pow(damping, (h + 1).toDouble())
            fit.level + dampSum * fit.trend + fit.season[(n + h) % period]
        }
    }

    private fun fit(y: DoubleArray, alpha: Double, beta: Double, gamma: Double): Fit {
        val m = period
        var level = y.copyOfRange(0, m).average()
        var trend = (y.copyOfRange(m, 2 * m).average() - level) / m
        val season = DoubleArray(m) { y[it] - level }
        var sse = 0.0
        for (t in m until y.size) {
            val s = season[t % m]
            val fitted = level + damping * trend + s
            sse += (y[t] - fitted) * (y[t] - fitted)
            val newLevel = alpha * (y[t] - s) + (1 - alpha) * (level + damping * trend)
            trend = beta * (newLevel - level) + (1 - beta) * damping * trend
            season[t % m] = gamma * (y[t] - newLevel) + (1 - gamma) * s
            level = newLevel
        }
        return Fit(sse, level, trend, season)
    }
}

/** One-step-ahead errors of a model over the last few months of history. */
data class BacktestScore(
    val mae: Double,
    /** Mean absolute percentage error over months with spend; null if every actual was 0. */
    val mape: Double?,
    val origins: Int,
    val absErrors: List<Double>,
)

/**
 * Rolling-origin backtest: for each of the last [maxOrigins] months, train on
 * everything before it and forecast it. Needs at least [MIN_ORIGINS] origins.
 */
object Backtester {
    const val MIN_ORIGINS = 3

    fun score(model: Forecaster, y: DoubleArray, maxOrigins: Int = 6): BacktestScore? {
        val first = max(model.minHistory, y.size - maxOrigins)
        if (y.size - first < MIN_ORIGINS) return null
        val errors = ArrayList<Double>()
        val pct = ArrayList<Double>()
        for (origin in first until y.size) {
            val predicted = model.forecast(y.copyOfRange(0, origin), 1)[0].coerceAtLeast(0.0)
            val e = abs(y[origin] - predicted)
            errors += e
            if (y[origin] > 0) pct += e / y[origin] * 100
        }
        return BacktestScore(errors.average(), pct.takeIf { it.isNotEmpty() }?.average(), errors.size, errors)
    }
}

/** What happened to one candidate model on one series (for metrics). */
data class ModelRun(val model: String, val ok: Boolean, val score: BacktestScore?, val error: Throwable? = null)

data class SeriesPrediction(
    val model: String,
    val values: List<Double>,
    val low: List<Double>,
    val high: List<Double>,
    /** Backtest of the chosen model; null for the fallback. */
    val score: BacktestScore?,
    val runs: List<ModelRun>,
)

/**
 * Picks the model with the lowest backtest MAE for one series (ties go to the
 * simpler model, which comes first in [models]) and builds an 80% range from
 * its backtest errors, widened by √h for months further out.
 *
 * With fewer than [MIN_HISTORY] complete months it doesn't trust any backtest:
 * it uses the 3-month average with a wide range and says so ([FALLBACK]).
 */
class ModelSelector(
    private val models: List<Forecaster> = listOf(MovingAverage(), SeasonalNaive(), HoltWinters()),
) {
    companion object {
        const val MIN_HISTORY = 6
        const val FALLBACK = "fallback_average"
        const val NO_DATA = "no_data"
    }

    fun predict(y: DoubleArray, horizon: Int): SeriesPrediction {
        require(horizon >= 1) { "horizon must be at least 1" }
        if (y.isEmpty()) {
            val zeros = List(horizon) { 0.0 }
            return SeriesPrediction(NO_DATA, zeros, zeros, zeros, null, emptyList())
        }
        if (y.size >= MIN_HISTORY) {
            val runs = models.filter { y.size >= it.minHistory + Backtester.MIN_ORIGINS }.map { model ->
                try {
                    ModelRun(model.name, true, Backtester.score(model, y))
                } catch (e: RuntimeException) {
                    ModelRun(model.name, false, null, e)
                }
            }
            val best = runs.filter { it.ok && it.score != null }.minByOrNull { it.score!!.mae }
            if (best != null) {
                val model = models.first { it.name == best.model }
                val point = model.forecast(y, horizon).map { it.coerceAtLeast(0.0) }
                val q = quantile(best.score!!.absErrors, 0.8)
                return SeriesPrediction(
                    model = model.name,
                    values = point,
                    low = point.mapIndexed { h, p -> (p - q * sqrt(h + 1.0)).coerceAtLeast(0.0) },
                    high = point.mapIndexed { h, p -> p + q * sqrt(h + 1.0) },
                    score = best.score,
                    runs = runs,
                )
            }
            return fallback(y, horizon, runs)
        }
        return fallback(y, horizon, emptyList())
    }

    private fun fallback(y: DoubleArray, horizon: Int, runs: List<ModelRun>): SeriesPrediction {
        val p = MovingAverage().forecast(y, 1)[0].coerceAtLeast(0.0)
        // No trustworthy errors: use the spread of the history, and at least ±40%.
        val spread = max(1.28 * stdDev(y), 0.4 * p)
        return SeriesPrediction(
            model = FALLBACK,
            values = List(horizon) { p },
            low = List(horizon) { (p - spread).coerceAtLeast(0.0) },
            high = List(horizon) { p + spread },
            score = null,
            runs = runs,
        )
    }

    private fun quantile(values: List<Double>, q: Double): Double {
        val sorted = values.sorted()
        return sorted[(ceil(q * sorted.size).toInt() - 1).coerceIn(0, sorted.size - 1)]
    }

    private fun stdDev(y: DoubleArray): Double {
        val mean = y.average()
        return sqrt(y.sumOf { (it - mean) * (it - mean) } / y.size)
    }
}
