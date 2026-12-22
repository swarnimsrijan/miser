package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UpiIdResponse(
        long id,
        String handle,
        String app,
        Long accountId,
        Long creditCardId,
        /** "ACCOUNT-3" / "CARD-7", matching the home breakdown's source keys. */
        String sourceKey,
        LocalDateTime createdAt) {
}
