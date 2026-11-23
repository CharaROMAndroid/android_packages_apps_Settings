/*
 * Copyright (C) 2026 The CharaROM Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.spa.app

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.settingslib.spaprivileged.model.app.AppStorageRepository
import com.google.common.truth.Truth.assertThat
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AllAppsStorageRepositoryTest {
    private val baseContext = ApplicationProvider.getApplicationContext<Context>()
    private val app = ApplicationInfo()

    private fun repository(locale: Locale, size: Long?): AllAppsStorageRepository {
        val config = Configuration(baseContext.resources.configuration).apply { setLocale(locale) }
        val context = baseContext.createConfigurationContext(config)
        val delegate = object : AppStorageRepository {
            override fun calculateSizeBytes(app: ApplicationInfo): Long? = size
            override fun formatSizeBytes(sizeBytes: Long) = "formatted $sizeBytes"
            override fun formatSize(app: ApplicationInfo) = error("Must preserve raw unknown stats")
        }
        return AllAppsStorageRepository(context, delegate)
    }

    @Test
    fun unknownSize_isBlank() {
        assertThat(repository(Locale.UK, null).formatSize(app)).isEmpty()
    }

    @Test
    fun englishZero_usesAbbreviatedUnit() {
        for (locale in listOf(Locale.UK, Locale.US, Locale.forLanguageTag("en-AU"))) {
            assertThat(repository(locale, 0).formatSize(app)).isEqualTo("0 B")
        }
    }

    @Test
    fun nonzeroSize_preservesFormatter() {
        assertThat(repository(Locale.UK, 1234).formatSize(app)).isEqualTo("formatted 1234")
    }

    @Test
    fun nonEnglishZero_preservesFormatter() {
        assertThat(repository(Locale.FRANCE, 0).formatSize(app)).isEqualTo("formatted 0")
    }
}
