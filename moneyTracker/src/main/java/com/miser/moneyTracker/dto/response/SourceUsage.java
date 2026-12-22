package com.miser.moneyTracker.dto.response;

import lombok.Builder;

/** What deleting an account or card would take with it, so the user can confirm knowingly. */
@Builder
public record SourceUsage(
        long statements,
        long transactions,
        long upiIds) {
}
