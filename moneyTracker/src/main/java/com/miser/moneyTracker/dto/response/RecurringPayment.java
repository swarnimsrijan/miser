package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.Frequency;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A subscription, EMI or SIP: the same payee charged at a regular interval with a stable amount. */
@Builder
public record RecurringPayment(
        String name,
        String category,
        Frequency frequency,
        BigDecimal typicalAmount,
        BigDecimal monthlyEquivalent,
        int occurrences,
        LocalDate lastDate,
        LocalDate nextExpectedDate,
        /** False when the last charge is overdue by more than half a period (likely cancelled). */
        boolean active) {
}
