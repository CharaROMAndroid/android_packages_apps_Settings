package com.android.settings.accessibility;

import android.content.Context;

import com.android.internal.util.crdroid.Utils;
import com.android.settings.core.BasePreferenceController;

/** Incoming-call flash is separate from AOSP camera/screen notification flashes. */
public class IncomingCallFlashPreferenceController extends BasePreferenceController {
    public IncomingCallFlashPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return Utils.deviceHasFlashlight(mContext) ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }
}
