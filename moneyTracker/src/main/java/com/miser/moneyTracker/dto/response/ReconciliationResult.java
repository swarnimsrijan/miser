package com.miser.moneyTracker.dto.response;

import lombok.Builder;

@Builder
public record ReconciliationResult(
        int linkedPairs) {
}
