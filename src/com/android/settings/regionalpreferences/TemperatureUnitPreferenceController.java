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

import androidx.core.text.util.LocalePreferences;

import com.android.settings.R;

import java.util.Locale;

/** Controls the regional preference list dialog without changing its stored values. */
public class TemperatureUnitPreferenceController extends RegionalUnitDialogController {
    public TemperatureUnitPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    protected int getValuesResource() {
        return R.array.temperature_units;
    }

    @Override
    protected String getExtensionType() {
        return ExtensionTypes.TEMPERATURE_UNIT;
    }

    @Override
    protected int getMetricsAction() {
        return SettingsEnums.ACTION_SET_TEMPERATURE_UNIT;
    }

    @Override
    protected String getDefaultUnit(Locale locale) {
        return LocalePreferences.getTemperatureUnit(locale, true);
    }

    @Override
    protected String getValueLabel(String value) {
        return RegionalPreferencesDataUtils.temperatureUnitsConverter(mContext, value);
    }
}
