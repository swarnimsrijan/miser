package com.miser.moneyTracker.creditcard;

import com.miser.moneyTracker.bank.BankRepository;
import com.miser.moneyTracker.common.exception.ResourceNotFoundException;
import com.miser.moneyTracker.user.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CreditCardService {

    private final CreditCardRepository creditCardRepository;
    private final BankRepository bankRepository;
    private final CurrentUserService currentUserService;

    @Transactional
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
        return CreditCardResponse.from(creditCardRepository.save(card));
    }

    /** Edits one of the current user's own cards. */
    @Transactional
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
        return CreditCardResponse.from(creditCardRepository.save(card));
    }

    private static String status(String value) {
        String status = value.trim().toUpperCase(Locale.ENGLISH);
        if (!status.equals("ACTIVE") && !status.equals("CLOSED")) {
            throw new IllegalArgumentException("Status must be ACTIVE or CLOSED");
        }
        return status;
    }

    @Transactional(readOnly = true)
    public List<CreditCardResponse> getAllForCurrentUser() {
        return creditCardRepository.findByUserId(currentUserService.getCurrentUserId()).stream()
                .map(CreditCardResponse::from)
                .toList();
    }
}
