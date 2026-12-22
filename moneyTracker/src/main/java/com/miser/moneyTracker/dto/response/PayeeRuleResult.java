package com.miser.moneyTracker.dto.response;

import lombok.Builder;

@Builder
public record PayeeRuleResult(
        PayeeRuleResponse rule,
        int updatedTransactions) {
}
