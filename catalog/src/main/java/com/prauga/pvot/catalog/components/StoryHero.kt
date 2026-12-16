// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.data.model.Story
import com.prauga.pvot.catalog.data.model.StoryPart
import com.prauga.pvot.catalog.data.model.TilePalette
import com.prauga.pvot.designsystem.theme.PvotShapes
import com.prauga.pvot.designsystem.theme.PvotSpacing

private val HeroHeight = 420.dp
private const val ECHO_ALPHA = 0.16f
private const val CHIP_ALPHA = 0.28f
private const val DOT_ALPHA = 0.4f

private val PartColors =
    listOf(TilePalette.Sky, TilePalette.Blue, TilePalette.Violet, TilePalette.Indigo)

/** The newest story, large; a series is a stack to swipe through, opening on its newest part. */
@Composable
internal fun StoryHero(story: Story, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val parts = story.parts
    val pager = rememberPagerState(initialPage = parts.lastIndex) { parts.size }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PvotSpacing.M)) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxWidth().height(HeroHeight),
            pageSpacing = TileGap,
        ) { page ->
            StoryPage(story, parts[page], page, onOpen)
        }
        if (parts.size > 1) {
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
            ) {
                repeat(parts.size) { index ->
                    val color = MaterialTheme.colorScheme.primary
                    Box(
                        Modifier.size(8.dp)
                            .background(
                                if (index == pager.currentPage) color
                                else color.copy(alpha = DOT_ALPHA),
                                PvotShapes.Pill,
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryPage(story: Story, part: StoryPart, page: Int, onOpen: (String) -> Unit) {
    val fromLast = story.parts.lastIndex - page
    val colors = PartColors[PartColors.lastIndex - fromLast % PartColors.size]
    Tile(colors, { onOpen(part.entry.link) }, Modifier.fillMaxSize()) {
        if (part.number != null) PartNumber(part.number)
        TileChip(
            text = part.entry.category ?: stringResource(R.string.home_latest),
            modifier = Modifier.padding(PvotSpacing.L),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(PvotSpacing.L),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
        ) {
            if (story.series != null && part.number != null) {
                Text(
                    text = stringResource(R.string.home_part, story.series, part.number),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
            Text(
                text = part.title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = part.entry.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatDate(part.entry.published),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun BoxScope.PartNumber(number: Int) {
    Text(
        text = number.toString(),
        modifier = Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-56).dp),
        fontSize = 300.sp,
        lineHeight = 300.sp,
        fontWeight = FontWeight.Black,
        color = Color.White.copy(alpha = ECHO_ALPHA),
    )
}

/** A small label on a tile, dark enough to read over its light corner. */
@Composable
internal fun TileChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier =
            modifier
                .background(Color.Black.copy(alpha = CHIP_ALPHA), PvotShapes.Pill)
                .padding(horizontal = PvotSpacing.M, vertical = PvotSpacing.XS),
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        maxLines = 1,
    )
}
