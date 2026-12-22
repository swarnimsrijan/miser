package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record MonthSourceSpend(
        String month,
        BigDecimal spent,
        List<SourceMonthSpend> sources) {
}
