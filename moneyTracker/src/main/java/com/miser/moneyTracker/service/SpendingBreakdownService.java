package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.MonthlyBySource;
import com.miser.moneyTracker.dto.response.SpendingBreakdown;

import java.time.LocalDate;

public interface SpendingBreakdownService {

    /**
     * The current user's spend by account/card, payment method and
     * category &rsaquo; subcategory &rsaquo; brand. {@code from} defaults to the
     * first of this month and {@code to} to today.
     */
    SpendingBreakdown breakdown(LocalDate from, LocalDate to);

    /** Spend per month for the last {@code months} months (1 to 36), split by account and card. */
    MonthlyBySource monthlyBySource(int months);
}
