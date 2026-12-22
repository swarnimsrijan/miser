package com.miser.moneyTracker.forecast;

/** Same month last year: captures festive seasons, annual fees and the like. */
public class SeasonalNaive implements Forecaster {

    private final int period;

    public SeasonalNaive() {
        this(12);
    }

    public SeasonalNaive(int period) {
        this.period = period;
    }

    @Override
    public String name() {
        return "seasonal_naive";
    }

    @Override
    public int minHistory() {
        return period;
    }

    @Override
    public double[] forecast(double[] history, int horizon) {
        if (history.length < period) throw new IllegalArgumentException("needs " + period + " months");
        double[] result = new double[horizon];
        for (int h = 0; h < horizon; h++) result[h] = history[history.length - period + h % period];
        return result;
    }
}
