package com.miser.moneyTracker.account;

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
public class AccountService {

    private final AccountRepository accountRepository;
    private final BankRepository bankRepository;
    private final CurrentUserService currentUserService;

    @Transactional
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
        return AccountResponse.from(accountRepository.save(account));
    }

    /** Edits one of the current user's own accounts. */
    @Transactional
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
        return AccountResponse.from(accountRepository.save(account));
    }

    private static String status(String value) {
        String status = value.trim().toUpperCase(Locale.ENGLISH);
        if (!status.equals("ACTIVE") && !status.equals("CLOSED")) {
            throw new IllegalArgumentException("Status must be ACTIVE or CLOSED");
        }
        return status;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllForCurrentUser() {
        return accountRepository.findByUserId(currentUserService.getCurrentUserId()).stream()
                .map(AccountResponse::from)
                .toList();
    }
}
