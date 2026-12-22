package com.miser.moneyTracker.dto.response;

import lombok.Builder;

@Builder
public record PayeeRulePreview(
        String pattern,
        int matchingTransactions) {
}
