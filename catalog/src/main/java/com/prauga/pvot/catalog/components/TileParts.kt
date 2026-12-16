// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.data.model.PvotApp
import com.prauga.pvot.catalog.data.model.TileColors
import com.prauga.pvot.designsystem.effects.pvotGlassRim
import com.prauga.pvot.designsystem.effects.pvotPressScale

private const val ECHO_TILT = -14f
private const val ECHO_ALPHA = 0.14f

private val TileCorner = 28.dp
private val TileShape = RoundedCornerShape(TileCorner)

@Composable
internal fun Tile(
    colors: TileColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .pvotPressScale(interactionSource)
                .clip(TileShape)
                .background(Brush.linearGradient(listOf(colors.start, colors.end)))
                .pvotGlassRim(cornerRadius = TileCorner)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ),
        content = content,
    )
}

@Composable
internal fun TileName(app: PvotApp, modifier: Modifier = Modifier) {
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
internal fun Glyph(app: PvotApp, size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(app.icon),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}

/** The glyph again, large and faint, running off the tile's corner. */
@Composable
internal fun BoxScope.EchoGlyph(app: PvotApp, size: Dp) {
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
