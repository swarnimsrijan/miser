package com.miser.moneyTracker.mapper;

import com.miser.moneyTracker.dto.response.BankResponse;
import com.miser.moneyTracker.model.entity.Bank;

import org.springframework.stereotype.Component;

/** Maps a {@link Bank} entity onto its API response. */
@Component
public class BankMapper {

    public BankResponse toResponse(Bank bank) {
        return BankResponse.builder()
                .id(bank.getId())
                .name(bank.getName())
                .logo(bank.getLogo())
                .country(bank.getCountry())
                .kind(bank.getKind())
                .wallet(bank.isWallet())
                .build();
    }
}
