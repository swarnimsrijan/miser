package com.miser.moneyTracker.model;

import com.miser.moneyTracker.model.enums.GoalStatus;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A savings goal as stored. */
@Builder
public record GoalRow(long id, String name, BigDecimal target, BigDecimal saved, LocalDate targetDate, int priority,
                      GoalStatus status) {
}
