/*
 * Copyright (C) 2022 The Android Open Source Project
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

package com.android.settings.spa.app

import android.os.UserHandle
import android.os.UserManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.android.settingslib.spa.widget.scaffold.MoreOptionsAction
import com.android.settingslib.spa.widget.scaffold.MoreOptionsScope
import com.android.settingslib.spa.widget.scaffold.SearchScaffold
import com.android.settings.R
import androidx.compose.foundation.layout.Column
import com.android.settingslib.spa.widget.ui.Spinner
import com.android.settingslib.spa.widget.ui.SpinnerOption
import com.android.settingslib.spaprivileged.template.app.AppList
import com.android.settingslib.spaprivileged.template.app.AppListConfig
import com.android.settingslib.spaprivileged.template.app.AppListState
import com.android.settingslib.spaprivileged.template.app.AppListInput
import com.android.settingslib.spaprivileged.model.app.AppListModel
import com.android.settingslib.spaprivileged.model.app.AppRecord
import com.android.settingslib.spaprivileged.template.common.UserProfilePager

/**
 * All apps owns its system-app filter rather than the shared template's overflow action.
 * Keep search, profile selection and list state on the same paths as AppListPage.
 */
@Composable
internal fun <T : AppRecord> AllAppsListPage(
    title: String,
    listModel: AppListModel<T>,
    showInstantApps: Boolean = false,
    showSystemAppsInitially: Boolean = false,
    matchAnyUserForAdmin: Boolean = false,
    noItemMessage: String? = null,
    moreOptions: @Composable MoreOptionsScope.() -> Unit = {},
    header: @Composable () -> Unit = {},
    footer: @Composable () -> Unit = {},
    appList: @Composable AppListInput<T>.() -> Unit = { AppList() },
) {
    var showSystem by rememberSaveable { mutableStateOf(showSystemAppsInitially) }
    SearchScaffold(
        title = title,
        actions = {
            MoreOptionsAction {
                moreOptions()
            }
        },
    ) { bottomPadding, searchQuery ->
        Column {
            Spinner(
                options = listOf(
                    SpinnerOption(0, stringResource(R.string.all_apps_hide_system)),
                    SpinnerOption(1, stringResource(R.string.all_apps_include_system)),
                ),
                selectedId = if (showSystem) 1 else 0,
                setId = { showSystem = it == 1 },
            )
            UserProfilePager { userGroup ->
                val userIds = remember(userGroup) {
                    userGroup.userInfos.map { it.id }.toMutableList().apply {
                        val myUserId = android.os.Process.myUserHandle().identifier
                        // In Headless System User Mode, show system user apps when "Show System" is on.
                        if (android.multiuser.Flags.hsuAppManagement() && contains(myUserId) && UserManager.isHeadlessSystemUserMode() && !contains(UserHandle.USER_SYSTEM)) {
                            add(UserHandle.USER_SYSTEM)
                        }
                    }
                }
                val appListInput = AppListInput(
                    config = AppListConfig(
                        userIds = userIds,
                        showInstantApps = showInstantApps,
                        matchAnyUserForAdmin = matchAnyUserForAdmin,
                    ),
                    listModel = listModel,
                    state = AppListState(
                        showSystem = { showSystem },
                        searchQuery = searchQuery,
                    ),
                    header = header,
                    footer = footer,
                    bottomPadding = bottomPadding,
                    noItemMessage = noItemMessage,
                )
                appList(appListInput)
            }
        }
    }
}
