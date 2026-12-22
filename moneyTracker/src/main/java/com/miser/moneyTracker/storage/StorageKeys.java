package com.miser.moneyTracker.storage;

import java.util.UUID;
import java.util.regex.Pattern;

/** Builds storage keys, shaped "&lt;userId&gt;/&lt;uuid&gt;-&lt;safe file name&gt;". */
public final class StorageKeys {

    private static final Pattern UNSAFE = Pattern.compile("[^A-Za-z0-9._-]");

    private StorageKeys() {
    }

    public static String storageKey(long userId, String filename) {
        String safeName = UNSAFE.matcher(filename != null ? filename : "statement").replaceAll("_");
        if (safeName.length() > 100) safeName = safeName.substring(safeName.length() - 100);
        return userId + "/" + UUID.randomUUID() + "-" + safeName;
    }
}
