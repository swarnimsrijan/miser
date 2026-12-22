package com.miser.moneyTracker.util;

/**
 * Trimming with Kotlin's notion of whitespace ({@link Character#isWhitespace}
 * or {@link Character#isSpaceChar}), so text is cleaned the same way it was
 * before the Kotlin services moved to Java.
 */
public final class TextUtils {

    private TextUtils() {
    }

    public static boolean isWhitespace(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c);
    }

    /** {@code text} without leading and trailing whitespace. */
    public static String trim(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && isWhitespace(text.charAt(start))) start++;
        while (end > start && isWhitespace(text.charAt(end - 1))) end--;
        return text.substring(start, end);
    }

    /** The trimmed text, or null when it is null or only whitespace. */
    public static String trimToNull(String text) {
        if (text == null) return null;
        String trimmed = trim(text);
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** True when {@code text} (not null) is empty or only whitespace. */
    public static boolean isBlank(String text) {
        return trim(text).isEmpty();
    }

    /** True when {@code text} is null or only whitespace. */
    public static boolean isNullOrBlank(String text) {
        return text == null || trim(text).isEmpty();
    }

    /** The first {@code n} characters of {@code text} (all of it when shorter). */
    public static String take(String text, int n) {
        return text.length() <= n ? text : text.substring(0, n);
    }
}
