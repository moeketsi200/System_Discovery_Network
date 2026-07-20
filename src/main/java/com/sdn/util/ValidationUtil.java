package com.sdn.util;

import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern URL_PATTERN = Pattern.compile("^https?://[\\w-]+(\\.[\\w-]+)+(:\\d+)?(/.*)?$");

    public static boolean isValidUrl(String url) {
        if (url == null) return false;
        return URL_PATTERN.matcher(url).matches();
    }

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty.");
        }
    }
}
