// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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

internal val HeroHeight = 236.dp
private const val ECHO_ALPHA = 0.16f
private const val CHIP_ALPHA = 0.28f
private const val DOT_ALPHA = 0.4f
private const val SERIES_ALPHA = 0.85f

private val PartColors =
    listOf(TilePalette.Sky, TilePalette.Blue, TilePalette.Violet, TilePalette.Indigo)

/** The newest story, large; a series is a stack to swipe through, opening on its newest part. */
@Composable
internal fun StoryHero(story: Story, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val parts = story.parts
    val pager = rememberPagerState(initialPage = parts.lastIndex) { parts.size }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxWidth().height(HeroHeight.grownWithText()),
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
                        Modifier.size(6.dp)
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
        // One column, so a large text size pushes the chip and the words apart, never into each
        // other.
        Column(modifier = Modifier.fillMaxSize().padding(PvotSpacing.L)) {
            TileChip(
                text =
                    listOfNotNull(part.entry.category, formatDate(part.entry.published))
                        .joinToString(" · "),
            )
            Spacer(Modifier.weight(1f))
            Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS)) {
                if (story.series != null && part.number != null) {
                    Text(
                        text = stringResource(R.string.home_part, story.series, part.number),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = SERIES_ALPHA),
                    )
                }
                Text(
                    text = part.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = part.entry.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BoxScope.PartNumber(number: Int) {
    Text(
        text = number.toString(),
        modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-28).dp),
        fontSize = 190.sp,
        lineHeight = 190.sp,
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
