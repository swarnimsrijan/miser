package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.AppVersion;
import com.miser.moneyTracker.dto.response.ClientConfig;
import com.miser.moneyTracker.dto.response.StoreLinks;
import com.miser.moneyTracker.service.ClientVersionService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ClientVersionServiceImpl implements ClientVersionService {

    private final AppVersion minimum;
    private final AppVersion latest;
    private final String androidUrl;
    private final String iosUrl;

    public ClientVersionServiceImpl(
            @Value("${app.client.min-version:0.0.0}") String minVersion,
            @Value("${app.client.latest-version:}") String latestVersion,
            @Value("${app.client.android-store-url:}") String androidUrl,
            @Value("${app.client.ios-store-url:}") String iosUrl) {
        this.androidUrl = androidUrl;
        this.iosUrl = iosUrl;
        this.minimum = AppVersion.parse(minVersion);
        if (minimum == null) throw new IllegalStateException("app.client.min-version must look like 1.2.3");
        this.latest = AppVersion.parse(latestVersion);
    }

    @Override
    public AppVersion getMinimum() {
        return minimum;
    }

    @Override
    public AppVersion getLatest() {
        return latest;
    }

    @Override
    public ClientConfig config() {
        return ClientConfig.builder()
                .minSupportedVersion(minimum.toString())
                .latestVersion(latest != null ? latest.toString() : null)
                .storeUrls(StoreLinks.builder()
                        .android(blankToNull(androidUrl))
                        .ios(blankToNull(iosUrl))
                        .build())
                .build();
    }

    @Override
    public boolean isTooOld(String reported) {
        AppVersion version = AppVersion.parse(reported);
        return version != null && version.compareTo(minimum) < 0;
    }

    private static String blankToNull(String value) {
        return value.isBlank() ? null : value;
    }
}
