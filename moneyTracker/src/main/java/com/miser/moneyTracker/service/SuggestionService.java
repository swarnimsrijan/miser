package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.FeedbackResponse;
import com.miser.moneyTracker.dto.response.Suggestion;
import com.miser.moneyTracker.model.enums.FeedbackAction;

import java.time.LocalDate;
import java.util.List;

/**
 * Savings suggestions: builds the context once, runs the rules, hides what the
 * user dismissed or did in the last {@link #HIDE_DAYS} days, and stores feedback.
 */
public interface SuggestionService {

    int HISTORY_MONTHS = 24;

    /** Dismissed or done suggestions come back after this long if they still apply. */
    long HIDE_DAYS = 90L;

    /** The current user's suggestions as of today. */
    List<Suggestion> suggestions();

    List<Suggestion> suggestions(long userId, LocalDate today);

    /** Records the current user's feedback; 404 if {@code key} isn't one of their current suggestions. */
    FeedbackResponse recordFeedback(String key, FeedbackAction action);

    FeedbackResponse recordFeedback(long userId, String key, FeedbackAction action, LocalDate today);
}
