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


import static com.android.settingslib.RestrictedLockUtilsInternal
        .checkIfUsbDataSignalingIsDisabled;

import android.content.Context;
import android.os.UserHandle;

import androidx.preference.PreferenceScreen;

import com.android.settingslib.PrimarySwitchPreference;
import com.android.settingslib.development.DevelopmentSettingsEnabler;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import com.android.settings.core.PreferenceControllerMixin;
import com.android.settingslib.development.AbstractEnableAdbPreferenceController;

public class AdbPreferenceController extends AbstractEnableAdbPreferenceController implements
        PreferenceControllerMixin {

    @Nullable private PrimarySwitchPreference mDebuggingPreference;

    @Nullable private final DevelopmentSettingsDashboardFragment mFragment;

    public AdbPreferenceController(Context context,
        @Nullable DevelopmentSettingsDashboardFragment fragment) {
        super(context);
        mFragment = fragment;
    }

    public void onAdbDialogConfirmed() {
        writeAdbSetting(true);
        updateState(mPreference);
    }

    public void onAdbDialogDismissed() {
        updateState(mPreference);
    }

    @Override
    public void showConfirmationDialog(@Nullable Preference preference) {
        EnableAdbWarningDialog.show(mFragment);
    }

    @Override
    public void dismissConfirmationDialog() {
        // intentional no-op
    }

    @Override
    public boolean isConfirmationDialogShowing() {
        // intentional no-op
        return false;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        mDebuggingPreference = screen.findPreference("development_debugging");
        if (mDebuggingPreference != null) {
            mDebuggingPreference.setVisible(isAvailable());
            mDebuggingPreference.setOnPreferenceChangeListener((preference, value) -> {
                // Reuse the USB preference's confirmation and monkey checks. The row's
                // primary target remains free to navigate, rather than toggling ADB.
                if (mPreference.isEnabled() && !mPreference.isDisabledByAdmin()
                        && DevelopmentSettingsEnabler.isDevelopmentSettingsEnabled(mContext)) {
                    super.handlePreferenceTreeClick(mPreference);
                }
                updateState(mPreference);
                return false; // Never optimistically enable ADB before confirmation.
            });
        }
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        updateDebuggingPreference();
    }

    private void updateDebuggingPreference() {
        if (mDebuggingPreference == null || !isAvailable()) {
            return;
        }
        mDebuggingPreference.setChecked(haveDebugSettings());
        mDebuggingPreference.setEnabled(
                DevelopmentSettingsEnabler.isDevelopmentSettingsEnabled(mContext));
        mDebuggingPreference.setDisabledByAdmin(
                checkIfUsbDataSignalingIsDisabled(mContext, UserHandle.myUserId()));
        mDebuggingPreference.setSwitchEnabled(mPreference.isEnabled()
                && !mPreference.isDisabledByAdmin()
                && DevelopmentSettingsEnabler.isDevelopmentSettingsEnabled(mContext));
    }

    @Override
    public void enablePreference(boolean enabled) {
        super.enablePreference(enabled);
        updateDebuggingPreference();
    }

    @Override
    protected void onDeveloperOptionsSwitchEnabled() {
        super.onDeveloperOptionsSwitchEnabled();
        updateDebuggingPreference();
    }

    @Override
    protected void onDeveloperOptionsSwitchDisabled() {
        super.onDeveloperOptionsSwitchDisabled();
        writeAdbSetting(false);
        mPreference.setChecked(false);
        updateDebuggingPreference();
    }
}
