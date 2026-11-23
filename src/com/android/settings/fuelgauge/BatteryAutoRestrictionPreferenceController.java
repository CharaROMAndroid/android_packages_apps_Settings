/*
 * Copyright (C) 2018 The Android Open Source Project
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

package com.android.settings.fuelgauge;

import android.content.Context;

import com.android.settings.fuelgauge.batterytip.BatteryManagerPreferenceController;

/** The auto-restriction switch on Battery, with the former entry's availability gates. */
public class BatteryAutoRestrictionPreferenceController
        extends AutoRestrictionPreferenceController {

    private final BatteryManagerPreferenceController mBatteryManagerController;

    public BatteryAutoRestrictionPreferenceController(Context context) {
        super(context);
        mBatteryManagerController = new BatteryManagerPreferenceController(context);
    }

    @Override
    public int getAvailabilityStatus() {
        final int status = mBatteryManagerController.getAvailabilityStatus();
        if (status != AVAILABLE && status != AVAILABLE_UNSEARCHABLE) {
            return status;
        }
        // The former navigation row was unsearchable because its destination was indexed.
        // The inline switch is now indexed on Battery instead.
        return super.getAvailabilityStatus();
    }
}
