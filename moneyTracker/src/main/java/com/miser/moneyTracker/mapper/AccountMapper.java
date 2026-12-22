package com.miser.moneyTracker.mapper;

import com.miser.moneyTracker.dto.response.AccountResponse;
import com.miser.moneyTracker.model.entity.Account;

import org.springframework.stereotype.Component;

/** Maps a {@link Account} entity onto its API response. */
@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .bankId(account.getBank().getId())
                .bankName(account.getBank().getName())
                .bankKind(account.getBank().getKind())
                .nickname(account.getNickname())
                .accountNumberMasked(account.getAccountNumberMasked())
                .accountType(account.getAccountType())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
