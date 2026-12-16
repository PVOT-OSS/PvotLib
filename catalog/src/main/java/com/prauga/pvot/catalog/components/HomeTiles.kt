// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.BuildConfig
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.data.model.PvotApp
import com.prauga.pvot.catalog.data.model.Story
import com.prauga.pvot.catalog.data.model.TileColors
import com.prauga.pvot.catalog.data.model.TilePalette
import com.prauga.pvot.catalog.utils.Constants
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.FormatStyle
import java.util.concurrent.TimeUnit

private val StoryColors = listOf(TilePalette.Blue, TilePalette.Violet, TilePalette.Teal)
private const val WIDE_RATIO = 2f

/** One of the published apps, a different one each day. */
@Composable
internal fun AppOfTheDay(onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val app = remember {
        val day = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        PvotApp.entries[(day % PvotApp.entries.size).toInt()]
    }
    Tile(app.colors, { onOpen(app.storeUrl) }, modifier.fillMaxWidth().aspectRatio(WIDE_RATIO)) {
        EchoGlyph(app, 240.dp)
        Glyph(app, 72.dp, Modifier.align(Alignment.TopEnd).padding(PvotSpacing.L))
        TileChip(stringResource(R.string.home_app_of_the_day), Modifier.padding(PvotSpacing.L))
        TileText(
            title = stringResource(app.title),
            text = stringResource(app.tagline),
            large = true,
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

/** The stories after the first, and what is new in the library, two to a row. */
@Composable
internal fun MoreTiles(
    stories: List<Story>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tiles: List<Story?> = stories + null
    Column(modifier, verticalArrangement = Arrangement.spacedBy(TileGap)) {
        tiles.chunked(2).forEachIndexed { row, pair ->
            Row(
                modifier = Modifier.fillMaxWidth().aspectRatio(WIDE_RATIO),
                horizontalArrangement = Arrangement.spacedBy(TileGap),
            ) {
                pair.forEach { story ->
                    if (story == null) LibraryNews(onOpen)
                    else StoryTile(story, StoryColors[row % StoryColors.size], onOpen)
                }
            }
        }
    }
}

@Composable
private fun RowScope.StoryTile(story: Story, colors: TileColors, onOpen: (String) -> Unit) {
    val newest = story.parts.last()
    Tile(colors, { onOpen(newest.entry.link) }, Modifier.weight(1f).fillMaxHeight()) {
        TileText(
            title = story.series ?: newest.title,
            text = newest.entry.category ?: formatDate(newest.entry.published),
            large = false,
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

@Composable
private fun RowScope.LibraryNews(onOpen: (String) -> Unit) {
    Tile(
        TilePalette.Indigo,
        { onOpen(Constants.RELEASE_NOTES_URL) },
        Modifier.weight(1f).fillMaxHeight(),
    ) {
        TileText(
            title = stringResource(R.string.home_whats_new),
            text = stringResource(R.string.home_library_version, BuildConfig.VERSION_NAME),
            large = false,
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

@Composable
private fun TileText(title: String, text: String, large: Boolean, modifier: Modifier = Modifier) {
    val type = MaterialTheme.typography
    Column(
        modifier = modifier.fillMaxWidth().padding(PvotSpacing.L),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
    ) {
        Text(
            text = title,
            style = if (large) type.headlineMedium else type.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = if (large) 1 else 4,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = text,
            style = if (large) type.bodyLarge else type.labelMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal fun formatDate(isoDate: String): String =
    try {
        ZonedDateTime.parse(isoDate).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    } catch (_: DateTimeParseException) {
        isoDate
    }
