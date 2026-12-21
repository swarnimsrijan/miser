package com.miser.moneyTracker.transaction;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateTransactionCategoryRequest {
    @NotNull private Long categoryId;
    private Long subCategoryId;
    /** Brand behind the payee, e.g. "Zomato"; blank clears it. Null leaves it unchanged. */
    @Size(max = 60) private String brand;
}
