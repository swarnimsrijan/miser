package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.request.CreateCreditCardRequest;
import com.miser.moneyTracker.dto.request.UpdateCreditCardRequest;
import com.miser.moneyTracker.dto.response.CreditCardResponse;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.mapper.CreditCardMapper;
import com.miser.moneyTracker.model.entity.CreditCard;
import com.miser.moneyTracker.repository.BankRepository;
import com.miser.moneyTracker.repository.CreditCardRepository;
import com.miser.moneyTracker.service.CreditCardService;
import com.miser.moneyTracker.service.CurrentUserService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CreditCardServiceImpl implements CreditCardService {

    private final CreditCardRepository creditCardRepository;
    private final BankRepository bankRepository;
    private final CurrentUserService currentUserService;
    private final CreditCardMapper creditCardMapper;

    @Audited("card.create")
    @Transactional
    @Override
    public CreditCardResponse create(CreateCreditCardRequest request) {
        var bank = bankRepository.findById(request.getBankId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank not found"));
        if (bank.isWallet()) throw new IllegalArgumentException("A credit card needs a bank or card issuer, not a wallet");
        CreditCard card = CreditCard.builder()
                .user(currentUserService.getCurrentUser())
                .bank(bank)
                .cardName(request.getCardName())
                .maskedNumber(request.getMaskedNumber())
                .creditLimit(request.getCreditLimit())
                .billingDate(request.getBillingDate())
                .dueDate(request.getDueDate())
                .currency(request.getCurrency())
                .status("ACTIVE")
                .build();
        return creditCardMapper.toResponse(creditCardRepository.save(card));
    }

    /** Edits one of the current user's own cards. */
    @Audited("card.update")
    @Transactional
    @Override
    public CreditCardResponse update(Long id, UpdateCreditCardRequest request) {
        Long userId = currentUserService.getCurrentUserId();
        CreditCard card = creditCardRepository.findWithBankByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
        var bank = bankRepository.findById(request.getBankId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank not found"));
        if (bank.isWallet()) throw new IllegalArgumentException("A credit card needs a bank or card issuer, not a wallet");
        card.setBank(bank);
        card.setCardName(request.getCardName());
        card.setMaskedNumber(request.getMaskedNumber());
        card.setCreditLimit(request.getCreditLimit());
        card.setBillingDate(request.getBillingDate());
        card.setDueDate(request.getDueDate());
        card.setCurrency(request.getCurrency());
        if (request.getStatus() != null) card.setStatus(status(request.getStatus()));
        return creditCardMapper.toResponse(creditCardRepository.save(card));
    }

    private static String status(String value) {
        String status = value.trim().toUpperCase(Locale.ENGLISH);
        if (!status.equals("ACTIVE") && !status.equals("CLOSED")) {
            throw new IllegalArgumentException("Status must be ACTIVE or CLOSED");
        }
        return status;
    }

    @Transactional(readOnly = true)
    @Override
    public List<CreditCardResponse> getAllForCurrentUser() {
        return creditCardRepository.findByUserId(currentUserService.getCurrentUserId()).stream()
                .map(creditCardMapper::toResponse)
                .toList();
    }
}
