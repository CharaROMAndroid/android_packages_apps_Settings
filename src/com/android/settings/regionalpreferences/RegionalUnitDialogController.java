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

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settings.overlay.FeatureFactory;

import java.util.Locale;

/** Shared list dialog for regional unit preferences. */
public abstract class RegionalUnitDialogController extends BasePreferenceController
        implements Preference.OnPreferenceChangeListener {
    public RegionalUnitDialogController(
            @NonNull Context context, @NonNull String preferenceKey) {
        super(context, preferenceKey);
    }

    /**
     * @return {@link AvailabilityStatus} for the Setting. This status is used to determine if the
     * Setting should be shown or disabled in Settings. Further, it can be used to produce
     * appropriate error / warning Slice in the case of unavailability.
     * </p>
     * The status is used for the convenience methods: {@link #isAvailable()}, {@link
     * #isSupported()}
     * </p>
     * The inherited class doesn't need to check work profile if android:forWork="true" is set in
     * preference xml.
     */
    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        ListPreference preference = screen.findPreference(getPreferenceKey());
        preference.setPersistent(false);
        preference.setOnPreferenceChangeListener(this);
        updateState(preference);
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        if (preference instanceof ListPreference) {
            ListPreference list = (ListPreference) preference;
            String[] values = mContext.getResources().getStringArray(getValuesResource());
            CharSequence[] entries = new CharSequence[values.length];
            for (int i = 0; i < values.length; i++) {
                entries[i] = getUnitLabel(values[i]);
            }
            list.setEntries(entries);
            list.setEntryValues(values);
            list.setValue(RegionalPreferencesDataUtils.getDefaultUnicodeExtensionData(
                    mContext, getExtensionType()));
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (!(newValue instanceof String)) {
            return false;
        }
        String value = (String) newValue;
        boolean supported = false;
        for (String option : mContext.getResources().getStringArray(getValuesResource())) {
            supported |= option.equals(value);
        }
        if (!supported) {
            return false;
        }
        RegionalPreferencesDataUtils.savePreference(mContext, getExtensionType(),
                RegionalPreferencesDataUtils.DEFAULT_VALUE.equals(value) ? null : value);
        FeatureFactory.getFeatureFactory().getMetricsFeatureProvider().action(
                mContext, getMetricsAction());
        updateState(preference);
        return true;
    }

    @Override
    @NonNull
    public CharSequence getSummary() {
        return getUnitLabel(RegionalPreferencesDataUtils.getDefaultUnicodeExtensionData(
                mContext, getExtensionType()));
    }

    protected abstract int getValuesResource();

    protected abstract String getExtensionType();

    protected abstract int getMetricsAction();

    protected abstract String getDefaultUnit(Locale locale);

    protected abstract String getValueLabel(String value);

    private String getUnitLabel(String value) {
        if (RegionalPreferencesDataUtils.DEFAULT_VALUE.equals(value) || value.isEmpty()) {
            // Remove only this preference override, retaining the selected region (including rg).
            Locale regionLocale = new Locale.Builder()
                    .setLocale(Locale.getDefault(Locale.Category.FORMAT))
                    .setUnicodeLocaleKeyword(getExtensionType(), null)
                    .build();
            String defaultUnit = getDefaultUnit(regionLocale);
            return mContext.getString(R.string.regional_preference_default_with_value,
                    mContext.getString(R.string.default_string_of_regional_preference),
                    getValueLabel(defaultUnit));
        }
        return getValueLabel(value);
    }
}
