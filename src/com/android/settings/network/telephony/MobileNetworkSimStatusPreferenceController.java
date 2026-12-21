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

import android.content.Context;
import android.os.UserManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.TextUtils;

import androidx.fragment.app.Fragment;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.Utils;
import com.android.settings.deviceinfo.simstatus.SimStatusDialogFragment;

/** Opens the existing SIM status dialog for this mobile-network page's subscription. */
public class MobileNetworkSimStatusPreferenceController extends TelephonyBasePreferenceController {

    public static final String KEY = "sim_status";

    private final SubscriptionManager mSubscriptionManager;
    private Fragment mHost;

    public MobileNetworkSimStatusPreferenceController(Context context, String key) {
        super(context, key);
        mSubscriptionManager = context.getSystemService(SubscriptionManager.class);
    }

    public MobileNetworkSimStatusPreferenceController init(int subId) {
        mSubId = subId;
        return this;
    }

    public void setHost(Fragment host) {
        mHost = host;
    }

    @Override
    public int getAvailabilityStatus(int subId) {
        if (!mContext.getResources().getBoolean(R.bool.config_show_sim_info)
                || (!Utils.isMobileDataCapable(mContext) && !Utils.isVoiceCapable(mContext))) {
            return UNSUPPORTED_ON_DEVICE;
        }
        if (!mContext.getSystemService(UserManager.class).isAdminUser()) {
            return DISABLED_FOR_USER;
        }
        final SubscriptionInfo info = getSubscriptionInfo(subId);
        return info != null && info.getSimSlotIndex() >= 0
                ? AVAILABLE : CONDITIONALLY_UNAVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        final SubscriptionInfo info = getSubscriptionInfo(mSubId);
        return info == null ? null : info.getCarrierName();
    }

    @Override
    public boolean handlePreferenceTreeClick(Preference preference) {
        if (!TextUtils.equals(getPreferenceKey(), preference.getKey()) || mHost == null
                || getAvailabilityStatus(mSubId) != AVAILABLE) {
            return false;
        }
        // Resolve again at click time, rather than caching a slot which can change with the SIM.
        final SubscriptionInfo info = getSubscriptionInfo(mSubId);
        if (info == null || info.getSimSlotIndex() < 0) {
            return false;
        }
        SimStatusDialogFragment.show(mHost, info.getSimSlotIndex(),
                mContext.getString(R.string.sim_status_title));
        return true;
    }

    private SubscriptionInfo getSubscriptionInfo(int subId) {
        return mSubscriptionManager != null && SubscriptionManager.isValidSubscriptionId(subId)
                ? mSubscriptionManager.getActiveSubscriptionInfo(subId) : null;
    }
}
