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
package com.android.settings.connecteddevice

import android.app.settings.SettingsEnums
import android.content.Context
import androidx.fragment.app.Fragment
import com.android.settings.R
import com.android.settings.Settings.ConnectedDeviceDashboardActivity
import com.android.settings.bluetooth.BluetoothDeviceRenamePreference
import com.android.settings.bluetooth.BluetoothSummaryUpdater
import com.android.settings.bluetooth.Utils
import com.android.settings.core.PreferenceScreenMixin
import com.android.settings.flags.Flags
import com.android.settings.utils.makeLaunchIntent
import com.android.settingslib.metadata.PreferenceLifecycleContext
import com.android.settingslib.metadata.PreferenceLifecycleProvider
import com.android.settingslib.metadata.PreferenceSummaryProvider
import com.android.settingslib.metadata.PreferenceMetadata
import com.android.settingslib.metadata.ProvidePreferenceScreen
import com.android.settingslib.metadata.preferenceHierarchy
import com.android.settingslib.metadata.preferencesapi.PreferencesApiScreen.Companion.APP_FUNCTION_UNCATEGORIZED
import kotlinx.coroutines.CoroutineScope

// LINT.IfChange
@ProvidePreferenceScreen(BluetoothDashboardScreen.KEY)
open class BluetoothDashboardScreen :
    PreferenceScreenMixin, PreferenceSummaryProvider, PreferenceLifecycleProvider {

    private var summaryUpdater: BluetoothSummaryUpdater? = null

    override fun getSummary(context: Context): CharSequence =
        BluetoothEntryPreferenceController.getSummary(
            context, BluetoothSummaryUpdater(context, null, Utils.getLocalBtManager(context))
        )

    override fun onStart(context: PreferenceLifecycleContext) {
        if (isEntryPoint(context)) {
            summaryUpdater = BluetoothSummaryUpdater(
                context, { context.notifyPreferenceChange(KEY) }, Utils.getLocalBtManager(context)
            ).also { it.register(true) }
        }
    }

    override fun onStop(context: PreferenceLifecycleContext) {
        summaryUpdater?.register(false)
        summaryUpdater = null
    }

    override fun tags(context: Context) = arrayOf(APP_FUNCTION_UNCATEGORIZED)

    override val key: String
        get() = KEY

    // TODO(b/462618020) Catalyst-purpose: replace default purpose with 2 line description
    override val purpose: Int
        get() = R.string.bluetooth_switchbar_screen_purpose

    override val title: Int
        get() = R.string.bluetooth_settings_title

    override val icon: Int
        get() = R.drawable.ic_settings_bluetooth

    override fun getMetricsCategory() = SettingsEnums.BLUETOOTH_FRAGMENT

    override val highlightMenuKey: Int
        get() = R.string.menu_key_connected_devices

    override fun isFlagEnabled(context: Context) = Flags.catalystBluetoothSwitchbarScreen()

    override fun hasCompleteHierarchy() = false

    override fun fragmentClass(): Class<out Fragment>? = ConnectedDeviceDashboardFragment::class.java

    override fun getLaunchIntent(context: Context, metadata: PreferenceMetadata?) =
        makeLaunchIntent(
            context,
            ConnectedDeviceDashboardActivity::class.java,
            metadata?.key?.takeUnless { it == KEY } ?: "bluetooth_category",
        )

    // Retain toggle and rename metadata for partially migrated Preferences API clients.
    // fragmentClass and launch intents use the main page, never this former UI hierarchy.
    override fun getPreferenceHierarchy(context: Context, coroutineScope: CoroutineScope) =
        preferenceHierarchy(context) {
            val bluetoothDataStore = BluetoothPreference.createDataStore(context)
            +BluetoothPreference(bluetoothDataStore)
            +BluetoothDeviceRenamePreference(bluetoothDataStore)
            +BluetoothFooterPreference(bluetoothDataStore)
        }

    companion object {
        const val KEY = "bluetooth_switchbar_screen"
    }
}
// LINT.ThenChange(BluetoothDashboardScreenApi.kt, BluetoothDashboardFragment.java)
