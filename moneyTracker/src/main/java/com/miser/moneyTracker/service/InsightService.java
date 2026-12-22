package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.RecurringPayment;
import com.miser.moneyTracker.dto.response.Tip;

import java.util.List;

/** Recurring payments and savings tips. */
public interface InsightService {

    /** Subscriptions, EMIs and other regular payments of the current user from the last 12 months. */
    List<RecurringPayment> recurring();

    List<RecurringPayment> recurring(long userId);

    /** Actionable savings tips: budget alerts, spending spikes, subscriptions, savings rate, goals. */
    List<Tip> tips();
}
