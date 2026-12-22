package com.miser.moneyTracker.dto.response;

import lombok.Builder;

/** App store pages; null when not configured. */
@Builder
public record StoreLinks(String android, String ios) {
}
