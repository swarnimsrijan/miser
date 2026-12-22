package com.miser.moneyTracker.dto.response;

import lombok.Builder;

/** A fact a suggestion is based on, shown to the user so they can check it. */
@Builder
public record Evidence(String label, String value) {
}
