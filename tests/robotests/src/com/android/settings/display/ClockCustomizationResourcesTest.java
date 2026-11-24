/*
 * SPDX-FileCopyrightText: 2026 CharaROM
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.display;

import static com.google.common.truth.Truth.assertThat;

import android.content.Context;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;

import androidx.test.core.app.ApplicationProvider;

import com.android.settings.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.xmlpull.v1.XmlPullParser;

@RunWith(RobolectricTestRunner.class)
public class ClockCustomizationResourcesTest {
    private final Context mContext = ApplicationProvider.getApplicationContext();

    private List<String> keys() throws Exception {
        List<String> keys = new ArrayList<>();
        try (XmlResourceParser parser = mContext.getResources().getXml(
                R.xml.lockscreen_clock_preview_settings)) {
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
    public void clockPage_containsRegistryControlsAndRetainsCustomControls() throws Exception {
        assertThat(keys()).containsAtLeast(
                "picker_clock_face", "picker_clock_presets", "picker_clock_color",
                "picker_clock_tone", "clock_preview", "lock_clock_font",
                "lock_screen_custom_clock_color_mode", "lock_screen_custom_clock_size_scale",
                "lock_screen_custom_clock_custom_color", "lock_screen_custom_clock_opacity",
                "lock_screen_custom_clock_aod_anim", "lock_screen_custom_clock_margin_top");
    }

    @Test
    public void clockPage_hasUniqueKeysAndOneSharedDynamicSizeControl() throws Exception {
        List<String> keys = keys();
        assertThat(new HashSet<>(keys)).hasSize(keys.size());
        assertThat(keys).contains("lockscreen_use_double_line_clock");
        assertThat(keys).doesNotContain("lockscreen_double_line_clock_switch");
    }

    @Test
    public void palette_containsEveryThemePickerColorAndAlignedArrays() {
        String[] ids = mContext.getResources().getStringArray(R.array.picker_clock_color_ids);
        assertThat(ids).asList().containsExactly(
                "GRAY", "RED", "ORANGE", "YELLOW", "GREEN", "BLUE", "INDIGO", "VIOLET", "TEAL")
                .inOrder();
        for (int resource : new int[] {
                R.array.picker_clock_color_names, R.array.picker_clock_colors,
                R.array.picker_clock_color_tone_min, R.array.picker_clock_color_tone_max}) {
            TypedArray values = mContext.getResources().obtainTypedArray(resource);
            try {
                assertThat(values.length()).isEqualTo(ids.length);
            } finally {
                values.recycle();
            }
        }
    }

    @Test
    public void palette_allToneRangesAreValidPercentages() {
        TypedArray mins = mContext.getResources().obtainTypedArray(
                R.array.picker_clock_color_tone_min);
        TypedArray maxs = mContext.getResources().obtainTypedArray(
                R.array.picker_clock_color_tone_max);
        try {
            for (int i = 0; i < mins.length(); i++) {
                int min = mins.getInt(i, -1);
                int max = maxs.getInt(i, -1);
                assertThat(min).isAtLeast(0);
                assertThat(max).isAtMost(100);
                assertThat(max).isAtLeast(min);
            }
        } finally {
            mins.recycle();
            maxs.recycle();
        }
    }
}
