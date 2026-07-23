package com.sendistudio.base.app.utils;

import java.util.Locale;

public final class TextUtil {

    private TextUtil() {
    }

    public static String normalizeIdentity(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    public static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public static String escapeCsv(String value) {
        String safe = value == null ? "" : value;
        return '"' + safe.replace("\"", "\"\"") + '"';
    }
}
