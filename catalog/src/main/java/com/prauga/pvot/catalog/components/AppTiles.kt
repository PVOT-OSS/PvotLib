// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prauga.pvot.catalog.data.model.PvotApp
import com.prauga.pvot.designsystem.theme.PvotSpacing

private val StripNameSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 16.sp)

val TileGap: Dp = PvotSpacing.S

/** One [block] of tiles, twice as wide as it is tall, filled with [apps] in order. */
@Composable
fun AppTileBlock(
    block: TileBlock,
    apps: List<PvotApp>,
    onOpen: (PvotApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().aspectRatio(2f),
        horizontalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        when (block) {
            TileBlock.Wide -> WideTile(apps.first(), onOpen)
            TileBlock.Pair -> apps.forEach { MediumTile(it, onOpen) }
            TileBlock.MediumThenStrips -> {
                MediumTile(apps.first(), onOpen)
                Strips(apps.drop(1), onOpen)
            }
            TileBlock.StripsThenMedium -> {
                Strips(apps.dropLast(1), onOpen)
                MediumTile(apps.last(), onOpen)
            }
            TileBlock.MediumThenMixed -> {
                MediumTile(apps.first(), onOpen)
                MixedTiles(apps.drop(1), onOpen)
            }
            TileBlock.MixedThenMedium -> {
                MixedTiles(apps.dropLast(1), onOpen)
                MediumTile(apps.last(), onOpen)
            }
            TileBlock.MediumThenSmall -> {
                MediumTile(apps.first(), onOpen)
                SmallTiles(apps.drop(1), onOpen)
            }
            TileBlock.SmallThenMedium -> {
                SmallTiles(apps.dropLast(1), onOpen)
                MediumTile(apps.last(), onOpen)
            }
        }
    }
}

@Composable
private fun RowScope.WideTile(app: PvotApp, onOpen: (PvotApp) -> Unit) {
    Tile(app.colors, { onOpen(app) }, Modifier.weight(1f).fillMaxHeight()) {
        EchoGlyph(app, 260.dp)
        Row(
            modifier = Modifier.fillMaxSize().padding(PvotSpacing.L),
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.L),
        ) {
            Column(
                modifier = Modifier.weight(1f).align(Alignment.Bottom),
                verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
            ) {
                Text(
                    text = stringResource(app.title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(app.tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Glyph(app, 104.dp)
        }
    }
}

@Composable
private fun RowScope.MediumTile(app: PvotApp, onOpen: (PvotApp) -> Unit) {
    val tagline = stringResource(app.tagline)
    LiveTile(
        colors = app.colors,
        description = "${stringResource(app.title)}, $tagline",
        onClick = { onOpen(app) },
        modifier = Modifier.weight(1f).fillMaxHeight(),
        back = { TileNote(tagline, MaterialTheme.typography.titleLarge) },
    ) {
        EchoGlyph(app, 150.dp)
        Glyph(app, 68.dp, Modifier.padding(PvotSpacing.L))
        TileName(app, Modifier.align(Alignment.BottomStart).padding(PvotSpacing.L))
    }
}

@Composable
private fun RowScope.Strips(apps: List<PvotApp>, onOpen: (PvotApp) -> Unit) {
    Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        apps.forEach { StripTile(it, onOpen) }
    }
}

@Composable
private fun ColumnScope.StripTile(app: PvotApp, onOpen: (PvotApp) -> Unit) {
    Tile(app.colors, { onOpen(app) }, Modifier.weight(1f).fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = PvotSpacing.M),
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Glyph(app, 36.dp)
            Text(
                text = stringResource(app.title),
                modifier = Modifier.weight(1f),
                color = Color.White,
                autoSize = StripNameSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun RowScope.SmallTiles(apps: List<PvotApp>, onOpen: (PvotApp) -> Unit) {
    Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        apps.chunked(2).forEach { SmallPair(it, onOpen) }
    }
}

@Composable
private fun RowScope.MixedTiles(apps: List<PvotApp>, onOpen: (PvotApp) -> Unit) {
    Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        StripTile(apps.first(), onOpen)
        SmallPair(apps.drop(1), onOpen)
    }
}

@Composable
private fun ColumnScope.SmallPair(apps: List<PvotApp>, onOpen: (PvotApp) -> Unit) {
    Row(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        apps.forEach { SmallTile(it, onOpen) }
    }
}

@Composable
private fun RowScope.SmallTile(app: PvotApp, onOpen: (PvotApp) -> Unit) {
    val name = stringResource(app.title)
    Tile(
        colors = app.colors,
        onClick = { onOpen(app) },
        modifier = Modifier.weight(1f).fillMaxHeight().semantics { contentDescription = name },
    ) {
        Glyph(app, 40.dp, Modifier.align(Alignment.Center))
    }
}
