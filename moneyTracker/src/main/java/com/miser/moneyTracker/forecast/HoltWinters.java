package com.miser.moneyTracker.forecast;

/**
 * Additive Holt-Winters (level, trend, yearly seasonality). Smoothing
 * parameters are picked by a small grid search on one-step-ahead squared
 * error over the training data; the trend is damped so a few rising months
 * don't extrapolate into a runaway forecast.
 */
public class HoltWinters implements Forecaster {

    private static final double[] ALPHAS = {0.1, 0.3, 0.5, 0.7};
    private static final double[] BETAS = {0.0, 0.05, 0.15};
    private static final double[] GAMMAS = {0.05, 0.2, 0.4};
    private static final double DAMPING = 0.9;

    private final int period;

    public HoltWinters() {
        this(12);
    }

    public HoltWinters(int period) {
        this.period = period;
    }

    private record Fit(double sse, double level, double trend, double[] season) {
    }

    @Override
    public String name() {
        return "holt_winters";
    }

    @Override
    public int minHistory() {
        return 2 * period;
    }

    @Override
    public double[] forecast(double[] history, int horizon) {
        if (history.length < minHistory()) throw new IllegalArgumentException("needs " + minHistory() + " months");
        Fit best = null;
        for (double a : ALPHAS) {
            for (double b : BETAS) {
                for (double g : GAMMAS) {
                    Fit fit = fit(history, a, b, g);
                    if (best == null || fit.sse() < best.sse()) best = fit;
                }
            }
        }
        Fit fit = best;
        int n = history.length;
        double dampSum = 0.0;
        double[] result = new double[horizon];
        for (int h = 0; h < horizon; h++) {
            dampSum += Math.pow(DAMPING, (double) (h + 1));
            result[h] = fit.level() + dampSum * fit.trend() + fit.season()[(n + h) % period];
        }
        return result;
    }

    private Fit fit(double[] y, double alpha, double beta, double gamma) {
        int m = period;
        double level = ForecastMath.average(y, 0, m);
        double trend = (ForecastMath.average(y, m, 2 * m) - level) / m;
        double[] season = new double[m];
        for (int i = 0; i < m; i++) season[i] = y[i] - level;
        double sse = 0.0;
        for (int t = m; t < y.length; t++) {
            double s = season[t % m];
            double fitted = level + DAMPING * trend + s;
            sse += (y[t] - fitted) * (y[t] - fitted);
            double newLevel = alpha * (y[t] - s) + (1 - alpha) * (level + DAMPING * trend);
            trend = beta * (newLevel - level) + (1 - beta) * DAMPING * trend;
            season[t % m] = gamma * (y[t] - newLevel) + (1 - gamma) * s;
            level = newLevel;
        }
        return new Fit(sse, level, trend, season);
    }
}
