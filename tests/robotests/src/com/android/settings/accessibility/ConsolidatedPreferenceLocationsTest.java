package com.android.settings.accessibility;

import static com.google.common.truth.Truth.assertThat;

import android.content.Context;
import android.content.res.XmlResourceParser;
import androidx.test.core.app.ApplicationProvider;
import com.android.settings.R;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.xmlpull.v1.XmlPullParser;

@RunWith(RobolectricTestRunner.class)
public class ConsolidatedPreferenceLocationsTest {
    private final Context mContext = ApplicationProvider.getApplicationContext();

    private List<String> keys(int resource) throws Exception {
        List<String> keys = new ArrayList<>();
        try (XmlResourceParser parser = mContext.getResources().getXml(resource)) {
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.getEventType() == XmlPullParser.START_TAG) {
                    String key = parser.getAttributeValue(
                            "http://schemas.android.com/apk/res/android", "key");
                    if (key != null) keys.add(key);
                }
            }
        }
        return keys;
    }

    @Test
    public void simPage_doesNotDuplicateMobileNetworkSecurity() throws Exception {
        assertThat(keys(R.xml.mobile_network_settings)).containsNoneOf(
                "enable_2g", "require_cellular_encryption");
        assertThat(keys(R.xml.cellular_security)).containsAtLeast(
                "network_generations", "require_cellular_encryption");
    }

    @Test
    public void lockScreen_doesNotDuplicateUsersOrClockCustomization() throws Exception {
        assertThat(keys(R.xml.security_lockscreen_settings)).containsNoneOf(
                "security_lockscreen_add_users_when_locked",
                "lockscreen_double_line_clock_switch");
        assertThat(keys(R.xml.lockscreen_clock_preview_settings))
                .contains("lockscreen_use_double_line_clock");
    }

    @Test
    public void sleepAndRinging_haveOneMenuLocation() throws Exception {
        assertThat(keys(R.xml.display_settings)).doesNotContain("double_tap_sleep_gesture");
        assertThat(keys(R.xml.crdroid_settings_statusbar)).contains("double_tap_sleep_gesture");
        assertThat(keys(R.xml.gestures)).doesNotContain("gesture_prevent_ringing_summary");
        assertThat(keys(R.xml.sound_settings)).contains("gesture_prevent_ringing_sound");
    }

    @Test
    public void ambientExtras_keepScheduleButNotDuplicateMasterOrWallpaper() throws Exception {
        assertThat(keys(R.xml.doze_settings)).doesNotContain("doze_always_on");
        assertThat(keys(R.xml.doze_settings)).containsAtLeast(
                "always_on_display_schedule", "doze_on_charge", "doze_sensor");
        assertThat(keys(R.xml.crdroid_settings_ui))
                .doesNotContain("doze_always_on_wallpaper_enabled");
    }

    @Test
    public void callFlash_hasOwnPageNextToNotificationFlash() throws Exception {
        List<String> audio = keys(R.xml.accessibility_settings);
        assertThat(audio.indexOf("incoming_call_flash"))
                .isEqualTo(audio.indexOf("flash_notifications_preference_accessibility") + 1);
        assertThat(keys(R.xml.crdroid_settings_notifications)).containsNoneOf(
                "flashlight_on_call", "flashlight_on_call_ignore_dnd", "flashlight_on_call_rate");
        assertThat(keys(R.xml.incoming_call_flash_settings)).containsAtLeast(
                "flashlight_on_call", "flashlight_on_call_ignore_dnd", "flashlight_on_call_rate");
    }
}
