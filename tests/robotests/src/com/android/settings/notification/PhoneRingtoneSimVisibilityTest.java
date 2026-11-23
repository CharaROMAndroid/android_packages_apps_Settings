/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.notification;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.SubscriptionInfo;

import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import androidx.test.core.app.ApplicationProvider;

import com.android.settings.DefaultRingtonePreference;
import com.android.settings.R;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class PhoneRingtoneSimVisibilityTest {
    private Context mContext;
    private PreferenceScreen mScreen;
    private DefaultRingtonePreference mPrimary;
    private DefaultRingtonePreference mSecondary;
    private PhoneRingtonePreferenceController mFirst;
    private PhoneRingtone2PreferenceController mSecond;

    @Before
    public void setUp() {
        mContext = ApplicationProvider.getApplicationContext();
        mScreen = new PreferenceManager(mContext).createPreferenceScreen(mContext);
        mPrimary = new DefaultRingtonePreference(mContext, null);
        mPrimary.setKey("phone_ringtone");
        mSecondary = new DefaultRingtonePreference(mContext, null);
        mSecondary.setKey("ringtone2");
        mScreen.addPreference(mPrimary);
        mScreen.addPreference(mSecondary);
        mFirst = spy(new PhoneRingtonePreferenceController(mContext));
        mSecond = spy(new PhoneRingtone2PreferenceController(mContext));
        doReturn(true).when(mFirst).isAvailable();
        doReturn(true).when(mSecond).isAvailable();
    }

    private SubscriptionInfo subscription(int slot) {
        SubscriptionInfo info = mock(SubscriptionInfo.class);
        when(info.getSimSlotIndex()).thenReturn(slot);
        return info;
    }

    private void display(List<SubscriptionInfo> subscriptions) {
        doReturn(subscriptions).when(mFirst).getActiveSubscriptions();
        doReturn(subscriptions).when(mSecond).getActiveSubscriptions();
        for (int slot = 0; slot < 2; slot++) {
            final int index = slot;
            SubscriptionInfo info = subscriptions.stream()
                    .filter(sub -> sub.getSimSlotIndex() == index).findFirst().orElse(null);
            doReturn(info).when(mFirst).getActiveSubscriptionInfo(slot);
            doReturn(info).when(mSecond).getActiveSubscriptionInfo(slot);
        }
        mFirst.displayPreference(mScreen);
        mSecond.displayPreference(mScreen);
    }

    @Test
    public void noSim_hidesSecondAndUsesPlainTitle() {
        display(Collections.emptyList());
        assertThat(mSecondary.isVisible()).isFalse();
        assertThat(mPrimary.getTitle()).isEqualTo(mContext.getString(R.string.ringtone_title));
        assertThat(mPrimary.isEnabled()).isTrue();
    }

    @Test
    public void soleSimInSecondSlot_usesPlainTitleAndCorrectSlot() {
        display(List.of(subscription(1)));
        assertThat(mSecondary.isVisible()).isFalse();
        assertThat(mPrimary.getSlotId()).isEqualTo(1);
        assertThat(mPrimary.getTitle()).isEqualTo(mContext.getString(R.string.ringtone_title));
    }

    @Test
    public void dualSim_usesParenthesizedTitles_thenSingleSimRestoresPlainTitle() {
        display(List.of(subscription(0), subscription(1)));
        assertThat(mSecondary.isVisible()).isTrue();
        assertThat(mPrimary.getSlotId()).isEqualTo(0);
        assertThat(mPrimary.getTitle().toString()).contains("(SIM 1)");
        assertThat(mSecondary.getTitle().toString()).contains("(SIM 2)");
        doReturn(List.of(subscription(1))).when(mFirst).getActiveSubscriptions();
        doReturn(List.of(subscription(1))).when(mSecond).getActiveSubscriptions();
        mFirst.updateState(mPrimary);
        mSecond.updateState(mSecondary);
        assertThat(mSecondary.isVisible()).isFalse();
        assertThat(mPrimary.getTitle()).isEqualTo(mContext.getString(R.string.ringtone_title));
        assertThat(mPrimary.getSlotId()).isEqualTo(1);
    }
}
