/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.core;

import static com.google.common.truth.Truth.assertThat;

import android.content.Context;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import com.android.settings.connecteddevice.InlineDevicePreferenceGroup;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class RoundCornerPreferenceAdapterTest {
    @Test
    public void inlineCard_visibilityChangesKeepOuterCornersOnRealRows() throws Exception {
        Context context = RuntimeEnvironment.application;
        PreferenceScreen screen = new PreferenceManager(context).createPreferenceScreen(context);
        PreferenceCategory card = new PreferenceCategory(context);
        screen.addPreference(card);
        Preference toggle = new Preference(context);
        card.addPreference(toggle);
        InlineDevicePreferenceGroup active = new InlineDevicePreferenceGroup(context, null);
        card.addPreference(active);
        Preference pair = new Preference(context);
        active.addPreference(pair);
        InlineDevicePreferenceGroup nested = new InlineDevicePreferenceGroup(context, null);
        active.addPreference(nested);
        nested.addPreference(new Preference(context));
        Preference saved = new Preference(context);
        card.addPreference(saved);
        RoundCornerPreferenceAdapter adapter = new RoundCornerPreferenceAdapter(screen);
        Method map = RoundCornerPreferenceAdapter.class.getDeclaredMethod(
                "mappingPreferenceGroup", List.class, androidx.preference.PreferenceGroup.class);
        map.setAccessible(true);
        List<Integer> mapping = new ArrayList<>();
        active.setVisible(false);
        map.invoke(adapter, mapping, screen);
        assertThat(mapping).containsExactly(0, 3, 5).inOrder();
        active.setVisible(true);
        saved.setVisible(false);
        mapping.clear();
        map.invoke(adapter, mapping, screen);
        assertThat(mapping).containsExactly(0, 3, 0, 1, 0, 5).inOrder();
        active.setVisible(false);
        mapping.clear();
        map.invoke(adapter, mapping, screen);
        assertThat(mapping).containsExactly(0, 7).inOrder();
    }
}
