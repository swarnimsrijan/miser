package com.miser.moneyTracker.mapper;

import com.miser.moneyTracker.dto.response.CreditCardResponse;
import com.miser.moneyTracker.model.entity.CreditCard;

import org.springframework.stereotype.Component;

/** Maps a {@link CreditCard} entity onto its API response. */
@Component
public class CreditCardMapper {

    public CreditCardResponse toResponse(CreditCard card) {
        return CreditCardResponse.builder()
                .id(card.getId())
                .bankId(card.getBank().getId())
                .bankName(card.getBank().getName())
                .cardName(card.getCardName())
                .maskedNumber(card.getMaskedNumber())
                .creditLimit(card.getCreditLimit())
                .billingDate(card.getBillingDate())
                .dueDate(card.getDueDate())
                .currency(card.getCurrency())
                .status(card.getStatus())
                .createdAt(card.getCreatedAt())
                .build();
    }
}
