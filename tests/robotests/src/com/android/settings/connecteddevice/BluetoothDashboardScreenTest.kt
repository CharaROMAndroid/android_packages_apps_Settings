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

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.settings.Settings.ConnectedDeviceDashboardActivity
import com.android.settings.SettingsActivity.EXTRA_FRAGMENT_ARG_KEY
import com.android.settingslib.metadata.PreferenceMetadata
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BluetoothDashboardScreenTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val screen = BluetoothDashboardScreen()

    @Test
    fun getLaunchIntent_opensConnectedDevicesAndHighlightsBluetooth() {
        val intent = screen.getLaunchIntent(context, null)

        assertThat(intent.component?.className)
            .isEqualTo(ConnectedDeviceDashboardActivity::class.java.name)
        assertThat(intent.getStringExtra(EXTRA_FRAGMENT_ARG_KEY)).isEqualTo("bluetooth_category")
    }

    @Test
    fun getLaunchIntent_screenMetadataHighlightsBluetoothCategory() {
        assertThat(screen.getLaunchIntent(context, screen).getStringExtra(EXTRA_FRAGMENT_ARG_KEY))
            .isEqualTo("bluetooth_category")
    }

    @Test
    fun fragmentClass_usesMainPage() {
        assertThat(screen.fragmentClass()).isEqualTo(ConnectedDeviceDashboardFragment::class.java)
    }

    @Test
    fun oldScreen_isNotIndexed() {
        assertThat(screen.indexable).isFalse()
    }

    @Test
    fun getLaunchIntent_preservesRequestedPreferenceHighlight() {
        val preference = object : PreferenceMetadata {
            override val key = "bluetooth_screen_bt_pair_rename_devices"
            override val purpose = screen.purpose
        }

        assertThat(screen.getLaunchIntent(context, preference)
            .getStringExtra(EXTRA_FRAGMENT_ARG_KEY)).isEqualTo(preference.key)
    }
}
