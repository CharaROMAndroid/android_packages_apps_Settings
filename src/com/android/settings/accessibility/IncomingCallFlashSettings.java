package com.android.settings.accessibility;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.os.Bundle;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.internal.util.crdroid.Utils;
import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

/** Call-only flashlight mode, DND override and blink rate, with unchanged System keys. */
@SearchIndexable
public class IncomingCallFlashSettings extends DashboardFragment {
    @Override
    public int getMetricsCategory() {
        return SettingsEnums.ACCESSIBILITY;
    }

    @Override
    protected String getLogTag() {
        return "IncomingCallFlashSettings";
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.incoming_call_flash_settings;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        if (!Utils.deviceHasFlashlight(getContext())) {
            getPreferenceScreen().removeAll();
            return;
        }
        ListPreference mode = findPreference(Settings.System.FLASHLIGHT_ON_CALL);
        mode.setOnPreferenceChangeListener((preference, value) -> {
            updateDependents(Integer.parseInt((String) value));
            return true;
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (Utils.deviceHasFlashlight(getContext())) {
            updateDependents(Settings.System.getInt(getContext().getContentResolver(),
                    Settings.System.FLASHLIGHT_ON_CALL, 0));
        }
    }

    private void updateDependents(int mode) {
        Preference dnd = findPreference(Settings.System.FLASHLIGHT_ON_CALL_IGNORE_DND);
        Preference rate = findPreference(Settings.System.FLASHLIGHT_ON_CALL_RATE);
        dnd.setEnabled(mode > 1);
        rate.setEnabled(mode > 0);
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.incoming_call_flash_settings) {
                @Override
                protected boolean isPageSearchEnabled(Context context) {
                    return Utils.deviceHasFlashlight(context);
                }
            };
}
