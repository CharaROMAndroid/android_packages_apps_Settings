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

package com.android.settings.applications.specialaccess.notificationaccess;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.utils.StringUtil;

public class NotificationAccessController extends BasePreferenceController {

    public NotificationAccessController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        // The notification manager already tracks the enabled package set, no app scan needed.
        final int count = mContext.getSystemService(NotificationManager.class)
                .getEnabledNotificationListenerPackages().size();
        return StringUtil.getIcuPluralsString(mContext, count,
                R.string.chararom_special_access_allowed_count);
    }

    public static boolean hasAccess(Context context, ComponentName cn) {
        return context.getSystemService(NotificationManager.class)
                .isNotificationListenerAccessGranted(cn);
    }
}
