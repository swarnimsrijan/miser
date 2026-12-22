package com.miser.moneyTracker.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/** A bank or wallet provider the user can add accounts and cards for. */
@Builder
@Schema(name = "Bank")
public record BankResponse(
        Long id,
        String name,
        String logo,
        String country,
        /** BANK, or WALLET for wallet providers. */
        String kind,
        boolean wallet) {
}
