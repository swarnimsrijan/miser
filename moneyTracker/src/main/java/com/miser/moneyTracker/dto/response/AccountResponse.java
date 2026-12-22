package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.AccountType;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AccountResponse(
        Long id,
        Long bankId,
        String bankName,
        /** BANK or WALLET. */
        String bankKind,
        String nickname,
        String accountNumberMasked,
        AccountType accountType,
        String currency,
        String status,
        LocalDateTime createdAt) {
}
