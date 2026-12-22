package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.SpendingHistory;

import java.time.LocalDate;

/**
 * Builds the time series that forecasting and suggestions run on, straight
 * from transactions:
 * <ul>
 *   <li>transfers between own accounts are excluded (no double counting);</li>
 *   <li>category spend is net of refunds in the same category, floored at 0;</li>
 *   <li>income is credits outside transfers and outside spend-category refunds;</li>
 *   <li>every month in the window is present, zero-filled.</li>
 * </ul>
 */
public interface SpendingSeriesService {

    /** The current user's last {@code months} months (1–120), as of today. */
    SpendingHistory history(int months);

    SpendingHistory history(long userId, int months, LocalDate today);
}
