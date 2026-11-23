/*
 * Copyright (C) 2024 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.regionalpreferences;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.icu.util.LocaleData;
import android.icu.util.ULocale;

import com.android.settings.R;

import java.util.Locale;

/** Controls the regional preference list dialog without changing its stored values. */
public class MeasurementSystemController extends RegionalUnitDialogController {
    public MeasurementSystemController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    protected int getValuesResource() {
        return R.array.measurement_system;
    }

    @Override
    protected String getExtensionType() {
        return ExtensionTypes.MEASUREMENT_SYSTEM;
    }

    @Override
    protected int getMetricsAction() {
        return SettingsEnums.ACTION_SET_MEASUREMENT_SYSTEM;
    }

    @Override
    protected String getDefaultUnit(Locale locale) {
        return getRegionMeasurementSystem(locale);
    }

    @Override
    protected String getValueLabel(String value) {
        return getMeasurementLabel(value);
    }

    private static String getRegionMeasurementSystem(Locale locale) {
        LocaleData.MeasurementSystem system =
                LocaleData.getMeasurementSystem(ULocale.forLocale(locale));
        if (system == LocaleData.MeasurementSystem.US) {
            return RegionalPreferencesDataUtils.MEASUREMENT_SYSTEM_US;
        }
        if (system == LocaleData.MeasurementSystem.UK) {
            return RegionalPreferencesDataUtils.MEASUREMENT_SYSTEM_UK;
        }
        return RegionalPreferencesDataUtils.MEASUREMENT_SYSTEM_METRIC;
    }

    private String getMeasurementLabel(String value) {
        if (RegionalPreferencesDataUtils.MEASUREMENT_SYSTEM_US.equals(value)) {
            return mContext.getString(R.string.regional_measurement_us_customary);
        }
        if (RegionalPreferencesDataUtils.MEASUREMENT_SYSTEM_UK.equals(value)) {
            return mContext.getString(R.string.regional_measurement_uk_imperial);
        }
        return RegionalPreferencesDataUtils.measurementSystemConverter(mContext, value);
    }
}
