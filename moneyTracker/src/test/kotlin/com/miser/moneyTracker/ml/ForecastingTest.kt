package com.miser.moneyTracker.ml

import com.miser.moneyTracker.forecast.Backtester
import com.miser.moneyTracker.forecast.Forecaster
import com.miser.moneyTracker.forecast.HoltWinters
import com.miser.moneyTracker.forecast.ModelSelector
import com.miser.moneyTracker.forecast.MovingAverage
import com.miser.moneyTracker.forecast.SeasonalNaive
import org.junit.jupiter.api.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ForecastingTest {

    /** 30 months: level 20k, trend +100/month, ±6k yearly season, small noise. */
    private val seasonal = DoubleArray(30) { t ->
        20_000 + 100.0 * t + 6_000 * sin(2 * PI * t / 12) + Random(t).nextDouble(-300.0, 300.0)
    }

    @Test
    fun `moving average repeats the mean of the last three months`() {
        val f = MovingAverage().forecast(doubleArrayOf(1.0, 100.0, 200.0, 300.0), 2)
        assertEquals(listOf(200.0, 200.0), f.toList())
    }

    @Test
    fun `seasonal naive repeats the same month last year`() {
        val y = DoubleArray(14) { it.toDouble() }
        assertEquals(listOf(2.0, 3.0, 4.0), SeasonalNaive().forecast(y, 3).toList())
    }

    @Test
    fun `holt winters follows trend and season`() {
        val train = seasonal.copyOfRange(0, 27)
        val f = HoltWinters().forecast(train, 3)
        for (h in 0 until 3) {
            val actual = seasonal[27 + h]
            assertTrue(abs(f[h] - actual) / actual < 0.08, "h=$h forecast ${f[h]} vs $actual")
        }
    }

    @Test
    fun `backtest scores one-step-ahead errors over the last origins`() {
        // Moving average of a constant series with one jump at the end.
        val y = doubleArrayOf(10.0, 10.0, 10.0, 10.0, 10.0, 10.0, 10.0, 40.0)
        val score = assertNotNull(Backtester.score(MovingAverage(), y, 4))
        assertEquals(4, score.origins)
        assertEquals(listOf(0.0, 0.0, 0.0, 30.0), score.absErrors)
        assertEquals(7.5, score.mae)
        assertEquals(75.0 / 4, score.mape!!, 1e-9)
    }

    @Test
    fun `backtest needs enough origins and skips zero actuals in mape`() {
        assertNull(Backtester.score(SeasonalNaive(), DoubleArray(14) { 1.0 }))
        val zeros = assertNotNull(Backtester.score(MovingAverage(), DoubleArray(8)))
        assertEquals(0.0, zeros.mae)
        assertNull(zeros.mape)
    }

    @Test
    fun `selector prefers a seasonal model on seasonal data`() {
        val p = ModelSelector().predict(seasonal, 3)
        assertTrue(p.model in setOf("holt_winters", "seasonal_naive"), "picked ${p.model}")
        assertEquals(3, p.runs.size, "all three candidates ran")
        val ma = assertNotNull(p.runs.first { it.model == "moving_average" }.score)
        assertTrue(p.score!!.mae < ma.mae, "beats the moving average")
    }

    @Test
    fun `selector prefers the simple model on flat noisy data`() {
        val r = Random(1)
        val flat = DoubleArray(30) { 10_000 + r.nextDouble(-200.0, 200.0) }
        val p = ModelSelector().predict(flat, 3)
        assertEquals("moving_average", p.model)
    }

    @Test
    fun `ranges contain the point, never go below zero and widen with the horizon`() {
        for (y in listOf(seasonal, DoubleArray(10) { if (it % 2 == 0) 0.0 else 900.0 }, doubleArrayOf(500.0, 800.0))) {
            val p = ModelSelector().predict(y, 4)
            for (h in 0 until 4) {
                assertTrue(p.low[h] in 0.0..p.values[h] && p.values[h] <= p.high[h], "${p.model} h=$h")
            }
            assertTrue(p.high[3] - p.low[3] >= p.high[0] - p.low[0] - 1e-9, "${p.model} widens or stays")
        }
    }

    @Test
    fun `short history falls back to a wide average`() {
        val p = ModelSelector().predict(doubleArrayOf(1_000.0, 1_200.0, 1_100.0), 2)
        assertEquals(ModelSelector.FALLBACK, p.model)
        assertNull(p.score)
        assertEquals(1_100.0, p.values[0], 1e-9)
        assertTrue(p.high[0] - p.values[0] >= 440.0 - 1e-9, "at least ±40%")
    }

    @Test
    fun `no history forecasts zero`() {
        val p = ModelSelector().predict(DoubleArray(0), 3)
        assertEquals(ModelSelector.NO_DATA, p.model)
        assertEquals(listOf(0.0, 0.0, 0.0), p.values)
    }

    @Test
    fun `a failing model is reported and the others still answer`() {
        val broken = object : Forecaster {
            override fun name() = "broken"
            override fun minHistory() = 1
            override fun forecast(history: DoubleArray, horizon: Int): DoubleArray = error("boom")
        }
        val p = ModelSelector(listOf(broken, MovingAverage())).predict(DoubleArray(12) { 100.0 }, 1)
        assertEquals("moving_average", p.model)
        val run = p.runs.first { it.model == "broken" }
        assertFalse(run.ok)
        assertNotNull(run.error)
    }
}
