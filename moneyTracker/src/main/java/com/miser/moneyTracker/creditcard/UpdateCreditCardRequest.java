package com.miser.moneyTracker.creditcard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/** Every editable field of a card; what you send is what it becomes. */
@Data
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
