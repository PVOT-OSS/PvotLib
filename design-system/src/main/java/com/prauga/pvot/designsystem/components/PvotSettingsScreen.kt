// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.designsystem.R
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotListGroupScope
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.navigation.PvotTopBar
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
import com.prauga.pvot.designsystem.theme.PvotSpacing

/** Where the groups of a [PvotSettingsScreen] or [PvotAboutScreen] are added. */
public sealed interface PvotSettingsScope {

    /**
     * Adds settings that belong together, on one card.
     *
     * @param title The group's title over the card; null for none
     * @param footer A note under the card, such as what the settings above affect; null for none
     * @param key A stable key for the group, for a group that comes and goes
     * @param content The rows, each added with [PvotListGroupScope.item]
     */
    public fun group(
        title: String? = null,
        footer: String? = null,
        key: Any? = null,
        content: PvotListGroupScope.() -> Unit,
    )

    /**
     * Adds anything that is not a group of rows, such as a banner.
     *
     * @param key A stable key for the item, for an item that comes and goes
     * @param content The item, as wide as the list
     */
    public fun item(key: Any? = null, content: @Composable () -> Unit)
}

private class PvotSettingsScopeImpl(private val list: LazyListScope) : PvotSettingsScope {

    override fun group(
        title: String?,
        footer: String?,
        key: Any?,
        content: PvotListGroupScope.() -> Unit,
    ) {
        list.item(key = key) {
            Column {
                PvotListGroup(Modifier.fillMaxWidth(), title = title, content = content)
                if (footer != null) {
                    Text(
                        text = footer,
                        modifier =
                            Modifier.padding(
                                start = PvotSpacing.L,
                                top = PvotSpacing.S,
                                end = PvotSpacing.L,
                            ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    override fun item(key: Any?, content: @Composable () -> Unit) {
        list.item(key = key) { content() }
    }
}

/**
 * An app's settings: a large title that folds into the bar on scroll, over groups of rows with the
 * same spacing, headings and notes in every app.
 *
 * Rows are typically [com.prauga.pvot.designsystem.components.list.PvotSwitchRow]s and
 * [PvotPreferenceRow]s. The screen holds no settings itself; the app keeps and saves them.
 *
 * ```
 * PvotSettingsScreen(title = "Settings", onBack = ::finish, onAbout = ::openAbout) {
 *     group(title = "Appearance", footer = "Follows the system until you choose.") {
 *         item { PvotSwitchRow("Dark theme", dark, onDarkChange) }
 *         item { PvotPreferenceRow("Text size", onClick = ::pickSize, value = size) }
 *     }
 * }
 * ```
 *
 * @param title The screen's title
 * @param modifier Modifier for the screen
 * @param onBack Called when the back button is pressed, or null when settings is one of the tabs
 * @param onAbout Opens the app's [PvotAboutScreen] from a row after the last group; null for no row
 * @param bottomBar The app's nav bar when settings is one of its tabs; null for none
 * @param state The list's state, to scroll it from outside
 * @param content The groups, each added with [PvotSettingsScope.group]
 */
@Composable
public fun PvotSettingsScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onAbout: (() -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    state: LazyListState = rememberLazyListState(),
    content: PvotSettingsScope.() -> Unit,
) {
    val compact = rememberPvotTopBarCompact(state)
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    PvotScreenScaffold(
        modifier = modifier,
        topBar = { PvotTopBar(title, onBack = onBack, compact = compact) },
        bottomBar = { bottomBar?.invoke() },
    ) { padding ->
        val top = padding.calculateTopPadding() + PvotSpacing.S
        PvotScreen(
            state = state,
            contentPadding =
                if (bottomBar != null) PvotScreenDefaults.contentPadding(top = top)
                else PvotScreenDefaults.contentPadding(top = top, bottom = bottom + PvotSpacing.L),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.L),
            horizontalAlignment = Alignment.Start,
        ) {
            PvotSettingsScopeImpl(this).apply {
                content()
                if (onAbout != null) {
                    group(key = "pvotAbout") {
                        item {
                            PvotPreferenceRow(
                                title = stringResource(R.string.pvot_about_title),
                                onClick = onAbout,
                            )
                        }
                    }
                }
            }
        }
    }
}
