package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.StatementType;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record StatementResponse(
        Long id,
        StatementType statementType,
        String status,
        Long accountId,
        Long creditCardId,
        LocalDate fromDate,
        LocalDate toDate,
        LocalDateTime uploadedAt,
        String issuer,
        String parserLayout,
        long transactionCount) {
}
