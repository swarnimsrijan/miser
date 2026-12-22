package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.model.enums.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {
    @NotNull private Long bankId;
    private String nickname;
    private String accountNumberMasked;
    @NotNull private AccountType accountType;
    @NotBlank private String currency;
}
