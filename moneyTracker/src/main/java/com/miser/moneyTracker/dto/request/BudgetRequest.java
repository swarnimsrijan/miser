package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.validation.Required;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
/* Jackson must use the no-args constructor so omitted fields keep their defaults. */
@NoArgsConstructor(onConstructor_ = @JsonCreator)
@AllArgsConstructor
public class BudgetRequest {
    @DecimalMin("0.01") @Required private BigDecimal monthlyLimit;
    @Builder.Default @Min(1) @Max(100) private int alertThresholdPercent = 80;
}
