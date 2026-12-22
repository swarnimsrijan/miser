package com.miser.moneyTracker.forecast;

import java.util.List;

/** Small numeric helpers with the exact semantics of the Kotlin standard library calls they replace. */
final class ForecastMath {

    private ForecastMath() {
    }

    /** Mean of {@code values[from, to)}, summed in order; NaN when empty. */
    static double average(double[] values, int from, int to) {
        double sum = 0.0;
        for (int i = from; i < to; i++) sum += values[i];
        int count = to - from;
        return count == 0 ? Double.NaN : sum / count;
    }

    static double average(double[] values) {
        return average(values, 0, values.length);
    }

    static double average(List<Double> values) {
        double sum = 0.0;
        for (double v : values) sum += v;
        return values.isEmpty() ? Double.NaN : sum / values.size();
    }

    /** {@code value}, or {@code min} if it is smaller. */
    static double atLeast(double value, double min) {
        return value < min ? min : value;
    }
}
