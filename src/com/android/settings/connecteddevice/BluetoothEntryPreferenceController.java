/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.connecteddevice;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.bluetooth.BluetoothSummaryUpdater;
import com.android.settings.bluetooth.Utils;
import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.core.lifecycle.LifecycleObserver;
import com.android.settingslib.core.lifecycle.events.OnStart;
import com.android.settingslib.core.lifecycle.events.OnStop;

/** Live Bluetooth status for the Connection preferences entry. */
public class BluetoothEntryPreferenceController extends BasePreferenceController
        implements LifecycleObserver, OnStart, OnStop {
    private final BluetoothSummaryUpdater mSummaryUpdater;
    private Preference mPreference;

    public BluetoothEntryPreferenceController(Context context, String key) {
        super(context, key);
        mSummaryUpdater = new BluetoothSummaryUpdater(context, summary -> {
            if (mPreference != null) {
                mPreference.setSummary(getSummary());
            }
        }, Utils.getLocalBtManager(context));
    }

    @Override
    public int getAvailabilityStatus() {
        return BluetoothAdapter.getDefaultAdapter() != null ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        mPreference = screen.findPreference(getPreferenceKey());
    }

    @Override
    public CharSequence getSummary() {
        return getSummary(mContext, mSummaryUpdater);
    }

    /** Reuse AOSP connected/connecting summaries, with plain On/Off while idle. */
    public static CharSequence getSummary(Context context, BluetoothSummaryUpdater updater) {
        final BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null || !adapter.isEnabled()) {
            return context.getText(R.string.switch_off_text);
        }
        if (adapter.getConnectionState() == BluetoothAdapter.STATE_DISCONNECTED) {
            return context.getText(R.string.switch_on_text);
        }
        return updater.getSummary();
    }

    @Override
    public void onStart() {
        mSummaryUpdater.register(true);
    }

    @Override
    public void onStop() {
        mSummaryUpdater.register(false);
    }
}
