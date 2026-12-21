package com.miser.moneyTracker.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Every editable field of an account; what you send is what it becomes. */
@Data
public class UpdateAccountRequest {
    @NotNull private Long bankId;
    private String nickname;
    private String accountNumberMasked;
    @NotNull private AccountType accountType;
    @NotBlank private String currency;
    /** ACTIVE or CLOSED. Closing keeps the statements and transactions. */
    private String status;
}
