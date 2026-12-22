package com.miser.moneyTracker.model;

import com.miser.moneyTracker.model.enums.FeedbackAction;

import lombok.Builder;

import java.time.LocalDateTime;

/** The user's last feedback on one suggestion. */
@Builder
public record SuggestionFeedback(FeedbackAction action, LocalDateTime updatedAt) {
}
