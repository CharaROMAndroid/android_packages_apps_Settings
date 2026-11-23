/*
 * Copyright (C) 2018 The Android Open Source Project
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

package com.android.settings.applications.specialaccess.vrlistener;

import static com.android.settings.core.BasePreferenceController.AVAILABLE;
import static com.android.settings.core.BasePreferenceController.UNSUPPORTED_ON_DEVICE;

import static com.google.common.truth.Truth.assertThat;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.service.vr.VrListenerService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowActivityManager;
import org.robolectric.Shadows;

import java.util.Collections;
import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = {
        ShadowActivityManager.class,
})
public class EnabledVrListenersControllerTest {

    private Context mContext;
    private EnabledVrListenersController mController;
    private ShadowActivityManager mActivityManager;

    @Before
    public void setUp() {
        mContext = RuntimeEnvironment.application;
        mController = new EnabledVrListenersController(mContext, "key");
        mActivityManager = Shadow.extract(mContext.getSystemService(Context.ACTIVITY_SERVICE));
    }

    @Test
    public void getAvailability_noListener_unavailable() {
        assertThat(mController.getAvailabilityStatus()).isEqualTo(UNSUPPORTED_ON_DEVICE);
    }

    @Test
    public void updateNonIndexableKeys_noListener_hidesEntry() {
        ArrayList<String> keys = new ArrayList<>();
        mController.updateNonIndexableKeys(keys);
        assertThat(keys).contains("key");
        assertThat(VrListenerSettings.SEARCH_INDEX_DATA_PROVIDER.getNonIndexableKeys(mContext))
                .contains("vr_listener_settings");
    }

    @Test
    public void updateNonIndexableKeys_validListener_keepsEntry() {
        installListener(android.Manifest.permission.BIND_VR_LISTENER_SERVICE);
        ArrayList<String> keys = new ArrayList<>();
        mController.updateNonIndexableKeys(keys);
        assertThat(keys).doesNotContain("key");
    }

    private void installListener(String permission) {
        ResolveInfo info = new ResolveInfo();
        info.serviceInfo = new ServiceInfo();
        info.serviceInfo.packageName = "com.example.vr";
        info.serviceInfo.name = "Listener";
        info.serviceInfo.permission = permission;
        Shadows.shadowOf(mContext.getPackageManager()).setResolveInfosForIntent(
                new Intent(VrListenerService.SERVICE_INTERFACE), Collections.singletonList(info));
    }

    @Test
    public void getAvailability_validListener_available() {
        installListener(android.Manifest.permission.BIND_VR_LISTENER_SERVICE);
        assertThat(mController.getAvailabilityStatus()).isEqualTo(AVAILABLE);
    }

    @Test
    public void getAvailability_wrongPermission_unavailable() {
        installListener("com.example.WRONG");
        assertThat(mController.getAvailabilityStatus()).isEqualTo(UNSUPPORTED_ON_DEVICE);
    }

    @Test
    public void getAvailability_lowMemory_unavailable() {
        installListener(android.Manifest.permission.BIND_VR_LISTENER_SERVICE);
        mActivityManager.setIsLowRamDevice(true);
        assertThat(mController.getAvailabilityStatus()).isEqualTo(UNSUPPORTED_ON_DEVICE);
    }

    @Test
    @Config(qualifiers = "mcc999")
    public void getAvailability_disabled_unavailable() {
        installListener(android.Manifest.permission.BIND_VR_LISTENER_SERVICE);
        assertThat(mController.getAvailabilityStatus()).isEqualTo(UNSUPPORTED_ON_DEVICE);
    }
}
