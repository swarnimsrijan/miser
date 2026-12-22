package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record TimelineBucket(
        LocalDate from,
        LocalDate to,
        BigDecimal spent,
        BigDecimal income) {
}
