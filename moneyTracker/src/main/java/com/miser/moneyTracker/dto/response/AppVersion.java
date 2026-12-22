package com.miser.moneyTracker.dto.response;

import lombok.Builder;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Dotted numeric versions ("1.4.2"); missing parts count as 0, suffixes like "+7" or "-beta" are ignored. */
@Builder
public record AppVersion(List<Integer> parts) implements Comparable<AppVersion> {

    private static final Pattern PATTERN = Pattern.compile("^\\d{1,6}(\\.\\d{1,6}){0,3}");

    /** @return the version, or null when {@code raw} is null or doesn't start with a version number */
    public static AppVersion parse(String raw) {
        if (raw == null) return null;
        Matcher match = PATTERN.matcher(trim(raw));
        if (!match.find()) return null;
        return new AppVersion(Arrays.stream(match.group().split("\\.")).map(Integer::parseInt).toList());
    }

    /** Same characters as Kotlin's {@code String.trim()}: Unicode whitespace and space separators. */
    private static String trim(String raw) {
        int start = 0;
        int end = raw.length();
        while (start < end && isBlankChar(raw.charAt(start))) start++;
        while (end > start && isBlankChar(raw.charAt(end - 1))) end--;
        return raw.substring(start, end);
    }

    private static boolean isBlankChar(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c);
    }

    @Override
    public int compareTo(AppVersion other) {
        for (int i = 0; i < Math.max(parts.size(), other.parts.size()); i++) {
            int c = Integer.compare(part(i), other.part(i));
            if (c != 0) return c;
        }
        return 0;
    }

    private int part(int index) {
        return index < parts.size() ? parts.get(index) : 0;
    }

    @Override
    public String toString() {
        return parts.stream().map(String::valueOf).collect(Collectors.joining("."));
    }
}
