package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.validation.Required;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.YearMonth;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OneOff {
    @Required private YearMonth month;
    /** Positive = extra expense (e.g. a trip), negative = extra income (e.g. a bonus). */
    @Required private BigDecimal amount;
    @Size(max = 100) private String label;
}
