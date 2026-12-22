package com.miser.moneyTracker.repository;

import com.miser.moneyTracker.model.SuggestionFeedback;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

/** Suggestion feedback and the extra spend data the suggestion rules need, scoped by user id. */
public interface SuggestionRepository {

    /** Records (or replaces) the user's feedback on a suggestion. */
    void upsertFeedback(long userId, String key, String rule, String action);

    /** The user's feedback by suggestion key. */
    Map<String, SuggestionFeedback> findFeedback(long userId);

    /** Food delivery spend (sub-category "Delivery") per month in [from, to]. */
    Map<YearMonth, Double> findDeliverySpendByMonth(long userId, LocalDate from, LocalDate to);
}
