/*
 * Copyright (C) 2026 CharaROM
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

package com.android.settings.deviceinfo;

import static androidx.core.content.ContextCompat.getMainExecutor;

import android.app.settings.SettingsEnums;
import android.content.Context;

import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.deviceinfo.imei.ImeiInfoPreferenceController;
import com.android.settings.deviceinfo.simstatus.EidStatus;
import com.android.settings.deviceinfo.simstatus.SimEidPreferenceController;
import com.android.settings.deviceinfo.simstatus.SimStatusPreferenceController;
import com.android.settings.deviceinfo.simstatus.SlotSimStatus;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.core.AbstractPreferenceController;
import com.android.settingslib.core.lifecycle.Lifecycle;
import com.android.settingslib.search.SearchIndexable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Subpage of About phone holding SIM status and device/network identifiers. */
@SearchIndexable
public class NetworkAddressesFragment extends DashboardFragment {

    private static final String TAG = "NetworkAddressesFragment";

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DEVICEINFO;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.network_addresses;
    }

    @Override
    protected List<AbstractPreferenceController> createPreferenceControllers(Context context) {
        return buildPreferenceControllers(context, this, getSettingsLifecycle());
    }

    private static List<AbstractPreferenceController> buildPreferenceControllers(
            Context context, NetworkAddressesFragment fragment, Lifecycle lifecycle) {
        final List<AbstractPreferenceController> controllers = new ArrayList<>();
        controllers.add(new IpAddressPreferenceController(context, lifecycle));
        controllers.add(new WifiMacAddressPreferenceController(context, lifecycle));
        controllers.add(new BluetoothAddressPreferenceController(context, lifecycle));
        // Keep telephony queries off the UI thread and retain subscription-change observation.
        final ExecutorService executor = fragment == null ? null
                : Executors.newSingleThreadExecutor();
        final SlotSimStatus slotSimStatus = new SlotSimStatus(context,
                executor == null ? getMainExecutor(context) : executor,
                fragment == null ? null : fragment.getLifecycle());
        final EidStatus eidStatus = new EidStatus(slotSimStatus, context,
                executor == null ? getMainExecutor(context) : executor);
        final SimEidPreferenceController simEid =
                new SimEidPreferenceController(context, "eid_info");
        simEid.init(slotSimStatus, eidStatus);
        controllers.add(simEid);

        if (fragment != null) {
            final ImeiInfoPreferenceController imei =
                    new ImeiInfoPreferenceController(context,
                            ImeiInfoPreferenceController.DEFAULT_KEY);
            imei.init(fragment, slotSimStatus);
            controllers.add(imei);
        }
        for (int slot = 0; slot < slotSimStatus.size(); slot++) {
            final SimStatusPreferenceController sim =
                    new SimStatusPreferenceController(context, slotSimStatus.getPreferenceKey(slot));
            sim.init(fragment, slotSimStatus);
            controllers.add(sim);
            if (fragment != null) {
                final ImeiInfoPreferenceController imei =
                        new ImeiInfoPreferenceController(context,
                                ImeiInfoPreferenceController.DEFAULT_KEY + (slot + 1));
                imei.init(fragment, slotSimStatus);
                controllers.add(imei);
            }
        }
        if (executor != null) {
            executor.shutdown();
        }
        return controllers;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.network_addresses) {
                @Override
                public List<AbstractPreferenceController> createPreferenceControllers(
                        Context context) {
                    return buildPreferenceControllers(context, null /* fragment */,
                            null /* lifecycle */);
                }
            };
}
