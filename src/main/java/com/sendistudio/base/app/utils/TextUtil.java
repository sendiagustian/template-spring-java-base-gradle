package com.sendistudio.base.app.utils;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

public final class TextUtil {

    private TextUtil() {
    }

    public static String normalizeIdentity(@Nullable String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    public static @Nullable String blankToNull(@Nullable String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public static String escapeCsv(@Nullable String value) {
        String safe = value == null ? "" : value;
        return '"' + safe.replace("\"", "\"\"") + '"';
    }

    /** camelCase to snake_case, e.g. {@code unitPrice} to {@code unit_price}; other characters are kept. */
    public static String toSnakeCase(String value) {
        return value.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }
}
