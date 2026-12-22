package com.miser.moneyTracker.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayeeRuleRequest {
    @NotNull private Long transactionId;
    @NotNull private Long categoryId;
    private Long subCategoryId;
    @Size(max = 60) private String brand;
    /** Text to match; defaults to the transaction's payee. */
    @Size(max = 120) private String pattern;
}
