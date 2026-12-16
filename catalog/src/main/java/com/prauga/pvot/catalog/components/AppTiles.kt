// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.data.model.PvotApp
import com.prauga.pvot.designsystem.effects.pvotGlassRim
import com.prauga.pvot.designsystem.effects.pvotPressScale
import com.prauga.pvot.designsystem.theme.PvotSpacing

val TileGap: Dp = PvotSpacing.S

private const val FLIP_CAMERA_DISTANCE = 12f
private const val ECHO_TILT = -14f
private const val ECHO_ALPHA = 0.14f

private val TileCorner = 28.dp
private val TileShape = RoundedCornerShape(TileCorner)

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
    Tile(app, onOpen, Modifier.weight(1f).fillMaxHeight()) {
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
    val rotation = rememberTileFlip()
    val showsBack by remember { derivedStateOf { rotation.value > QUARTER_TURN } }
    val name = stringResource(app.title)
    val tagline = stringResource(app.tagline)
    Tile(
        app = app,
        onOpen = onOpen,
        modifier =
            Modifier.weight(1f)
                .fillMaxHeight()
                .graphicsLayer {
                    rotationX = rotation.value
                    cameraDistance = FLIP_CAMERA_DISTANCE * density
                }
                .semantics { contentDescription = "$name, $tagline" },
    ) {
        Box(Modifier.fillMaxSize().clearAndSetSemantics {}) {
            if (showsBack) {
                Text(
                    text = tagline,
                    modifier =
                        Modifier.fillMaxSize()
                            .graphicsLayer { rotationX = HALF_TURN }
                            .padding(PvotSpacing.L)
                            .wrapContentHeight(Alignment.Bottom),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                EchoGlyph(app, 150.dp)
                Glyph(app, 68.dp, Modifier.padding(PvotSpacing.L))
                TileName(app, Modifier.align(Alignment.BottomStart).padding(PvotSpacing.L))
            }
        }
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
    Tile(app, onOpen, Modifier.weight(1f).fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = PvotSpacing.L),
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Glyph(app, 36.dp)
            TileName(app, Modifier.weight(1f))
        }
    }
}

@Composable
private fun RowScope.SmallTiles(apps: List<PvotApp>, onOpen: (PvotApp) -> Unit) {
    Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        apps.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TileGap),
            ) {
                pair.forEach { app -> SmallTile(app, onOpen) }
            }
        }
    }
}

@Composable
private fun RowScope.SmallTile(app: PvotApp, onOpen: (PvotApp) -> Unit) {
    val name = stringResource(app.title)
    Tile(
        app = app,
        onOpen = onOpen,
        modifier = Modifier.weight(1f).fillMaxHeight().semantics { contentDescription = name },
    ) {
        Glyph(app, 40.dp, Modifier.align(Alignment.Center))
    }
}

@Composable
private fun Tile(
    app: PvotApp,
    onOpen: (PvotApp) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .pvotPressScale(interactionSource)
                .clip(TileShape)
                .background(Brush.linearGradient(listOf(app.colors.start, app.colors.end)))
                .pvotGlassRim(cornerRadius = TileCorner)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = { onOpen(app) },
                ),
        content = content,
    )
}

@Composable
private fun TileName(app: PvotApp, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(app.title),
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun Glyph(app: PvotApp, size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(app.icon),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}

/** The glyph again, large and faint, running off the tile's corner. */
@Composable
private fun BoxScope.EchoGlyph(app: PvotApp, size: Dp) {
    Image(
        painter = painterResource(app.icon),
        contentDescription = null,
        modifier =
            Modifier.align(Alignment.BottomEnd)
                .offset(x = size / 4, y = size / 4)
                .requiredSize(size)
                .graphicsLayer {
                    rotationZ = ECHO_TILT
                    alpha = ECHO_ALPHA
                },
    )
}
