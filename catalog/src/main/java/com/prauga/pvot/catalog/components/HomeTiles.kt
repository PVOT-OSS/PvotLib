// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
private val TileHeight = 148.dp
private val StripHeight = 80.dp

/** Today's app, the stories after the first and the library's news, two to a row. */
@Composable
internal fun HomeTiles(
    stories: List<Story>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = (listOf(HomeTile.App) + stories.map(HomeTile::Post) + HomeTile.News).chunked(2)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(TileGap)) {
        rows.forEachIndexed { index, row ->
            val height = if (row.size == 1) StripHeight else TileHeight
            Row(
                modifier = Modifier.fillMaxWidth().height(height.grownWithText()),
                horizontalArrangement = Arrangement.spacedBy(TileGap),
            ) {
                row.forEach { tile ->
                    when (tile) {
                        HomeTile.App -> AppOfTheDay(onOpen)
                        HomeTile.News -> LibraryNews(onOpen)
                        is HomeTile.Post ->
                            StoryTile(tile.story, StoryColors[index % StoryColors.size], onOpen)
                    }
                }
            }
        }
    }
}

private sealed interface HomeTile {
    data object App : HomeTile

    data object News : HomeTile

    data class Post(val story: Story) : HomeTile
}

/** One of the published apps, a different one each day. */
@Composable
private fun RowScope.AppOfTheDay(onOpen: (String) -> Unit) {
    val app = remember {
        val day = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        PvotApp.entries[(day % PvotApp.entries.size).toInt()]
    }
    Tile(app.colors, { onOpen(app.storeUrl) }, Modifier.weight(1f).fillMaxHeight()) {
        EchoGlyph(app, 130.dp)
        Glyph(app, 44.dp, Modifier.padding(PvotSpacing.L))
        TileText(
            title = stringResource(app.title),
            text = stringResource(R.string.home_app_of_the_day),
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

@Composable
private fun RowScope.StoryTile(story: Story, colors: TileColors, onOpen: (String) -> Unit) {
    val newest = story.parts.last()
    Tile(colors, { onOpen(newest.entry.link) }, Modifier.weight(1f).fillMaxHeight()) {
        TileText(
            title = story.series ?: newest.title,
            text = newest.entry.category ?: formatDate(newest.entry.published),
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

@Composable
private fun RowScope.LibraryNews(onOpen: (String) -> Unit) {
    Tile(
        colors = TilePalette.Ink,
        onClick = { onOpen(Constants.RELEASE_NOTES_URL) },
        modifier = Modifier.weight(1f).fillMaxHeight(),
    ) {
        TileText(
            title = stringResource(R.string.home_whats_new),
            text = stringResource(R.string.home_library_version, BuildConfig.VERSION_NAME),
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

@Composable
private fun TileText(title: String, text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(PvotSpacing.L),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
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
