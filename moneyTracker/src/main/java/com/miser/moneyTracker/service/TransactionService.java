package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.request.UpdateTransactionCategoryRequest;
import com.miser.moneyTracker.dto.response.TransactionResponse;
import com.miser.moneyTracker.model.enums.TransactionType;

import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface TransactionService {

    Page<TransactionResponse> search(LocalDate from, LocalDate to,
                                            Long accountId, Long creditCardId,
                                            Long categoryId, TransactionType type,
                                            String query, int page, int size);

    TransactionResponse updateCategory(Long transactionId, UpdateTransactionCategoryRequest request);

    TransactionResponse updateTransfer(Long transactionId, boolean transfer);
}
