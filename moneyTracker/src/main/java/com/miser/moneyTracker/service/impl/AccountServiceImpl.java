package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.audit.Audited;
import com.miser.moneyTracker.dto.request.CreateAccountRequest;
import com.miser.moneyTracker.dto.request.UpdateAccountRequest;
import com.miser.moneyTracker.dto.response.AccountResponse;
import com.miser.moneyTracker.exception.ResourceNotFoundException;
import com.miser.moneyTracker.mapper.AccountMapper;
import com.miser.moneyTracker.model.entity.Account;
import com.miser.moneyTracker.model.enums.AccountType;
import com.miser.moneyTracker.repository.AccountRepository;
import com.miser.moneyTracker.repository.BankRepository;
import com.miser.moneyTracker.service.AccountService;
import com.miser.moneyTracker.service.CurrentUserService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final BankRepository bankRepository;
    private final CurrentUserService currentUserService;
    private final AccountMapper accountMapper;

    @Audited("account.create")
    @Transactional
    @Override
    public AccountResponse create(CreateAccountRequest request) {
        var bank = bankRepository.findById(request.getBankId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank not found"));
        // A wallet provider always makes a wallet, and only a wallet provider can.
        AccountType type = bank.isWallet() ? AccountType.WALLET : request.getAccountType();
        if (type == AccountType.WALLET && !bank.isWallet()) {
            throw new IllegalArgumentException("Pick a wallet provider for a wallet");
        }
        Account account = Account.builder()
                .user(currentUserService.getCurrentUser())
                .bank(bank)
                .nickname(request.getNickname())
                .accountNumberMasked(request.getAccountNumberMasked())
                .accountType(type)
                .currency(request.getCurrency())
                .status("ACTIVE")
                .build();
        return accountMapper.toResponse(accountRepository.save(account));
    }

    /** Edits one of the current user's own accounts. */
    @Audited("account.update")
    @Transactional
    @Override
    public AccountResponse update(Long id, UpdateAccountRequest request) {
        Long userId = currentUserService.getCurrentUserId();
        Account account = accountRepository.findWithBankByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        var bank = bankRepository.findById(request.getBankId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank not found"));
        AccountType type = bank.isWallet() ? AccountType.WALLET : request.getAccountType();
        if (type == AccountType.WALLET && !bank.isWallet()) {
            throw new IllegalArgumentException("Pick a wallet provider for a wallet");
        }
        account.setBank(bank);
        account.setNickname(request.getNickname());
        account.setAccountNumberMasked(request.getAccountNumberMasked());
        account.setAccountType(type);
        account.setCurrency(request.getCurrency());
        if (request.getStatus() != null) account.setStatus(status(request.getStatus()));
        return accountMapper.toResponse(accountRepository.save(account));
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
    public List<AccountResponse> getAllForCurrentUser() {
        return accountRepository.findByUserId(currentUserService.getCurrentUserId()).stream()
                .map(accountMapper::toResponse)
                .toList();
    }
}
