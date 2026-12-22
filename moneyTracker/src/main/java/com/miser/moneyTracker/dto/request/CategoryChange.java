package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.validation.Required;

import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryChange {
    private Long categoryId;
    /** e.g. -30 to cut a category by 30%. */
    @DecimalMin("-100") @Required private BigDecimal changePercent;
}
