/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.backup;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.VisibleForTesting;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/** Backup transport status with the existing activity retaining transport/manufacturer routing. */
public class AccountsAndBackupPreferenceController extends BasePreferenceController {
    private final BackupSettingsHelper mBackupHelper;

    public AccountsAndBackupPreferenceController(Context context, String key) {
        this(context, key, new BackupSettingsHelper(context));
    }

    @VisibleForTesting
    AccountsAndBackupPreferenceController(Context context, String key,
            BackupSettingsHelper backupHelper) {
        super(context, key);
        mBackupHelper = backupHelper;
    }

    @Override
    public int getAvailabilityStatus() {
        // UserBackupSettingsActivity already supplies the searchable Backup entry.
        return mBackupHelper.isBackupServiceActive()
                ? AVAILABLE_UNSEARCHABLE : CONDITIONALLY_UNAVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        String summary = mBackupHelper.getSummaryFromBackupTransport();
        return TextUtils.isEmpty(summary)
                ? mContext.getString(R.string.accounts_and_backup_backup_summary) : summary;
    }
}
