/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.spa.app

import android.content.Context
import android.content.pm.ApplicationInfo
import com.android.settings.R
import com.android.settingslib.spaprivileged.model.app.AppStorageRepository
import com.android.settingslib.spaprivileged.model.app.AppStorageRepositoryImpl

/** Preserve unknown stats as blank, and use the standard byte abbreviation for English. */
internal class AllAppsStorageRepository(
    private val context: Context,
    private val delegate: AppStorageRepository = AppStorageRepositoryImpl(context),
) : AppStorageRepository by delegate {
    override fun formatSize(app: ApplicationInfo): String =
        calculateSizeBytes(app)?.let(::formatSizeBytes).orEmpty()

    override fun formatSizeBytes(sizeBytes: Long): String =
        if (sizeBytes == 0L && context.resources.configuration.locales[0].language == "en") {
            context.getString(R.string.all_apps_zero_bytes)
        } else {
            delegate.formatSizeBytes(sizeBytes)
        }
}
