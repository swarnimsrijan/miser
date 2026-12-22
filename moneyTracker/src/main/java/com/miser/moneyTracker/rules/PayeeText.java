package com.miser.moneyTracker.rules;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Normalized payee text: lower-case letters and digits, single spaces.
 * Mirrored in SQL by {@code PayeeRuleRepositoryImpl.NORMALIZED_SQL}.
 */
public final class PayeeText {

    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    private PayeeText() {
    }

    public static String normalize(String text) {
        return NON_ALNUM.matcher((text == null ? "" : text).toLowerCase(Locale.ENGLISH)).replaceAll(" ").trim();
    }

    /** True when {@code pattern} (normalized) starts at a word inside {@code normalizedText}. */
    public static boolean matches(String normalizedText, String pattern) {
        return !pattern.isEmpty() && (" " + normalizedText + " ").contains(" " + pattern);
    }

    /** Names longer than {@code pattern} that contain it at a word start ("swiggy instamart" for "swiggy"). */
    public static List<String> moreSpecific(String pattern, Collection<String> names) {
        return names.stream()
                .filter(name -> name.length() > pattern.length() && matches(name, pattern))
                .distinct()
                .toList();
    }
}
