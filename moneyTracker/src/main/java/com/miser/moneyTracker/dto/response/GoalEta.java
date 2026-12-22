package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.time.LocalDate;
import java.time.YearMonth;

@Builder
public record GoalEta(long goalId, String name, LocalDate targetDate, YearMonth baselineCompletion,
                      YearMonth scenarioCompletion) {
}
