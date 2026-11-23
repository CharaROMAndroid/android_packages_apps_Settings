/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.localepicker;

import java.text.Normalizer;
import java.util.Locale;

/** Display-only helpers. Never use decorated labels as locale identifiers. */
public final class RegionPickerDisplayUtils {
    private RegionPickerDisplayUtils() {}

    public static String withFlag(String country, String label) {
        if (country.length() != 2
                || country.charAt(0) < 'A' || country.charAt(0) > 'Z'
                || country.charAt(1) < 'A' || country.charAt(1) > 'Z') {
            return label;
        }
        return new StringBuilder()
                .appendCodePoint(0x1F1E6 + country.charAt(0) - 'A')
                .appendCodePoint(0x1F1E6 + country.charAt(1) - 'A')
                .append(' ').append(label).toString();
    }

    public static boolean matches(String label, String query) {
        return normalize(label).contains(normalize(query).trim());
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
