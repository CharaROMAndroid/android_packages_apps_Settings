/*
 * Copyright (C) 2018 The Android Open Source Project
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
package com.android.settings.connecteddevice;

import android.content.Context;
import android.os.Bundle;

import com.android.settings.SettingsActivity;

import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

/** Compatibility entry point for shortcuts and apps targeting the former dedicated page. */
@SearchIndexable(forTarget = SearchIndexable.ALL & ~SearchIndexable.ARC)
public class BluetoothDashboardFragment extends ConnectedDeviceDashboardFragment {

    @Override
    public void onAttach(Context context) {
        // Keep old fragment deep links focused on Bluetooth without losing a requested setting.
        Bundle arguments = getArguments();
        if (arguments == null) {
            arguments = new Bundle();
            setArguments(arguments);
        }
        if (!arguments.containsKey(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY)
                && (getActivity() == null || getActivity().getIntent() == null
                        || !getActivity().getIntent().hasExtra(
                                SettingsActivity.EXTRA_FRAGMENT_ARG_KEY))) {
            arguments.putString(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY, "bluetooth_category");
        }
        super.onAttach(context);
    }

    // Index the merged Connected devices page only.
    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider() {
                @Override
                protected boolean isPageSearchEnabled(Context context) {
                    return false;
                }
            };
}
