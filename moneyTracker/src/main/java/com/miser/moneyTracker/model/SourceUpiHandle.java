package com.miser.moneyTracker.model;

import com.miser.moneyTracker.dto.response.UpiHandle;

import lombok.Builder;

/** A UPI ID with the key of the account or card it pays from. */
@Builder
public record SourceUpiHandle(
        String sourceKey,
        UpiHandle handle) {
}
