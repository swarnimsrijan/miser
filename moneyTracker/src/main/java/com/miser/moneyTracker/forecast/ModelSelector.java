package com.miser.moneyTracker.forecast;

import com.miser.moneyTracker.model.ModelRun;
import com.miser.moneyTracker.model.SeriesPrediction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Picks the model with the lowest backtest MAE for one series (ties go to the
 * simpler model, which comes first in {@code models}) and builds an 80% range from
 * its backtest errors, widened by √h for months further out.
 *
 * <p>With fewer than {@link #MIN_HISTORY} complete months it doesn't trust any backtest:
 * it uses the 3-month average with a wide range and says so ({@link #FALLBACK}).
 */
public class ModelSelector {

    public static final int MIN_HISTORY = 6;
    public static final String FALLBACK = "fallback_average";
    public static final String NO_DATA = "no_data";

    private final List<Forecaster> models;

    public ModelSelector() {
        this(List.of(new MovingAverage(), new SeasonalNaive(), new HoltWinters()));
    }

    public ModelSelector(List<Forecaster> models) {
        this.models = models;
    }

    public SeriesPrediction predict(double[] y, int horizon) {
        if (horizon < 1) throw new IllegalArgumentException("horizon must be at least 1");
        if (y.length == 0) {
            List<Double> zeros = Collections.nCopies(horizon, 0.0);
            return new SeriesPrediction(NO_DATA, zeros, zeros, zeros, null, List.of());
        }
        if (y.length >= MIN_HISTORY) {
            List<ModelRun> runs = new ArrayList<>();
            for (Forecaster model : models) {
                if (y.length < model.minHistory() + Backtester.MIN_ORIGINS) continue;
                try {
                    runs.add(new ModelRun(model.name(), true, Backtester.score(model, y), null));
                } catch (RuntimeException e) {
                    runs.add(new ModelRun(model.name(), false, null, e));
                }
            }
            ModelRun best = null;
            for (ModelRun run : runs) {
                if (!run.ok() || run.score() == null) continue;
                if (best == null || run.score().mae() < best.score().mae()) best = run;
            }
            if (best != null) {
                String bestName = best.model();
                Forecaster model = models.stream().filter(m -> m.name().equals(bestName)).findFirst().orElseThrow();
                List<Double> point = new ArrayList<>();
                for (double v : model.forecast(y, horizon)) point.add(ForecastMath.atLeast(v, 0.0));
                double q = quantile(best.score().absErrors(), 0.8);
                List<Double> low = new ArrayList<>();
                List<Double> high = new ArrayList<>();
                for (int h = 0; h < point.size(); h++) {
                    double p = point.get(h);
                    low.add(ForecastMath.atLeast(p - q * Math.sqrt(h + 1.0), 0.0));
                }
                for (int h = 0; h < point.size(); h++) {
                    double p = point.get(h);
                    high.add(p + q * Math.sqrt(h + 1.0));
                }
                return SeriesPrediction.builder()
                        .model(model.name())
                        .values(point)
                        .low(low)
                        .high(high)
                        .score(best.score())
                        .runs(runs)
                        .build();
            }
            return fallback(y, horizon, runs);
        }
        return fallback(y, horizon, List.of());
    }

    private SeriesPrediction fallback(double[] y, int horizon, List<ModelRun> runs) {
        double p = ForecastMath.atLeast(new MovingAverage().forecast(y, 1)[0], 0.0);
        // No trustworthy errors: use the spread of the history, and at least ±40%.
        double spread = Math.max(1.28 * stdDev(y), 0.4 * p);
        return SeriesPrediction.builder()
                .model(FALLBACK)
                .values(Collections.nCopies(horizon, p))
                .low(Collections.nCopies(horizon, ForecastMath.atLeast(p - spread, 0.0)))
                .high(Collections.nCopies(horizon, p + spread))
                .score(null)
                .runs(runs)
                .build();
    }

    private static double quantile(List<Double> values, double q) {
        List<Double> sorted = new ArrayList<>(values);
        sorted.sort(null);
        int index = (int) Math.ceil(q * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(index, sorted.size() - 1)));
    }

    private static double stdDev(double[] y) {
        double mean = ForecastMath.average(y);
        double sum = 0.0;
        for (double v : y) sum += (v - mean) * (v - mean);
        return Math.sqrt(sum / y.length);
    }
}
