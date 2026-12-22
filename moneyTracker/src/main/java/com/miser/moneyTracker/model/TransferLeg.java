package com.miser.moneyTracker.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One side of a possible transfer between the user's own accounts and cards. */
@Builder
public record TransferLeg(
        long id,
        LocalDate date,
        BigDecimal amount,
        boolean debit,
        Long accountId,
        Long cardId) {
}
