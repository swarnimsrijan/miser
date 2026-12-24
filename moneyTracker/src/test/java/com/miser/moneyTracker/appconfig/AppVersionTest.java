package com.miser.moneyTracker.appconfig;

import com.miser.moneyTracker.dto.response.AppVersion;
import com.miser.moneyTracker.dto.response.ClientConfig;
import com.miser.moneyTracker.dto.response.StoreLinks;
import com.miser.moneyTracker.service.impl.ClientVersionServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppVersionTest {

    private static AppVersion v(String s) {
        return Objects.requireNonNull(AppVersion.parse(s));
    }

    @Test
    @DisplayName("compares numerically with missing parts as zero")
    void comparesNumericallyWithMissingPartsAsZero() {
        assertTrue(v("1.10.0").compareTo(v("1.9.9")) > 0);
        assertEquals(0, v("1.2").compareTo(v("1.2.0")));
        assertTrue(v("2").compareTo(v("1.99.99")) > 0);
    }

    @Test
    @DisplayName("ignores build and pre-release suffixes, rejects garbage")
    void ignoresBuildAndPreReleaseSuffixesRejectsGarbage() {
        assertEquals("1.4.2", v("1.4.2+17").toString());
        assertEquals("1.4.2", v("1.4.2-beta").toString());
        assertNull(AppVersion.parse("latest"));
        assertNull(AppVersion.parse(""));
        assertNull(AppVersion.parse(null));
    }

    @Test
    @DisplayName("policy only blocks clients that report an older version")
    void policyOnlyBlocksClientsThatReportAnOlderVersion() {
        ClientVersionServiceImpl policy = new ClientVersionServiceImpl("1.3.0", "1.5.0", "https://play", "");
        assertTrue(policy.isTooOld("1.2.9"));
        assertFalse(policy.isTooOld("1.3.0"));
        assertFalse(policy.isTooOld("1.3.0+1"));
        assertFalse(policy.isTooOld(null), "web/scripts send no version");
        assertFalse(policy.isTooOld("garbage"));
        assertEquals(new ClientConfig("1.3.0", "1.5.0", new StoreLinks("https://play", null)), policy.config());
        assertThrows(IllegalStateException.class, () -> new ClientVersionServiceImpl("x", "", "", ""));
    }
}
