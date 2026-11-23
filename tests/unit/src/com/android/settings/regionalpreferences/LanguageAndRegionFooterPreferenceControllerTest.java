/**
 * Copyright (C) 2023 The Android Open Source Project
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

package com.android.settings.regionalpreferences;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.os.Looper;

import androidx.preference.PreferenceScreen;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.android.settingslib.widget.FooterPreference;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

@RunWith(AndroidJUnit4.class)
public class LanguageAndRegionFooterPreferenceControllerTest {

    private static String KEY_FOOTER_PREFERENCE = "language_and_region_footer_preference";
    private Context mContext;
    private LanguageAndRegionFooterPreferenceController mFooterPreferenceController;

    @Mock
    private FooterPreference mMockFooterPreference;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        if (Looper.myLooper() == null) {
            Looper.prepare();
        }
        mContext = ApplicationProvider.getApplicationContext();
        mFooterPreferenceController =
                new LanguageAndRegionFooterPreferenceController(mContext, KEY_FOOTER_PREFERENCE);
    }

    @Test
    public void displayPreference_doesNotInstallLearnMoreLink() {
        PreferenceScreen screen = mock(PreferenceScreen.class);
        when(screen.findPreference(KEY_FOOTER_PREFERENCE)).thenReturn(mMockFooterPreference);

        mFooterPreferenceController.displayPreference(screen);

        verify(mMockFooterPreference, never()).setLearnMoreText(anyString());
        verify(mMockFooterPreference, never()).setLearnMoreAction(any());
    }

    @Test
    public void getAvailabilityStatus_footerRemainsUnsearchable() {
        assertEquals(
                com.android.settings.core.BasePreferenceController.AVAILABLE_UNSEARCHABLE,
                mFooterPreferenceController.getAvailabilityStatus());
    }
}
