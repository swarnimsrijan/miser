package com.miser.moneyTracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCreditCardRequest {
    @NotNull private Long bankId;
    @NotBlank private String cardName;
    private String maskedNumber;
    private BigDecimal creditLimit;
    private Integer billingDate;
    private Integer dueDate;
    @NotBlank private String currency;
}
