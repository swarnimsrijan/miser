package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.validation.Required;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
/* Jackson must use the no-args constructor so omitted fields keep their defaults. */
@NoArgsConstructor(onConstructor_ = @JsonCreator)
@AllArgsConstructor
public class CreateGoalRequest {
    @NotBlank @Size(max = 255) private String name;
    @DecimalMin("0.01") @Required private BigDecimal targetAmount;
    private LocalDate targetDate;
    @Builder.Default @DecimalMin("0") @Required private BigDecimal savedAmount = BigDecimal.ZERO;
    /** 1 = highest. Savings are allocated to goals in priority order. */
    @Builder.Default @Min(1) @Max(5) private int priority = 3;
}
