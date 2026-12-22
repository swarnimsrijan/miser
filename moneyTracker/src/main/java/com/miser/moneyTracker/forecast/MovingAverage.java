package com.miser.moneyTracker.forecast;

import java.util.Arrays;

/** Average of the last {@code window} months. The simplest model and the fallback. */
public class MovingAverage implements Forecaster {

    private final int window;

    public MovingAverage() {
        this(3);
    }

    public MovingAverage(int window) {
        this.window = window;
    }

    @Override
    public String name() {
        return "moving_average";
    }

    @Override
    public int minHistory() {
        return 1;
    }

    @Override
    public double[] forecast(double[] history, int horizon) {
        if (history.length == 0) throw new IllegalArgumentException("empty history");
        double mean = ForecastMath.average(history, Math.max(0, history.length - window), history.length);
        double[] result = new double[horizon];
        Arrays.fill(result, mean);
        return result;
    }
}
