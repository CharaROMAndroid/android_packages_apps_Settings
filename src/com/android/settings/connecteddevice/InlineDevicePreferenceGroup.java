/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.connecteddevice;

import android.content.Context;
import android.util.AttributeSet;
import androidx.preference.PreferenceGroup;

/** Non-rendering dynamic list inside the single Bluetooth preference card. */
public class InlineDevicePreferenceGroup extends PreferenceGroup {
    public InlineDevicePreferenceGroup(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(com.android.settings.R.layout.connected_device_inline_group);
    }
}
