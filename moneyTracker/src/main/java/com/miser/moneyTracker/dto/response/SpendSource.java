package com.miser.moneyTracker.dto.response;

import com.miser.moneyTracker.model.enums.SourceKind;
import com.miser.moneyTracker.model.enums.SourceType;

import lombok.Builder;

import java.math.BigDecimal;

/** A bank account or credit card. {@code key} is "ACCOUNT-3" / "CARD-7". */
@Builder
public record SpendSource(
        String key,
        SourceType type,
        SourceKind kind,
        long id,
        String name,
        String bank,
        String masked,
        BigDecimal spent,
        BigDecimal received,
        long transactionCount) {
}
