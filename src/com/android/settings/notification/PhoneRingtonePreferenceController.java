/*
 * Copyright (C) 2016 The Android Open Source Project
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

package com.android.settings.notification;

import android.content.Context;
import android.media.RingtoneManager;
import android.media.audio.Flags;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.DefaultRingtonePreference;
import com.android.settings.Utils;
import com.android.settings.R;
import android.telephony.SubscriptionInfo;
import java.util.List;

public class PhoneRingtonePreferenceController extends RingtonePreferenceControllerBase {

    private static final int SLOT_ID = 0;
    private static final String KEY_PHONE_RINGTONE = "phone_ringtone";

    public PhoneRingtonePreferenceController(Context context) {
        super(context);
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);

        final Preference preference = screen.findPreference(KEY_PHONE_RINGTONE);
        if (preference instanceof DefaultRingtonePreference) {
            ((DefaultRingtonePreference) preference).setSlotId(SLOT_ID);
        }
        if (preference != null) {
            updateRingtonePreference(preference);
        }
    }

    @Override
    public void updateState(Preference preference) {
        updateRingtonePreference(preference);
        super.updateState(preference);
    }

    @Override
    public String getPreferenceKey() {
        return KEY_PHONE_RINGTONE;
    }

    @Override
    public boolean isAvailable() {
        if (isRingtoneVibrationEnabled()) {
            return false;
        }
        return Utils.isVoiceCapable(mContext);
    }

    @Override
    public int getRingtoneType() {
        return RingtoneManager.TYPE_RINGTONE;
    }

    private void updateRingtonePreference(Preference preference) {
        final List<SubscriptionInfo> subscriptions = getActiveSubscriptions();
        if (subscriptions.size() >= 2) {
            if (preference instanceof DefaultRingtonePreference) {
                ((DefaultRingtonePreference) preference).setSlotId(SLOT_ID);
            }
            updateSimSlotPreference(preference, SLOT_ID);
        } else {
            // A sole active SIM may occupy logical slot 1, including an eSIM.
            final int slot = subscriptions.isEmpty()
                    ? SLOT_ID : subscriptions.get(0).getSimSlotIndex();
            if (preference instanceof DefaultRingtonePreference) {
                ((DefaultRingtonePreference) preference).setSlotId(slot);
            }
            preference.setTitle(R.string.ringtone_title);
            preference.setEnabled(true);
        }
    }

    private boolean isRingtoneVibrationEnabled() {
        return Flags.enableRingtoneHapticsCustomization() && mContext.getResources().getBoolean(
                com.android.internal.R.bool.config_ringtoneVibrationSettingsSupported);
    }
}
