package com.miser.moneyTracker.ml;

import com.miser.moneyTracker.forecast.Backtester;
import com.miser.moneyTracker.forecast.Forecaster;
import com.miser.moneyTracker.forecast.HoltWinters;
import com.miser.moneyTracker.forecast.ModelSelector;
import com.miser.moneyTracker.forecast.MovingAverage;
import com.miser.moneyTracker.forecast.SeasonalNaive;
import com.miser.moneyTracker.model.BacktestScore;
import com.miser.moneyTracker.model.ModelRun;
import com.miser.moneyTracker.model.SeriesPrediction;
import com.miser.moneyTracker.synthetic.XorWowRandom;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForecastingTest {

    /** 30 months: level 20k, trend +100/month, ±6k yearly season, small noise. */
    private final double[] seasonal = new double[30];

    {
        for (int t = 0; t < seasonal.length; t++) {
            seasonal[t] = 20_000 + 100.0 * t + 6_000 * Math.sin(2 * Math.PI * t / 12)
                    + XorWowRandom.ofInt(t).nextDouble(-300.0, 300.0);
        }
    }

    @Test
    @DisplayName("moving average repeats the mean of the last three months")
    void movingAverageRepeatsTheMeanOfTheLastThreeMonths() {
        double[] f = new MovingAverage().forecast(new double[]{1.0, 100.0, 200.0, 300.0}, 2);
        assertArrayEquals(new double[]{200.0, 200.0}, f);
    }

    @Test
    @DisplayName("seasonal naive repeats the same month last year")
    void seasonalNaiveRepeatsTheSameMonthLastYear() {
        double[] y = new double[14];
        for (int i = 0; i < y.length; i++) y[i] = i;
        assertArrayEquals(new double[]{2.0, 3.0, 4.0}, new SeasonalNaive().forecast(y, 3));
    }

    @Test
    @DisplayName("holt winters follows trend and season")
    void holtWintersFollowsTrendAndSeason() {
        double[] train = Arrays.copyOfRange(seasonal, 0, 27);
        double[] f = new HoltWinters().forecast(train, 3);
        for (int h = 0; h < 3; h++) {
            double actual = seasonal[27 + h];
            assertTrue(Math.abs(f[h] - actual) / actual < 0.08, "h=" + h + " forecast " + f[h] + " vs " + actual);
        }
    }

    @Test
    @DisplayName("backtest scores one-step-ahead errors over the last origins")
    void backtestScoresOneStepAheadErrorsOverTheLastOrigins() {
        // Moving average of a constant series with one jump at the end.
        double[] y = {10.0, 10.0, 10.0, 10.0, 10.0, 10.0, 10.0, 40.0};
        BacktestScore score = Backtester.score(new MovingAverage(), y, 4);
        assertNotNull(score);
        assertEquals(4, score.origins());
        assertEquals(List.of(0.0, 0.0, 0.0, 30.0), score.absErrors());
        assertEquals(7.5, score.mae());
        assertEquals(75.0 / 4, score.mape(), 1e-9);
    }

    @Test
    @DisplayName("backtest needs enough origins and skips zero actuals in mape")
    void backtestNeedsEnoughOriginsAndSkipsZeroActualsInMape() {
        double[] ones = new double[14];
        Arrays.fill(ones, 1.0);
        assertNull(Backtester.score(new SeasonalNaive(), ones));
        BacktestScore zeros = Backtester.score(new MovingAverage(), new double[8]);
        assertNotNull(zeros);
        assertEquals(0.0, zeros.mae());
        assertNull(zeros.mape());
    }

    @Test
    @DisplayName("selector prefers a seasonal model on seasonal data")
    void selectorPrefersASeasonalModelOnSeasonalData() {
        SeriesPrediction p = new ModelSelector().predict(seasonal, 3);
        assertTrue(Set.of("holt_winters", "seasonal_naive").contains(p.model()), "picked " + p.model());
        assertEquals(3, p.runs().size(), "all three candidates ran");
        BacktestScore ma = p.runs().stream().filter(r -> r.model().equals("moving_average")).findFirst().orElseThrow().score();
        assertNotNull(ma);
        assertTrue(p.score().mae() < ma.mae(), "beats the moving average");
    }

    @Test
    @DisplayName("selector prefers the simple model on flat noisy data")
    void selectorPrefersTheSimpleModelOnFlatNoisyData() {
        XorWowRandom r = XorWowRandom.ofInt(1);
        double[] flat = new double[30];
        for (int i = 0; i < flat.length; i++) flat[i] = 10_000 + r.nextDouble(-200.0, 200.0);
        SeriesPrediction p = new ModelSelector().predict(flat, 3);
        assertEquals("moving_average", p.model());
    }

    @Test
    @DisplayName("ranges contain the point, never go below zero and widen with the horizon")
    void rangesContainThePointNeverGoBelowZeroAndWidenWithTheHorizon() {
        double[] alternating = new double[10];
        for (int i = 0; i < alternating.length; i++) alternating[i] = i % 2 == 0 ? 0.0 : 900.0;
        for (double[] y : List.of(seasonal, alternating, new double[]{500.0, 800.0})) {
            SeriesPrediction p = new ModelSelector().predict(y, 4);
            for (int h = 0; h < 4; h++) {
                double low = p.low().get(h);
                double value = p.values().get(h);
                assertTrue(low >= 0.0 && low <= value && value <= p.high().get(h), p.model() + " h=" + h);
            }
            assertTrue(p.high().get(3) - p.low().get(3) >= p.high().get(0) - p.low().get(0) - 1e-9, p.model() + " widens or stays");
        }
    }

    @Test
    @DisplayName("short history falls back to a wide average")
    void shortHistoryFallsBackToAWideAverage() {
        SeriesPrediction p = new ModelSelector().predict(new double[]{1_000.0, 1_200.0, 1_100.0}, 2);
        assertEquals(ModelSelector.FALLBACK, p.model());
        assertNull(p.score());
        assertEquals(1_100.0, p.values().get(0), 1e-9);
        assertTrue(p.high().get(0) - p.values().get(0) >= 440.0 - 1e-9, "at least ±40%");
    }

    @Test
    @DisplayName("no history forecasts zero")
    void noHistoryForecastsZero() {
        SeriesPrediction p = new ModelSelector().predict(new double[0], 3);
        assertEquals(ModelSelector.NO_DATA, p.model());
        assertEquals(List.of(0.0, 0.0, 0.0), p.values());
    }

    @Test
    @DisplayName("a failing model is reported and the others still answer")
    void aFailingModelIsReportedAndTheOthersStillAnswer() {
        Forecaster broken = new Forecaster() {
            @Override public String name() { return "broken"; }
            @Override public int minHistory() { return 1; }
            @Override public double[] forecast(double[] history, int horizon) { throw new IllegalStateException("boom"); }
        };
        double[] hundreds = new double[12];
        Arrays.fill(hundreds, 100.0);
        SeriesPrediction p = new ModelSelector(List.of(broken, new MovingAverage())).predict(hundreds, 1);
        assertEquals("moving_average", p.model());
        ModelRun run = p.runs().stream().filter(r -> r.model().equals("broken")).findFirst().orElseThrow();
        assertFalse(run.ok());
        assertNotNull(run.error());
    }
}
