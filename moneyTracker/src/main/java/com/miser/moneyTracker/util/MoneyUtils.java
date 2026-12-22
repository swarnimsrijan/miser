package com.miser.moneyTracker.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Rounding helpers shared by the money calculations: 2 decimals for amounts, 1 for percentages. */
public final class MoneyUtils {

    public static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private MoneyUtils() {
    }

    /** Rounds an amount to paise (2 decimals, half up). */
    public static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** {@code value} as a percentage of {@code total}, 1 decimal, half up; 0 when the total is 0. */
    public static BigDecimal percentOf(BigDecimal value, BigDecimal total) {
        if (total.signum() == 0) return BigDecimal.ZERO;
        return value.multiply(HUNDRED).divide(total, 1, RoundingMode.HALF_UP);
    }

    /** Sum of the values, starting from {@link BigDecimal#ZERO}. */
    public static BigDecimal sum(Iterable<BigDecimal> values) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal value : values) total = total.add(value);
        return total;
    }
}
