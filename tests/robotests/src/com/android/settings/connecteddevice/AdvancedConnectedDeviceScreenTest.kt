/*
 * Copyright (C) 2025 The Android Open Source Project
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
class AdvancedConnectedDeviceScreenTest {

    private val appContext: Context = ApplicationProvider.getApplicationContext()

    private val preferenceScreenCreator = AdvancedConnectedDeviceScreen()

    @Test
    fun key_isEqualToStatic() {
        assertThat(preferenceScreenCreator.key).isEqualTo(AdvancedConnectedDeviceScreen.KEY)
    }

    @Test
    fun getLaunchIntent_correctActivity() {
        val underTest = preferenceScreenCreator.getLaunchIntent(appContext, null)

        assertThat(underTest.component?.className)
            .isEqualTo(ConnectedDeviceDashboardActivity::class.java.name)
    }
    @Test
    fun fragmentClass_usesMainPage() {
        assertThat(preferenceScreenCreator.fragmentClass())
            .isEqualTo(ConnectedDeviceDashboardFragment::class.java)
    }

    @Test
    fun getLaunchIntent_doesNotHighlightRemovedConnectionPreferencesRow() {
        val intent = preferenceScreenCreator.getLaunchIntent(appContext, preferenceScreenCreator)

        assertThat(intent.hasExtra(EXTRA_FRAGMENT_ARG_KEY)).isFalse()
    }

    @Test
    fun getLaunchIntent_preservesRequestedPreferenceHighlight() {
        val preference = object : PreferenceMetadata {
            override val key = "nfc_and_payment_settings"
            override val purpose = preferenceScreenCreator.purpose
        }

        assertThat(preferenceScreenCreator.getLaunchIntent(appContext, preference)
            .getStringExtra(EXTRA_FRAGMENT_ARG_KEY)).isEqualTo(preference.key)
    }
}
