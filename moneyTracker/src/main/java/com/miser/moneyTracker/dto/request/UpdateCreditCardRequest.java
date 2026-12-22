package com.miser.moneyTracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Every editable field of a card; what you send is what it becomes. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCreditCardRequest {
    @NotNull private Long bankId;
    @NotBlank private String cardName;
    private String maskedNumber;
    private BigDecimal creditLimit;
    private Integer billingDate;
    private Integer dueDate;
    @NotBlank private String currency;
    /** ACTIVE or CLOSED. Closing keeps the statements and transactions. */
    private String status;
}
