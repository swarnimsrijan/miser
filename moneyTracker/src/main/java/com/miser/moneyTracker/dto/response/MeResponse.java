package com.miser.moneyTracker.dto.response;

import lombok.Builder;

/** The signed-in user's profile. */
@Builder
public record MeResponse(Long id, String email, String name) {
}
