package com.miser.moneyTracker.dto.request;

import com.miser.moneyTracker.model.enums.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Every editable field of an account; what you send is what it becomes. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountRequest {
    @NotNull private Long bankId;
    private String nickname;
    private String accountNumberMasked;
    @NotNull private AccountType accountType;
    @NotBlank private String currency;
    /** ACTIVE or CLOSED. Closing keeps the statements and transactions. */
    private String status;
}
