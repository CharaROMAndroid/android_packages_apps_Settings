/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.android.settings.biometrics.face;

import static com.android.settings.flags.Flags.FLAG_BIOMETRICS_ONBOARDING_EDUCATION;
import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.UserInfo;
import android.hardware.biometrics.SensorProperties;
import android.hardware.face.FaceManager;
import android.hardware.face.FaceSensorProperties;
import android.hardware.face.FaceSensorPropertiesInternal;
import android.hardware.fingerprint.FingerprintManager;
import android.os.UserManager;
import android.platform.test.annotations.DisableFlags;
import android.platform.test.annotations.EnableFlags;
import android.platform.test.flag.junit.SetFlagsRule;

import androidx.test.core.app.ApplicationProvider;

import com.android.settings.core.BasePreferenceController;
import com.android.settings.testutils.FakeFeatureFactory;
import com.android.settingslib.RestrictedLockUtils.EnforcedAdmin;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class FaceSettingsToggleAvailabilityTest {
    @Rule public final MockitoRule mMockitoRule = MockitoJUnit.rule();
    @Rule public final SetFlagsRule mSetFlagsRule = new SetFlagsRule();

    @Spy private Context mContext = ApplicationProvider.getApplicationContext();
    @Mock private PackageManager mPackageManager;
    @Mock private FaceManager mFaceManager;
    @Mock private FingerprintManager mFingerprintManager;
    @Mock private UserManager mUserManager;
    @Mock private UserInfo mUserInfo;

    private FaceSettingsKeyguardPreferenceController mLegacyKeyguard;
    private FaceSettingsAppPreferenceController mLegacyApps;
    private FaceSettingsKeyguardUnlockPreferenceController mKeyguard;
    private FaceSettingsAppsPreferenceController mApps;

    @Before
    public void setUp() {
        FakeFeatureFactory.setupForTest();
        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        when(mPackageManager.hasSystemFeature(PackageManager.FEATURE_FACE)).thenReturn(true);
        when(mPackageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)).thenReturn(true);
        when(mContext.getSystemService(Context.FACE_SERVICE)).thenReturn(mFaceManager);
        when(mContext.getSystemService(Context.FINGERPRINT_SERVICE))
                .thenReturn(mFingerprintManager);
        when(mContext.getSystemService(UserManager.class)).thenReturn(mUserManager);
        when(mUserManager.getUserInfo(anyInt())).thenReturn(mUserInfo);
        when(mFaceManager.isHardwareDetected()).thenReturn(true);
        when(mFaceManager.hasEnrolledTemplates(anyInt())).thenReturn(true);
        when(mFaceManager.getSensorPropertiesInternal()).thenReturn(List.of(
                new FaceSensorPropertiesInternal(0, SensorProperties.STRENGTH_STRONG, 1,
                        new ArrayList<>(), FaceSensorProperties.TYPE_UNKNOWN,
                        true, true, true)));
        mLegacyKeyguard = new FaceSettingsKeyguardPreferenceController(mContext);
        mLegacyApps = new FaceSettingsAppPreferenceController(mContext);
        mKeyguard = spy(new FaceSettingsKeyguardUnlockPreferenceController(
                mContext, "biometric_settings_face_keyguard"));
        doReturn(null).when(mKeyguard).getRestrictingAdmin();
        mApps = new FaceSettingsAppsPreferenceController(mContext, "biometric_settings_face_app");
        mLegacyKeyguard.setUserId(12);
        mLegacyApps.setUserId(12);
        mKeyguard.setUserId(12);
        mApps.setUserId(12);
    }

    @Test
    @DisableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void faceOnly_flagOff_onlyLegacyTogglesAvailable() {
        assertLegacyAvailable(true);
        assertNewAvailable(false);
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void faceOnly_flagOn_onlyNewTogglesAvailable() {
        assertLegacyAvailable(false);
        assertNewAvailable(true);
    }

    @Test
    @DisableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void multipleBiometrics_flagOff_noFaceSpecificToggles() {
        when(mFingerprintManager.isHardwareDetected()).thenReturn(true);
        assertLegacyAvailable(false);
        assertNewAvailable(false);
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void multipleBiometrics_flagOn_onlyNewTogglesAvailable() {
        when(mFingerprintManager.isHardwareDetected()).thenReturn(true);
        assertLegacyAvailable(false);
        assertNewAvailable(true);
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void noFaceHardware_flagOn_noTogglesAvailable() {
        when(mFaceManager.isHardwareDetected()).thenReturn(false);
        assertLegacyAvailable(false);
        assertNewAvailable(false);
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void managedProfile_flagOn_onlyAppsAvailable() {
        when(mUserManager.isManagedProfile(anyInt())).thenReturn(true);
        assertLegacyAvailable(false);
        assertThat(mKeyguard.isAvailable()).isFalse();
        assertThat(mApps.isAvailable()).isTrue();
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void privateProfile_flagOn_onlyAppsAvailable() {
        when(mUserInfo.isPrivateProfile()).thenReturn(true);
        assertLegacyAvailable(false);
        assertThat(mKeyguard.isAvailable()).isFalse();
        assertThat(mApps.isAvailable()).isTrue();
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void adminRestricted_flagOn_keyguardDisabledWithoutLegacyFallback() {
        doReturn(new EnforcedAdmin()).when(mKeyguard).getRestrictingAdmin();
        assertLegacyAvailable(false);
        assertThat(mKeyguard.getAvailabilityStatus())
                .isEqualTo(BasePreferenceController.DISABLED_FOR_USER);
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void convenienceSensor_flagOn_appsUnsupportedWithoutLegacyFallback() {
        when(mFaceManager.getSensorPropertiesInternal()).thenReturn(List.of(
                new FaceSensorPropertiesInternal(0, SensorProperties.STRENGTH_CONVENIENCE, 1,
                        new ArrayList<>(), FaceSensorProperties.TYPE_UNKNOWN,
                        true, true, true)));
        mApps = new FaceSettingsAppsPreferenceController(mContext, "biometric_settings_face_app");
        mApps.setUserId(12);
        assertLegacyAvailable(false);
        assertThat(mApps.isAvailable()).isFalse();
    }

    @Test
    @EnableFlags(FLAG_BIOMETRICS_ONBOARDING_EDUCATION)
    public void weakSensor_flagOn_appsAvailableWithoutLegacyFallback() {
        when(mFaceManager.getSensorPropertiesInternal()).thenReturn(List.of(
                new FaceSensorPropertiesInternal(0, SensorProperties.STRENGTH_WEAK, 1,
                        new ArrayList<>(), FaceSensorProperties.TYPE_UNKNOWN,
                        true, true, true)));
        mApps = new FaceSettingsAppsPreferenceController(mContext, "biometric_settings_face_app");
        mApps.setUserId(12);
        assertLegacyAvailable(false);
        assertThat(mApps.isAvailable()).isTrue();
    }

    private void assertLegacyAvailable(boolean available) {
        assertThat(mLegacyKeyguard.isAvailable()).isEqualTo(available);
        assertThat(mLegacyApps.isAvailable()).isEqualTo(available);
    }

    private void assertNewAvailable(boolean available) {
        assertThat(mKeyguard.isAvailable()).isEqualTo(available);
        assertThat(mApps.isAvailable()).isEqualTo(available);
    }
}
