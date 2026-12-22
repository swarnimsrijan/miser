package com.miser.moneyTracker.mapper;

import com.miser.moneyTracker.dto.response.TransactionResponse;
import com.miser.moneyTracker.model.entity.Transaction;

import org.springframework.stereotype.Component;

/** Maps a {@link Transaction} entity onto its API response. */
@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .transactionDate(transaction.getTransactionDate())
                .description(transaction.getDescription())
                .merchant(transaction.getMerchant() == null ? null : transaction.getMerchant().getName())
                .categoryId(transaction.getCategory() == null ? null : transaction.getCategory().getId())
                .category(transaction.getCategory() == null ? null : transaction.getCategory().getName())
                .subCategoryId(transaction.getSubCategory() == null ? null : transaction.getSubCategory().getId())
                .subCategory(transaction.getSubCategory() == null ? null : transaction.getSubCategory().getName())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .balance(transaction.getBalance())
                .currency(transaction.getCurrency())
                .reference(transaction.getReference())
                .accountId(transaction.getAccount() == null ? null : transaction.getAccount().getId())
                .creditCardId(transaction.getCreditCard() == null ? null : transaction.getCreditCard().getId())
                .transfer(transaction.isTransfer())
                .brand(transaction.getBrand())
                .paymentMethod(transaction.getPaymentMethod())
                .build();
    }
}
