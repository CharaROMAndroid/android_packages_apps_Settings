/*
 * Copyright (C) 2019 The Android Open Source Project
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

package com.android.settings.deviceinfo.firmwareversion;

import static com.android.settings.core.BasePreferenceController.AVAILABLE_UNSEARCHABLE;

import static com.google.common.truth.Truth.assertThat;

import android.content.Context;
import android.os.Build;
import android.text.BidiFormatter;

import androidx.preference.Preference;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

// LINT.IfChange
@RunWith(RobolectricTestRunner.class)
public class SimpleBuildNumberPreferenceControllerTest {

    private SimpleBuildNumberPreferenceController mController;
    private Context mContext;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = RuntimeEnvironment.application;

        mController = new SimpleBuildNumberPreferenceController(mContext, "test");
    }

    @Test
    public void getAvailabilityStatus_unsearchable() {
        assertThat(mController.getAvailabilityStatus()).isEqualTo(AVAILABLE_UNSEARCHABLE);
    }
    @Test
    public void getSummary_alwaysShowsFingerprint() {
        assertThat(mController.getSummary())
                .isEqualTo(BidiFormatter.getInstance().unicodeWrap(Build.FINGERPRINT));
    }

    @Test
    public void updateState_enablesCopyingWithoutClick() {
        Preference preference = new Preference(mContext);
        preference.setKey(mController.getPreferenceKey());

        mController.updateState(preference);

        assertThat(preference.getSummary()).isEqualTo(mController.getSummary());
        assertThat(preference.isCopyingEnabled()).isTrue();
        assertThat(mController.handlePreferenceTreeClick(preference)).isFalse();
        assertThat(preference.getSummary()).isEqualTo(mController.getSummary());
        assertThat(preference.isCopyingEnabled()).isTrue();
    }

}
// LINT.ThenChange(SimpleBuildNumberPreferenceTest.kt)
