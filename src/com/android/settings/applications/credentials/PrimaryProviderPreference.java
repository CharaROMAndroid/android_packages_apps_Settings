/*
 * Copyright (C) 2024 The Android Open Source Project
 *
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

package com.android.settings.applications.credentials;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.settingslib.RestrictedPreference;

/** A single tappable row for choosing the preferred credential and autofill provider. */
public class PrimaryProviderPreference extends RestrictedPreference {
    private @Nullable Delegate mDelegate;

    public interface Delegate {
        void onOpenButtonClicked();
        void onChangeButtonClicked();
    }

    public PrimaryProviderPreference(
            @NonNull Context context,
            @NonNull AttributeSet attrs,
            int defStyleAttr,
            int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initializeSettingsUi();
    }

    public PrimaryProviderPreference(
            @NonNull Context context, @NonNull AttributeSet attrs) {
        super(context, attrs);
        initializeSettingsUi();
    }

    private void initializeSettingsUi() {
        // Both credential UI flag modes use the standard restricted row. Its only action
        // is the former pencil action, including when there is no selected provider.
        setOnPreferenceClickListener(preference -> {
            if (mDelegate == null) {
                return false;
            }
            mDelegate.onChangeButtonClicked();
            return true;
        });
    }

    public void setDelegate(@NonNull Delegate delegate) {
        mDelegate = delegate;
    }

    @Override
    protected boolean shouldHideSecondTarget() {
        return true;
    }
}
