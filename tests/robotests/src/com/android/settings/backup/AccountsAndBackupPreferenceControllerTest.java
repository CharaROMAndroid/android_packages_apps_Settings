/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.backup;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class AccountsAndBackupPreferenceControllerTest {
    private final Context mContext = ApplicationProvider.getApplicationContext();
    private BackupSettingsHelper mHelper;
    private AccountsAndBackupPreferenceController mController;

    @Before
    public void setUp() {
        mHelper = mock(BackupSettingsHelper.class);
        mController = new AccountsAndBackupPreferenceController(mContext, "backup", mHelper);
    }

    @Test
    public void activeService_availableButSearchUsesExistingActivity() {
        when(mHelper.isBackupServiceActive()).thenReturn(true);
        assertThat(mController.getAvailabilityStatus())
                .isEqualTo(BasePreferenceController.AVAILABLE_UNSEARCHABLE);
    }

    @Test
    public void inactiveService_unavailable() {
        when(mHelper.isBackupServiceActive()).thenReturn(false);
        assertThat(mController.getAvailabilityStatus())
                .isEqualTo(BasePreferenceController.CONDITIONALLY_UNAVAILABLE);
    }

    @Test
    public void transportDestination_usedAsSummary() {
        when(mHelper.getSummaryFromBackupTransport()).thenReturn("USB backup drive");
        assertThat(mController.getSummary()).isEqualTo("USB backup drive");
    }

    @Test
    public void noDestination_usesNeutralFallback() {
        assertThat(mController.getSummary())
                .isEqualTo(mContext.getString(R.string.accounts_and_backup_backup_summary));
        when(mHelper.getSummaryFromBackupTransport()).thenReturn("");
        assertThat(mController.getSummary())
                .isEqualTo(mContext.getString(R.string.accounts_and_backup_backup_summary));
    }
}
