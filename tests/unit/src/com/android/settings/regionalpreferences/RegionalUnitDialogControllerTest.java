/*
 * Copyright (C) 2026 The Android Open Source Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.regionalpreferences;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;

import androidx.preference.ListPreference;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;

import java.util.Locale;

public class RegionalUnitDialogControllerTest {
    private Context mContext;

    @Before
    public void setUp() {
        mContext = ApplicationProvider.getApplicationContext();
    }

    @Test
    public void temperature_defaultsFollowRegion() {
        TemperatureUnitPreferenceController controller =
                new TemperatureUnitPreferenceController(mContext, "temperature");
        assertEquals("fahrenhe", controller.getDefaultUnit(Locale.US));
        assertEquals("celsius", controller.getDefaultUnit(Locale.UK));
    }

    @Test
    public void measurement_defaultsFollowRegion() {
        MeasurementSystemController controller =
                new MeasurementSystemController(mContext, "measurement");
        assertEquals("ussystem", controller.getDefaultUnit(Locale.US));
        assertEquals("uksystem", controller.getDefaultUnit(Locale.UK));
        assertEquals("metric", controller.getDefaultUnit(Locale.FRANCE));
    }

    @Test
    public void firstDay_defaultsFollowRegion() {
        FirstDayOfWeekPreferenceController controller =
                new FirstDayOfWeekPreferenceController(mContext, "week");
        assertEquals("sun", controller.getDefaultUnit(Locale.US));
        assertEquals("mon", controller.getDefaultUnit(Locale.UK));
    }

    @Test
    public void invalidTemperature_isRejectedWithoutSaving() {
        TemperatureUnitPreferenceController controller =
                new TemperatureUnitPreferenceController(mContext, "temperature");
        assertFalse(controller.onPreferenceChange(new ListPreference(mContext), "kelvin"));
        assertFalse(controller.onPreferenceChange(new ListPreference(mContext), null));
    }
}
