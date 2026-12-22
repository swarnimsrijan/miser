package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.TransactionType;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record TransactionResponse(
        Long id,
        LocalDate transactionDate,
        String description,
        String merchant,
        Long categoryId,
        String category,
        Long subCategoryId,
        String subCategory,
        BigDecimal amount,
        TransactionType transactionType,
        BigDecimal balance,
        String currency,
        String reference,
        Long accountId,
        Long creditCardId,
        boolean transfer,
        String brand,
        String paymentMethod) {
}
