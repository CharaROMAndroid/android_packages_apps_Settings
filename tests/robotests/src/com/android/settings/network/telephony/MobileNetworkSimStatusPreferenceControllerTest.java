/*
 * Copyright (C) 2026 CharaROM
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

package com.android.settings.network.telephony;

import static com.android.settings.core.BasePreferenceController.AVAILABLE;
import static com.android.settings.core.BasePreferenceController.CONDITIONALLY_UNAVAILABLE;
import static com.android.settings.core.BasePreferenceController.DISABLED_FOR_USER;
import static com.android.settings.core.BasePreferenceController.UNSUPPORTED_ON_DEVICE;
import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Resources;
import android.os.UserManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.deviceinfo.simstatus.SimStatusDialogFragment;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class MobileNetworkSimStatusPreferenceControllerTest {

    private static final int SUB_ID = 7;
    private static final int SLOT_ID = 1;
    private static final String KEY = MobileNetworkSimStatusPreferenceController.KEY;

    private Context mContext;
    private Resources mResources;
    private SubscriptionManager mSubscriptionManager;
    private SubscriptionInfo mSubscriptionInfo;
    private UserManager mUserManager;
    private Fragment mHost;
    private FragmentTransaction mTransaction;
    private Preference mPreference;
    private MobileNetworkSimStatusPreferenceController mController;

    @Before
    public void setUp() {
        mContext = spy(RuntimeEnvironment.application);
        mResources = spy(mContext.getResources());
        doReturn(mResources).when(mContext).getResources();
        when(mResources.getBoolean(R.bool.config_show_sim_info)).thenReturn(true);
        mSubscriptionManager = mock(SubscriptionManager.class);
        doReturn(mSubscriptionManager).when(mContext).getSystemService(SubscriptionManager.class);
        mUserManager = mock(UserManager.class);
        doReturn(mUserManager).when(mContext).getSystemService(UserManager.class);
        when(mUserManager.isAdminUser()).thenReturn(true);
        TelephonyManager telephonyManager = mock(TelephonyManager.class);
        doReturn(telephonyManager).when(mContext).getSystemService(TelephonyManager.class);
        when(telephonyManager.isDataCapable()).thenReturn(true);
        mSubscriptionInfo = mock(SubscriptionInfo.class);
        when(mSubscriptionManager.getActiveSubscriptionInfo(SUB_ID)).thenReturn(mSubscriptionInfo);
        when(mSubscriptionInfo.getSimSlotIndex()).thenReturn(SLOT_ID);
        when(mSubscriptionInfo.getCarrierName()).thenReturn("Carrier");

        mHost = mock(Fragment.class);
        FragmentManager manager = mock(FragmentManager.class);
        mTransaction = mock(FragmentTransaction.class);
        when(mHost.getChildFragmentManager()).thenReturn(manager);
        when(manager.beginTransaction()).thenReturn(mTransaction);
        when(mTransaction.setReorderingAllowed(true)).thenReturn(mTransaction);
        mPreference = new Preference(mContext);
        mPreference.setKey(KEY);
        mController = new MobileNetworkSimStatusPreferenceController(mContext, KEY);
        mController.init(SUB_ID).setHost(mHost);
    }

    @Test
    public void getAvailabilityStatus_validSubscription_available() {
        assertThat(mController.getAvailabilityStatus(SUB_ID)).isEqualTo(AVAILABLE);
    }

    @Test
    public void getAvailabilityStatus_invalidSubscription_hidden() {
        assertThat(mController.getAvailabilityStatus(SubscriptionManager.INVALID_SUBSCRIPTION_ID))
                .isEqualTo(CONDITIONALLY_UNAVAILABLE);
    }

    @Test
    public void getAvailabilityStatus_missingSubscription_hidden() {
        when(mSubscriptionManager.getActiveSubscriptionInfo(SUB_ID)).thenReturn(null);

        assertThat(mController.getAvailabilityStatus(SUB_ID))
                .isEqualTo(CONDITIONALLY_UNAVAILABLE);
    }

    @Test
    public void getAvailabilityStatus_noSlot_hidden() {
        when(mSubscriptionInfo.getSimSlotIndex()).thenReturn(
                SubscriptionManager.INVALID_SIM_SLOT_INDEX);

        assertThat(mController.getAvailabilityStatus(SUB_ID))
                .isEqualTo(CONDITIONALLY_UNAVAILABLE);
        assertThat(mController.handlePreferenceTreeClick(mPreference)).isFalse();
    }

    @Test
    public void getAvailabilityStatus_configDisabled_hidden() {
        when(mResources.getBoolean(R.bool.config_show_sim_info)).thenReturn(false);

        assertThat(mController.getAvailabilityStatus(SUB_ID)).isEqualTo(UNSUPPORTED_ON_DEVICE);
        assertThat(mController.handlePreferenceTreeClick(mPreference)).isFalse();
    }

    @Test
    public void getAvailabilityStatus_nonAdmin_disabled() {
        when(mUserManager.isAdminUser()).thenReturn(false);

        assertThat(mController.getAvailabilityStatus(SUB_ID)).isEqualTo(DISABLED_FOR_USER);
    }

    @Test
    public void getSummary_usesCurrentSubscriptionCarrier() {
        assertThat(mController.getSummary()).isEqualTo("Carrier");
    }

    @Test
    public void handlePreferenceTreeClick_otherKey_notHandled() {
        mPreference.setKey("other");

        assertThat(mController.handlePreferenceTreeClick(mPreference)).isFalse();
    }

    @Test
    public void handlePreferenceTreeClick_noHost_notHandled() {
        mController.setHost(null);

        assertThat(mController.handlePreferenceTreeClick(mPreference)).isFalse();
    }

    @Test
    public void handlePreferenceTreeClick_usesSlotNotSubscriptionId() {
        assertThat(mController.handlePreferenceTreeClick(mPreference)).isTrue();

        assertDialogSlot(SLOT_ID);
    }

    @Test
    public void handlePreferenceTreeClick_resolvesChangedSlot() {
        when(mSubscriptionInfo.getSimSlotIndex()).thenReturn(0);

        assertThat(mController.handlePreferenceTreeClick(mPreference)).isTrue();

        assertDialogSlot(0);
    }

    @Test
    public void searchResult_validSubscription_targetsNewRow() {
        MobileNetworkSettingsSearchIndex.MobileNetworkSettingsSearchResult result =
                new MobileNetworkSettingsSearchIndex.SimStatusSearchItem(mContext)
                        .getSearchResult(SUB_ID);

        assertThat(result).isNotNull();
        assertThat(result.getKey()).isEqualTo(KEY);
        assertThat(result.getTitle()).isEqualTo(mContext.getString(R.string.sim_status_title));
    }

    @Test
    public void searchResult_noSlot_notIndexed() {
        when(mSubscriptionInfo.getSimSlotIndex()).thenReturn(
                SubscriptionManager.INVALID_SIM_SLOT_INDEX);

        assertThat(new MobileNetworkSettingsSearchIndex.SimStatusSearchItem(mContext)
                .getSearchResult(SUB_ID)).isNull();
    }

    @Test
    public void searchResult_configDisabled_notIndexed() {
        when(mResources.getBoolean(R.bool.config_show_sim_info)).thenReturn(false);

        assertThat(new MobileNetworkSettingsSearchIndex.SimStatusSearchItem(mContext)
                .getSearchResult(SUB_ID)).isNull();
    }

    private void assertDialogSlot(int expectedSlot) {
        ArgumentCaptor<Fragment> dialog = ArgumentCaptor.forClass(Fragment.class);
        verify(mTransaction).add(dialog.capture(), eq("SimStatusDialog"));
        assertThat(dialog.getValue()).isInstanceOf(SimStatusDialogFragment.class);
        assertThat(dialog.getValue().getArguments().getInt("arg_key_sim_slot"))
                .isEqualTo(expectedSlot);
    }
}
