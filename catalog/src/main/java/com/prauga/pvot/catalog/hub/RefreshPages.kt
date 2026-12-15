// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.components.PvotPullToRefreshBox
import com.prauga.pvot.designsystem.components.list.PvotLetterTile
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.navigation.PvotTopBar
import com.prauga.pvot.designsystem.theme.PvotShapes
import kotlinx.coroutines.delay

private val Senders = listOf("Aanya", "Bilal", "Chen", "Dara", "Elif", "Farid", "Gita", "Hugo")

private const val REFRESH_MILLIS = 1500L

@Composable
internal fun PullToRefreshPage(onBack: () -> Unit) {
    var refreshing by remember { mutableStateOf(false) }
    var inbox by remember { mutableStateOf(Senders.take(5)) }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(REFRESH_MILLIS)
            inbox = listOf(Senders[inbox.size % Senders.size]) + inbox
            refreshing = false
        }
    }
    DetailPage(
        title = "Pull to refresh",
        summary =
            "Pull a list down past its top to refresh it. A themed spinner follows the finger " +
                "and spins until the refresh ends; indicatorPadding keeps it below a floating " +
                "top bar.",
        onBack = onBack,
        code =
            "PvotPullToRefreshBox(\n    isRefreshing = refreshing,\n    onRefresh = ::refresh,\n" +
                "    indicatorPadding = PaddingValues(top = topBarHeight)\n) {\n" +
                "    LazyColumn { items(messages) { MessageRow(it) } }\n}",
    ) {
        DemoSection(
            title = "Inbox",
            caption = "Pull the list down; each refresh brings in a new message",
            framed = false,
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(400.dp)
                        .clip(PvotShapes.Card)
                        .background(MaterialTheme.colorScheme.background),
            ) {
                PvotTopBar(
                    title = "Inbox",
                    subtitle = if (refreshing) "Updating…" else "${inbox.size} messages",
                    windowInsets = WindowInsets(0),
                )
                PvotPullToRefreshBox(
                    isRefreshing = refreshing,
                    onRefresh = { refreshing = true },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(inbox) { sender ->
                            PvotListRow(
                                title = sender,
                                supportingText = "Re: the plan for Friday",
                                leading = { PvotLetterTile(name = sender) },
                                onClick = {},
                            )
                        }
                    }
                }
            }
        }
    }
}
