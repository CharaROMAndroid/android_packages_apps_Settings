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
package com.android.settings.network.telephony;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;

import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;

import android.telephony.SubscriptionInfo;
import android.telephony.TelephonyManager;
import androidx.fragment.app.Fragment;
import com.android.settings.network.CellularSecurityPreferenceController;
import com.android.settings.network.SubscriptionUtil;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;
import com.android.settingslib.search.SearchIndexableRaw;
import java.util.ArrayList;
import java.util.List;

/**
 * Cellular Security features (insecure network notifications, network security controls, etc)
 */
// LINT.IfChange
@SearchIndexable
public class CellularSecuritySettingsFragment extends DashboardFragment {

    private static final String TAG = "CellularSecuritySettingsFragment";

    public static final String KEY_CELLULAR_SECURITY_PREFERENCE = "cellular_security";
    private AdaptiveNetworkPreferenceController mAdaptiveNetworkPreferenceController;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mAdaptiveNetworkPreferenceController = new AdaptiveNetworkPreferenceController(context);
        use(Enable2gToggleListController.class).init(this);
    }

    @Override
    public void onCreatePreferences(@NonNull Bundle savedInstanceState, @NonNull String rootKey) {
        super.onCreatePreferences(savedInstanceState, rootKey);
        mAdaptiveNetworkPreferenceController.addToScreen(getPreferenceScreen());
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.CELLULAR_SECURITY_SETTINGS;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.cellular_security;
    }

    public static final BaseSearchIndexProvider
            SEARCH_INDEX_DATA_PROVIDER = new BaseSearchIndexProvider(
                    R.xml.cellular_security) {
                @Override
                protected boolean isPageSearchEnabled(Context context) {
                    return new CellularSecurityPreferenceController(
                            context, KEY_CELLULAR_SECURITY_PREFERENCE).isAvailable();
                }

                @Override
                public List<String> getNonIndexableKeys(Context context) {
                    List<String> keys = super.getNonIndexableKeys(context);
                    // Dynamic SIM rows do not exist while indexing the static hierarchy.
                    if (isPageSearchEnabled(context)
                            && !getRawDataToIndex(context, true).isEmpty()) {
                        keys.remove("network_generations");
                    }
                    return keys;
                }

                @Override
                public List<SearchIndexableRaw> getRawDataToIndex(
                        Context context, boolean enabled) {
                    List<SearchIndexableRaw> rows =
                            new ArrayList<>();
                    TelephonyManager telephony =
                            context.getSystemService(TelephonyManager.class);
                    if (telephony == null) return rows;
                    for (SubscriptionInfo info :
                            SubscriptionUtil.getAvailableSubscriptions(context)) {
                        if (new Enable2gPreferenceController(context, "enable_2g")
                                .init(new Fragment(),
                                        info.getSubscriptionId()).isAvailable()) {
                            SearchIndexableRaw row =
                                    new SearchIndexableRaw(context);
                            row.key = "network_generations";
                            row.title = context.getString(R.string.enable_2g_title);
                            row.screenTitle =
                                    context.getString(R.string.cellular_security_settings_title);
                            rows.add(row);
                            break;
                        }
                    }
                    return rows;
                }
            };
}
// LINT.ThenChange(CellularSecurityScreenApi.kt)
