package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.GoalStatus;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Builder
public record GoalResponse(
        long id,
        String name,
        BigDecimal targetAmount,
        BigDecimal savedAmount,
        BigDecimal remaining,
        BigDecimal percentComplete,
        LocalDate targetDate,
        int priority,
        GoalStatus status,
        /** Needed per month from now to hit the target date. */
        BigDecimal requiredMonthly,
        /** When the goal completes if average monthly savings go to goals in priority order. */
        YearMonth projectedCompletion,
        Boolean onTrack) {
}
