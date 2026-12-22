package com.miser.moneyTracker.dto.response;

import lombok.Builder;

@Builder
public record UpiHandle(
        long id,
        String handle,
        String app) {
}
