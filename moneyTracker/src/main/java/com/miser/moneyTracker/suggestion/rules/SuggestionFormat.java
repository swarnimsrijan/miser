package com.miser.moneyTracker.suggestion.rules;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Formatting and rounding shared by the suggestion rules. */
public final class SuggestionFormat {

    private SuggestionFormat() {
    }

    public static String rupees(double v) {
        return "₹" + String.format("%,.0f", v);
    }

    public static String rupees(BigDecimal v) {
        return rupees(v.doubleValue());
    }

    public static BigDecimal money(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal confidence(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }

    /** A url-safe key part: lower case, runs of other characters become one dash, at most 60 characters. */
    public static String slug(String s) {
        String slug = s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        int start = 0;
        int end = slug.length();
        while (start < end && slug.charAt(start) == '-') start++;
        while (end > start && slug.charAt(end - 1) == '-') end--;
        slug = slug.substring(start, end);
        slug = slug.substring(0, Math.min(60, slug.length()));
        return slug.isEmpty() ? "x" : slug;
    }
}
