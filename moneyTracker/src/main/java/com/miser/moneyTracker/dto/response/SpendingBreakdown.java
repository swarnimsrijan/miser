package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Spending in a period, sliced every way the home screen shows it. Transfers between own accounts are left out. */
@Builder
public record SpendingBreakdown(
        LocalDate from,
        LocalDate to,
        BigDecimal totalSpent,
        List<SpendSource> sources,
        List<MethodSpend> methods,
        List<UpiSourceSpend> upi,
        List<CategoryBreakdown> categories) {
}
