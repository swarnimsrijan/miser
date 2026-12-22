package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.validation.Required;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
/* Jackson must use the no-args constructor so omitted fields keep their defaults. */
@NoArgsConstructor(onConstructor_ = @JsonCreator)
@AllArgsConstructor
public class WhatIfRequest {
    @Builder.Default @Min(1) @Max(60) private int months = 12;
    @Builder.Default @DecimalMin("-100") @Required private BigDecimal incomeChangePercent = BigDecimal.ZERO;
    @Builder.Default @Required private BigDecimal extraMonthlyIncome = BigDecimal.ZERO;
    @Builder.Default @Valid @Required private List<CategoryChange> categoryChanges = List.of();
    @Builder.Default @Valid @Required private List<OneOff> oneOffs = List.of();
}
