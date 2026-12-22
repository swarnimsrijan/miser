package com.miser.moneyTracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpiIdRequest {
    /** The VPA, e.g. name@okhdfcbank. */
    @NotBlank
    @Size(max = 100)
    @Pattern(regexp = "^[A-Za-z0-9._-]{2,64}@[A-Za-z0-9.-]{2,32}$", message = "Looks like name@bank")
    private String handle;
    /** Google Pay, PhonePe, Paytm, BHIM, CRED, slice, ... */
    @Size(max = 40) private String app;
    /** Exactly one of these: what the UPI ID pays from. */
    private Long accountId;
    private Long creditCardId;
}
