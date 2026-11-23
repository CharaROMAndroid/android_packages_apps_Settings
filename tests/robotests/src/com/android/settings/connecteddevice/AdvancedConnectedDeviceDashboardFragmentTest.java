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
 * limitations under the License
 */
package com.android.settings.connecteddevice;

import static com.google.common.truth.Truth.assertThat;

import com.android.settings.R;
import com.android.settingslib.drawer.CategoryKey;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class AdvancedConnectedDeviceDashboardFragmentTest {
    private final AdvancedConnectedDeviceDashboardFragment mFragment =
            new AdvancedConnectedDeviceDashboardFragment();

    @Test
    public void compatibilityFragment_usesMainPage() {
        assertThat(mFragment).isInstanceOf(ConnectedDeviceDashboardFragment.class);
        assertThat(mFragment.getPreferenceScreenResId()).isEqualTo(R.xml.connected_devices);
        assertThat(mFragment.getPreferenceScreenBindingKey(RuntimeEnvironment.application))
                .isEqualTo(ConnectedDeviceDashboardScreen.KEY);
        assertThat(mFragment.getCategoryKey()).isEqualTo(CategoryKey.CATEGORY_DEVICE);
    }

    @Test
    public void oldPage_isNotIndexed() {
        assertThat(AdvancedConnectedDeviceDashboardFragment.SEARCH_INDEX_DATA_PROVIDER
                .getXmlResourcesToIndex(RuntimeEnvironment.application, true)).isNull();
        assertThat(AdvancedConnectedDeviceDashboardFragment.SEARCH_INDEX_DATA_PROVIDER
                .getRawDataToIndex(RuntimeEnvironment.application, true)).isEmpty();
    }
}
