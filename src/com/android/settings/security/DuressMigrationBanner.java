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
package com.android.settings.security;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settingslib.widget.BannerMessagePreference;

/** Non-dismissible, in-app recovery prompt shared by the Security dashboards. */
public final class DuressMigrationBanner {
    private static final String MIGRATION_SETTING =
            Settings.Secure.CHARAROM_DURESS_MIGRATION_REQUIRED;
    private static final String BANNER_KEY = "duress_migration_banner";
    private static final String SETTINGS_ACTION = "com.android.settings.DURESS_PASSWORD_SETTINGS";

    private final ContentObserver mObserver = new ContentObserver(
            new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            updateVisibility();
        }
    };

    private ContentResolver mResolver;
    private int mUserId;
    private BannerMessagePreference mBanner;

    /** Observes and reads the Secure setting for the screen context's current user. */
    public void start(PreferenceScreen screen) {
        stop();
        if (screen == null) {
            return;
        }

        final Context context = screen.getContext();
        mBanner = screen.findPreference(BANNER_KEY);
        if (mBanner == null) {
            mBanner = new BannerMessagePreference(context);
            mBanner.setKey(BANNER_KEY);
            // SettingsPreferenceFragment reserves -1 for its header. Keep that
            // header and the dashboard's status/issue banners ahead of this card.
            mBanner.setOrder(0);
            mBanner.setPersistent(false);
            mBanner.setVisible(false);
            mBanner.setTitle(R.string.duress_migration_banner_title);
            mBanner.setSummary(R.string.duress_migration_banner_summary);
            mBanner.setAttentionLevel(BannerMessagePreference.AttentionLevel.MEDIUM);
            mBanner.setDismissButtonVisible(false);
            mBanner.setPositiveButtonVisible(true);
            mBanner.setPositiveButtonText(R.string.duress_migration_banner_action);
            mBanner.setPositiveButtonOnClickListener(view -> {
                Intent intent = new Intent(context, DuressPasswordMainActivity.class)
                        .setAction(SETTINGS_ACTION);
                if (!(context instanceof Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                context.startActivity(intent);
            });
            screen.addPreference(mBanner);
        }

        mUserId = context.getUserId();
        mResolver = context.getContentResolver();
        mResolver.registerContentObserver(Settings.Secure.getUriFor(MIGRATION_SETTING),
                false, mObserver, mUserId);
        updateVisibility();
    }

    /** Stops observing while the fragment is not resumed. */
    public void stop() {
        if (mResolver != null) {
            mResolver.unregisterContentObserver(mObserver);
            mResolver = null;
            mBanner = null;
        }
    }

    private void updateVisibility() {
        if (mBanner != null && mResolver != null) {
            mBanner.setVisible(Settings.Secure.getIntForUser(
                    mResolver, MIGRATION_SETTING, 0, mUserId) == 1);
        }
    }
}
