package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.validation.Required;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributionRequest {
    /** Negative to withdraw. */
    @Required private BigDecimal amount;
    @Size(max = 255) private String note;
}
