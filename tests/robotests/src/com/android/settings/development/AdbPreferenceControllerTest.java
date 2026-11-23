/*
 * Copyright (C) 2017 The Android Open Source Project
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

package com.android.settings.development;

import static com.google.common.truth.Truth.assertThat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.PreferenceScreen;
import androidx.preference.Preference;

import com.android.settingslib.PrimarySwitchPreference;
import org.mockito.ArgumentCaptor;

import com.android.settingslib.RestrictedSwitchPreference;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class AdbPreferenceControllerTest {

    @Mock
    private RestrictedSwitchPreference mPreference;
    @Mock
    private PreferenceScreen mPreferenceScreen;
    @Mock
    private DevelopmentSettingsDashboardFragment mFragment;
    @Mock
    private DevicePolicyManager mDevicePolicyManager;

    @Mock
    private PrimarySwitchPreference mDebuggingPreference;

    private Context mContext;
    private AdbPreferenceController mController;

    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mContext = spy(RuntimeEnvironment.application);
        mController = spy(new AdbPreferenceController(mContext, mFragment));
        doReturn(true).when(mController).isAvailable();
        when(mPreferenceScreen.findPreference(mController.getPreferenceKey()))
            .thenReturn(mPreference);
        mController.displayPreference(mPreferenceScreen);
        when(mContext.getSystemService(DevicePolicyManager.class)).thenReturn(mDevicePolicyManager);
        doReturn(mContext).when(mContext).createPackageContextAsUser(
                any(String.class), anyInt(), any(UserHandle.class));
    }

    @Test
    public void onDeveloperOptionsDisabled_shouldDisablePreference() {
        mController.onDeveloperOptionsDisabled();
        final int mode = Settings.Global.getInt(mContext.getContentResolver(),
                Settings.Global.ADB_ENABLED, -1);

        assertThat(mode).isEqualTo(AdbPreferenceController.ADB_SETTING_OFF);
        verify(mPreference).setEnabled(false);
        verify(mPreference).setChecked(false);
    }

    @Test
    public void onAdbDialogConfirmed_shouldEnableAdbSetting() {
        mController.onAdbDialogConfirmed();
        final int mode = Settings.Global.getInt(mContext.getContentResolver(),
                Settings.Global.ADB_ENABLED, -1);

        assertThat(mode).isEqualTo(AdbPreferenceController.ADB_SETTING_ON);
    }

    @Test
    public void onAdbDialogDismissed_preferenceShouldNotBeChecked() {
        Settings.Global.putInt(mContext.getContentResolver(), Settings.Global.ADB_ENABLED,
                AdbPreferenceController.ADB_SETTING_OFF);
        mController.onAdbDialogDismissed();

        verify(mPreference).setChecked(false);
    }
    @Test
    public void debuggingSwitch_enablingUsesExistingConfirmationWithoutOptimisticCheck() {
        Settings.Global.putInt(mContext.getContentResolver(),
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 1);
        Settings.Global.putInt(mContext.getContentResolver(), Settings.Global.ADB_ENABLED, 0);
        when(mPreferenceScreen.findPreference("development_debugging"))
                .thenReturn(mDebuggingPreference);
        when(mPreference.isEnabled()).thenReturn(true);
        doNothing().when(mController).showConfirmationDialog(any());
        mController.displayPreference(mPreferenceScreen);
        final ArgumentCaptor<Preference.OnPreferenceChangeListener> listener =
                ArgumentCaptor.forClass(Preference.OnPreferenceChangeListener.class);
        verify(mDebuggingPreference).setOnPreferenceChangeListener(listener.capture());

        assertThat(listener.getValue().onPreferenceChange(mDebuggingPreference, true)).isFalse();
        verify(mController).showConfirmationDialog(mPreference);
        verify(mDebuggingPreference).setChecked(false);
        assertThat(Settings.Global.getInt(mContext.getContentResolver(),
                Settings.Global.ADB_ENABLED, -1)).isEqualTo(0);
    }

    @Test
    public void debuggingRow_primaryClickDoesNotToggleAdb() {
        Settings.Global.putInt(mContext.getContentResolver(), Settings.Global.ADB_ENABLED, 0);
        when(mDebuggingPreference.getKey()).thenReturn("development_debugging");

        assertThat(mController.handlePreferenceTreeClick(mDebuggingPreference)).isFalse();
        verify(mController, never()).showConfirmationDialog(any());
        assertThat(Settings.Global.getInt(mContext.getContentResolver(),
                Settings.Global.ADB_ENABLED, -1)).isEqualTo(0);
    }

    @Test
    public void debuggingSwitch_disabledPreferenceDoesNotEnableAdb() {
        Settings.Global.putInt(mContext.getContentResolver(),
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 1);
        Settings.Global.putInt(mContext.getContentResolver(), Settings.Global.ADB_ENABLED, 0);
        when(mPreferenceScreen.findPreference("development_debugging"))
                .thenReturn(mDebuggingPreference);
        when(mPreference.isEnabled()).thenReturn(false);
        mController.displayPreference(mPreferenceScreen);
        final ArgumentCaptor<Preference.OnPreferenceChangeListener> listener =
                ArgumentCaptor.forClass(Preference.OnPreferenceChangeListener.class);
        verify(mDebuggingPreference).setOnPreferenceChangeListener(listener.capture());

        assertThat(listener.getValue().onPreferenceChange(mDebuggingPreference, true)).isFalse();
        verify(mController, never()).showConfirmationDialog(any());
        assertThat(Settings.Global.getInt(mContext.getContentResolver(),
                Settings.Global.ADB_ENABLED, -1)).isEqualTo(0);
    }

}
