package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.FeedbackAction;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder(toBuilder = true)
public record Suggestion(
        /** Stable id: rule + subject. Used for feedback. */
        String key,
        String rule,
        String title,
        String message,
        /**
         * Rupees a month this would free up. For goal_gap it's the extra a month the
         * goal needs (money to redirect rather than a cut).
         */
        BigDecimal estimatedMonthlySaving,
        /** 0–1: how likely the estimate is to hold (rule-specific, see the design doc). */
        BigDecimal confidence,
        List<Evidence> evidence,
        /** The user's last feedback, if they accepted it (dismissed and done ones are hidden). */
        FeedbackAction status) {
}
