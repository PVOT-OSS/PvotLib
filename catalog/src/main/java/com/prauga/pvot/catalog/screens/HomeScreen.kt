// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.HeroHeight
import com.prauga.pvot.catalog.components.HomeTiles
import com.prauga.pvot.catalog.components.Playground
import com.prauga.pvot.catalog.components.SideBySide
import com.prauga.pvot.catalog.components.StoryHero
import com.prauga.pvot.catalog.components.TileGap
import com.prauga.pvot.catalog.components.grownWithText
import com.prauga.pvot.catalog.components.rememberLinkOpener
import com.prauga.pvot.catalog.data.model.Story
import com.prauga.pvot.catalog.data.model.toStories
import com.prauga.pvot.catalog.data.repository.FeedRepository
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.coreui.PvotErrorContent
import com.prauga.pvot.coreui.UiState
import com.prauga.pvot.designsystem.components.PvotPullToRefreshBox
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotSkeleton
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.theme.PvotSpacing

@Composable
fun HomeScreen(label: String, modifier: Modifier = Modifier) {
    var feed by remember { mutableStateOf<UiState<List<Story>>>(UiState.Loading) }
    var refreshes by remember { mutableIntStateOf(0) }
    var refreshing by remember { mutableStateOf(false) }
    val open = rememberLinkOpener()

    LaunchedEffect(refreshes) {
        val loaded = FeedRepository.getFeedEntries()
        feed =
            loaded.fold(
                onSuccess = { UiState.Success(it.toStories()) },
                onFailure = { UiState.Error(it.message.orEmpty(), it) },
            )
        refreshing = false
    }

    PvotPullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = {
            refreshing = true
            refreshes++
        },
        modifier = modifier.fillMaxSize(),
    ) {
        PvotScreen(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            item {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            item {
                val stories = (feed as? UiState.Success)?.data.orEmpty()
                SideBySide(
                    gap = TileGap,
                    second = { HomeTiles(stories.drop(1), open, Modifier.pvotReveal(1)) },
                ) {
                    LeadStory(
                        feed = feed,
                        onOpen = open,
                        onRetry = {
                            feed = UiState.Loading
                            refreshes++
                        },
                    )
                }
            }
            item { Playground(Modifier.pvotReveal(2).padding(top = PvotSpacing.M)) }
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
                shape = RoundedCornerShape(28.dp),
            )
        is UiState.Error ->
            PvotErrorContent(
                title = stringResource(R.string.home_error_title),
                message = stringResource(R.string.home_error_message),
                onRetry = onRetry,
                modifier = Modifier.fillMaxWidth(),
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
