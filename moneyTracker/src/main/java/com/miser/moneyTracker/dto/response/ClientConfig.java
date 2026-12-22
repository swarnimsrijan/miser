package com.miser.moneyTracker.dto.response;

import lombok.Builder;

/** Public client configuration: lets old app builds know they must update. */
@Builder
public record ClientConfig(
        String minSupportedVersion,
        String latestVersion,
        StoreLinks storeUrls) {
}
