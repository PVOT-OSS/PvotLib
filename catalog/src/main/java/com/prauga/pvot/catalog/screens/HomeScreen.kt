// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.HeroHeight
import com.prauga.pvot.catalog.components.HomeTiles
import com.prauga.pvot.catalog.components.Playground
import com.prauga.pvot.catalog.components.ScreenFrame
import com.prauga.pvot.catalog.components.SideBySide
import com.prauga.pvot.catalog.components.StoryHero
import com.prauga.pvot.catalog.components.TileGap
import com.prauga.pvot.catalog.components.grownWithText
import com.prauga.pvot.catalog.components.rememberLinkOpener
import com.prauga.pvot.catalog.data.model.Story
import com.prauga.pvot.catalog.data.repository.FeedRepository
import com.prauga.pvot.catalog.hub.rememberSnackbarSender
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.coreui.PvotErrorContent
import com.prauga.pvot.coreui.UiState
import com.prauga.pvot.designsystem.components.PvotPullToRefreshBox
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.PvotSkeleton
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
import com.prauga.pvot.designsystem.theme.PvotShapes
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(label: String, modifier: Modifier = Modifier) {
    val feed by FeedRepository.stories.collectAsState()
    var refreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val open = rememberLinkOpener()
    val say = rememberSnackbarSender()
    val refreshFailed = stringResource(R.string.home_refresh_failed)
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) { FeedRepository.load() }

    ScreenFrame(label, scrolled = rememberPvotTopBarCompact(listState), modifier = modifier) {
        PvotPullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = {
                refreshing = true
                scope.launch {
                    val refreshed = FeedRepository.refresh()
                    refreshing = false
                    if (!refreshed) say(refreshFailed)
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) {
            PvotScreen(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PvotScreenDefaults.contentPadding(top = PvotSpacing.S),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(TileGap),
            ) {
                item(key = "stories") {
                    val stories = (feed as? UiState.Success)?.data.orEmpty()
                    SideBySide(
                        gap = TileGap,
                        second = { HomeTiles(stories.drop(1), open, Modifier.pvotReveal(1)) },
                    ) {
                        LeadStory(
                            feed = feed,
                            onOpen = open,
                            onRetry = { scope.launch { FeedRepository.refresh() } },
                        )
                    }
                }
                item(key = "playground") {
                    Playground(Modifier.pvotReveal(2).padding(top = PvotSpacing.M))
                }
            }
        }
    }
}

@Composable
private fun LeadStory(
    feed: UiState<List<Story>>,
    onOpen: (String) -> Unit,
    onRetry: () -> Unit,
) {
    when (feed) {
        is UiState.Loading ->
            PvotSkeleton(
                modifier = Modifier.fillMaxWidth().height(HeroHeight.grownWithText()),
                shape = PvotShapes.Overlay,
            )
        is UiState.Error ->
            PvotErrorContent(
                title = stringResource(R.string.home_error_title),
                message = stringResource(R.string.home_error_message),
                onRetry = onRetry,
                modifier = Modifier.fillMaxWidth().padding(vertical = PvotSpacing.Section),
            )
        is UiState.Success -> {
            val lead = feed.data.firstOrNull()
            if (lead == null) {
                PvotEmptyContent(
                    message = stringResource(R.string.home_empty_title),
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                StoryHero(lead, onOpen, Modifier.pvotReveal(0))
            }
        }
    }
}
