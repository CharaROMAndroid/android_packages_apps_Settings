package com.android.settings;

import android.content.Intent;
import android.os.Bundle;

/** Compatibility for stale search results and explicit preference deep links after consolidation. */
final class ConsolidatedPreferenceRedirects {
    private ConsolidatedPreferenceRedirects() {}

    static String resolve(String fragment, Intent intent) {
        Bundle original = intent.getBundleExtra(SettingsActivity.EXTRA_SHOW_FRAGMENT_ARGUMENTS);
        String key = original == null ? null
                : original.getString(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY);
        if (key == null) key = intent.getStringExtra(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY);
        if (key == null || fragment == null) return fragment;
        String target = null;
        String targetKey = key;
        if (fragment.equals("com.android.settings.network.telephony.MobileNetworkSettings")) {
            if (key.equals("require_cellular_encryption") || key.equals("enable_2g")) {
                target = "com.android.settings.network.telephony.CellularSecuritySettingsFragment";
                if (key.equals("enable_2g")) targetKey = "network_generations";
            }
        } else if (fragment.equals("com.android.settings.DisplaySettings")
                && key.equals("double_tap_sleep_gesture")) {
            target = "com.crdroid.settings.fragments.StatusBar";
        } else if (fragment.equals("com.android.settings.security.LockscreenDashboardFragment")) {
            if (key.equals("security_lockscreen_add_users_when_locked")) {
                target = "com.android.settings.users.UserSettings";
                targetKey = "user_settings_add_users_when_locked";
            } else if (key.equals("lockscreen_double_line_clock_switch")) {
                target = "com.crdroid.settings.fragments.lockscreen.CustomClockPreview";
                targetKey = "lockscreen_use_double_line_clock";
            }
        } else if (fragment.equals("com.android.settings.gestures.GestureSettings")
                && key.equals("gesture_prevent_ringing_summary")) {
            target = "com.android.settings.notification.SoundSettings";
            targetKey = "gesture_prevent_ringing_sound";
        } else if (fragment.equals("com.crdroid.settings.fragments.ui.DozeSettings")
                && key.equals("doze_always_on")) {
            target = "com.android.settings.display.AmbientPreferenceFragment";
            targetKey = "ambient_display_always_on_screen";
        } else if (fragment.equals("com.crdroid.settings.fragments.UserInterface")
                && key.equals("doze_always_on_wallpaper_enabled")) {
            target = "com.android.settings.display.AmbientPreferenceFragment";
        } else if (fragment.equals("com.crdroid.settings.fragments.Notifications")
                && (key.equals("flashlight_on_call")
                        || key.equals("flashlight_on_call_ignore_dnd")
                        || key.equals("flashlight_on_call_rate"))) {
            target = "com.android.settings.accessibility.IncomingCallFlashSettings";
        }
        if (target == null) return fragment;
        Bundle args = original == null ? new Bundle() : new Bundle(original);
        args.putString(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY, targetKey);
        intent.putExtra(SettingsActivity.EXTRA_SHOW_FRAGMENT_ARGUMENTS, args);
        intent.putExtra(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY, targetKey);
        intent.putExtra(SettingsActivity.EXTRA_SHOW_FRAGMENT, target);
        return target;
    }
}
