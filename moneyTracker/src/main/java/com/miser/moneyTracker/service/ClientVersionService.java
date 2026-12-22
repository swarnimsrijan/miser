package com.miser.moneyTracker.service;

import com.miser.moneyTracker.dto.response.AppVersion;
import com.miser.moneyTracker.dto.response.ClientConfig;

/** Which app versions the server still supports. */
public interface ClientVersionService {

    /** The oldest app version allowed to call the API. */
    AppVersion getMinimum();

    /** The newest released app version, or null when not configured. */
    AppVersion getLatest();

    /** Public: minimum supported and latest app versions plus store links. */
    ClientConfig config();

    /** Clients that don't send a version (web, scripts) are never blocked. */
    boolean isTooOld(String reported);
}
