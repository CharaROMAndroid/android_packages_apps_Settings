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

import com.android.settings.R;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

/** Every category must retain its own search destination, including the small categories. */
@RunWith(RobolectricTestRunner.class)
public class DevelopmentCategoryPagesTest {
    @Test
    public void appsSettingsFragment_hasOwnSearchLandingPage() {
        final AppsSettingsFragment fragment = new AppsSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_applications_category");
        assertThat(AppsSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_apps_settings);
    }

    @Test
    public void autofillSettingsFragment_hasOwnSearchLandingPage() {
        final AutofillSettingsFragment fragment = new AutofillSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_autofill_category");
        assertThat(AutofillSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_autofill_settings);
    }

    @Test
    public void debuggingSettingsFragment_hasOwnSearchLandingPage() {
        final DebuggingSettingsFragment fragment = new DebuggingSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_debugging_category");
        assertThat(DebuggingSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_debugging_settings);
    }

    @Test
    public void drawingSettingsFragment_hasOwnSearchLandingPage() {
        final DrawingSettingsFragment fragment = new DrawingSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_drawing_category");
        assertThat(DrawingSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_drawing_settings);
    }

    @Test
    public void generalSettingsFragment_hasOwnSearchLandingPage() {
        final GeneralSettingsFragment fragment = new GeneralSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_misc_category");
        assertThat(GeneralSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_general_settings);
    }

    @Test
    public void graphicsSettingsFragment_hasOwnSearchLandingPage() {
        final GraphicsSettingsFragment fragment = new GraphicsSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_hw_drawing_category");
        assertThat(GraphicsSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_graphics_settings);
    }

    @Test
    public void inputMethodSettingsFragment_hasOwnSearchLandingPage() {
        final InputMethodSettingsFragment fragment = new InputMethodSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("input_method_category");
        assertThat(InputMethodSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_input_method_settings);
    }

    @Test
    public void inputSettingsFragment_hasOwnSearchLandingPage() {
        final InputSettingsFragment fragment = new InputSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_input_category");
        assertThat(InputSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_input_settings);
    }

    @Test
    public void locationSettingsFragment_hasOwnSearchLandingPage() {
        final LocationSettingsFragment fragment = new LocationSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("location_category");
        assertThat(LocationSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_location_settings);
    }

    @Test
    public void mediaSettingsFragment_hasOwnSearchLandingPage() {
        final MediaSettingsFragment fragment = new MediaSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("media_category");
        assertThat(MediaSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_media_settings);
    }

    @Test
    public void monitoringSettingsFragment_hasOwnSearchLandingPage() {
        final MonitoringSettingsFragment fragment = new MonitoringSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_monitoring_category");
        assertThat(MonitoringSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_monitoring_settings);
    }

    @Test
    public void networkingSettingsFragment_hasOwnSearchLandingPage() {
        final NetworkingSettingsFragment fragment = new NetworkingSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("debug_networking_category");
        assertThat(NetworkingSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_networking_settings);
    }

    @Test
    public void storageSettingsFragment_hasOwnSearchLandingPage() {
        final StorageSettingsFragment fragment = new StorageSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("storage_category");
        assertThat(StorageSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_storage_settings);
    }

    @Test
    public void windowManagementSettingsFragment_hasOwnSearchLandingPage() {
        final WindowManagementSettingsFragment fragment = new WindowManagementSettingsFragment();
        assertThat(fragment.getVisibleDevelopmentCategory()).isEqualTo("window_management_category");
        assertThat(WindowManagementSettingsFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true).get(0).xmlResId)
                .isEqualTo(R.xml.development_windows_settings);
    }
}
