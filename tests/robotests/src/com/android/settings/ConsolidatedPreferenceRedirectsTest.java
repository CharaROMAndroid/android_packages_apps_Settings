package com.android.settings;

import static com.google.common.truth.Truth.assertThat;

import android.content.Intent;
import android.os.Bundle;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class ConsolidatedPreferenceRedirectsTest {
    private void redirects(String oldFragment, String oldKey,
            String newFragment, String newKey) {
        Bundle args = new Bundle();
        args.putString(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY, oldKey);
        args.putInt("android.provider.extra.SUB_ID", 4);
        Intent intent = new Intent()
                .putExtra(SettingsActivity.EXTRA_SHOW_FRAGMENT_ARGUMENTS, args);
        assertThat(ConsolidatedPreferenceRedirects.resolve(oldFragment, intent))
                .isEqualTo(newFragment);
        Bundle target = intent.getBundleExtra(SettingsActivity.EXTRA_SHOW_FRAGMENT_ARGUMENTS);
        assertThat(target.getString(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY)).isEqualTo(newKey);
        assertThat(target.getInt("android.provider.extra.SUB_ID")).isEqualTo(4);
        assertThat(args.getString(SettingsActivity.EXTRA_FRAGMENT_ARG_KEY)).isEqualTo(oldKey);
        assertThat(java.util.Arrays.asList(
                com.android.settings.core.gateway.SettingsGateway.ENTRY_FRAGMENTS))
                .contains(newFragment);
    }

    @Test
    public void removedPreferences_redirectToCanonicalHomes() {
        redirects("com.android.settings.network.telephony.MobileNetworkSettings", "enable_2g",
                "com.android.settings.network.telephony.CellularSecuritySettingsFragment",
                "network_generations");
        redirects("com.android.settings.network.telephony.MobileNetworkSettings",
                "require_cellular_encryption",
                "com.android.settings.network.telephony.CellularSecuritySettingsFragment",
                "require_cellular_encryption");
        redirects("com.android.settings.DisplaySettings", "double_tap_sleep_gesture",
                "com.crdroid.settings.fragments.StatusBar", "double_tap_sleep_gesture");
        redirects("com.android.settings.security.LockscreenDashboardFragment",
                "security_lockscreen_add_users_when_locked",
                "com.android.settings.users.UserSettings", "user_settings_add_users_when_locked");
        redirects("com.android.settings.security.LockscreenDashboardFragment",
                "lockscreen_double_line_clock_switch",
                "com.crdroid.settings.fragments.lockscreen.CustomClockPreview",
                "lockscreen_use_double_line_clock");
        redirects("com.android.settings.gestures.GestureSettings",
                "gesture_prevent_ringing_summary",
                "com.android.settings.notification.SoundSettings", "gesture_prevent_ringing_sound");
        redirects("com.crdroid.settings.fragments.ui.DozeSettings", "doze_always_on",
                "com.android.settings.display.AmbientPreferenceFragment",
                "ambient_display_always_on_screen");
        redirects("com.crdroid.settings.fragments.UserInterface",
                "doze_always_on_wallpaper_enabled",
                "com.android.settings.display.AmbientPreferenceFragment",
                "doze_always_on_wallpaper_enabled");
        for (String key : new String[] {"flashlight_on_call",
                "flashlight_on_call_ignore_dnd", "flashlight_on_call_rate"}) {
            redirects("com.crdroid.settings.fragments.Notifications", key,
                    "com.android.settings.accessibility.IncomingCallFlashSettings", key);
        }
    }

    @Test
    public void normalPageLaunch_isUnchanged() {
        assertThat(ConsolidatedPreferenceRedirects.resolve(
                "com.android.settings.DisplaySettings", new Intent()))
                .isEqualTo("com.android.settings.DisplaySettings");
    }
}
