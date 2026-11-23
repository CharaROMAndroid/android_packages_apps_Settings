/*
 * Copyright (C) 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the
 * License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 */
package com.android.settings.display;

import android.content.Context;

import androidx.preference.ListPreference;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/** Overview of the existing minimum and peak refresh rate controls. */
public class RefreshRatePreferenceController extends BasePreferenceController {
    private final PeakRefreshRateListPreferenceController mPeak;
    private final MinRefreshRatePreferenceController mMin;

    public RefreshRatePreferenceController(Context context, String key) {
        super(context, key);
        mPeak = new PeakRefreshRateListPreferenceController(context, "max_refresh_rate");
        mMin = new MinRefreshRatePreferenceController(context);
    }

    @Override
    public int getAvailabilityStatus() {
        return mPeak.isAvailable() || mMin.isAvailable() ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public CharSequence getSummary() {
        // Use the original controllers to resolve defaults, Infinity and supported mode labels.
        // These detached preferences are never displayed or used to write settings.
        PreferenceScreen screen = new PreferenceManager(mContext).createPreferenceScreen(mContext);
        CharSequence peak = readSummary(screen, mPeak);
        CharSequence min = readSummary(screen, mMin);
        if (peak != null && min != null) {
            return mContext.getString(R.string.refresh_rate_range_summary, min, peak);
        }
        return peak != null ? peak : min;
    }

    private CharSequence readSummary(PreferenceScreen screen, BasePreferenceController controller) {
        if (!controller.isAvailable()) {
            return null;
        }
        ListPreference preference = new ListPreference(mContext);
        preference.setKey(controller.getPreferenceKey());
        preference.setPersistent(false);
        screen.addPreference(preference);
        controller.displayPreference(screen);
        if (preference.getEntries() == null || preference.getEntries().length == 0) {
            return null;
        }
        controller.updateState(preference);
        return preference.getSummary();
    }
}
