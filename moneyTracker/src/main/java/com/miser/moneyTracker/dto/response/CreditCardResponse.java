package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record CreditCardResponse(
        Long id,
        Long bankId,
        String bankName,
        String cardName,
        String maskedNumber,
        BigDecimal creditLimit,
        Integer billingDate,
        Integer dueDate,
        String currency,
        String status,
        LocalDateTime createdAt) {
}
