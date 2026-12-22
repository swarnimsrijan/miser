package com.miser.moneyTracker.model.enums;

/** How often a recurring payment repeats, with the average period in days. */
public enum Frequency {
    WEEKLY(7.0), MONTHLY(30.44), QUARTERLY(91.3), YEARLY(365.25);

    private final double days;

    Frequency(double days) {
        this.days = days;
    }

    public double days() {
        return days;
    }
}
