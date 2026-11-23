/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.localepicker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RegionPickerDisplayUtilsTest {
    @Test
    public void withFlag_validCountry_prependsRegionalIndicators() {
        assertEquals("🇺🇸 United States",
                RegionPickerDisplayUtils.withFlag("US", "United States"));
        assertEquals("🇬🇧 United Kingdom",
                RegionPickerDisplayUtils.withFlag("GB", "United Kingdom"));
    }

    @Test
    public void withFlag_invalidOrNumericRegion_keepsLabel() {
        for (String region : new String[] {"", "419", "001", "U", "USA", "us", "U1", "ÅB"}) {
            assertEquals("Region", RegionPickerDisplayUtils.withFlag(region, "Region"));
        }
    }

    @Test
    public void matches_ignoresCaseAndCombiningDiacritics() {
        assertTrue(RegionPickerDisplayUtils.matches("Côte d’Ivoire", "COTE"));
        assertTrue(RegionPickerDisplayUtils.matches("Réunion", "reun"));
        assertTrue(RegionPickerDisplayUtils.matches("Re\u0301union", "RÉUN"));
        assertTrue(RegionPickerDisplayUtils.matches("United States", " states "));
        assertTrue(RegionPickerDisplayUtils.matches("日本", "日本"));
        assertTrue(RegionPickerDisplayUtils.matches("Region", ""));
        assertFalse(RegionPickerDisplayUtils.matches("Canada", "Japan"));
    }
}
