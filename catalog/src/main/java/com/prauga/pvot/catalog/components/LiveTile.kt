// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.prauga.pvot.catalog.data.model.TileColors
import com.prauga.pvot.designsystem.theme.PvotSpacing

private const val FLIP_CAMERA_DISTANCE = 12f

/** A tile that turns over now and then to show its [back]; TalkBack always reads [description]. */
@Composable
internal fun LiveTile(
    colors: TileColors,
    description: String,
    onClick: () -> Unit,
    back: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    front: @Composable BoxScope.() -> Unit,
) {
    val rotation = rememberTileFlip()
    val showsBack by remember { derivedStateOf { rotation.value > QUARTER_TURN } }
    Tile(
        colors = colors,
        onClick = onClick,
        modifier =
            modifier
                .graphicsLayer {
                    rotationX = rotation.value
                    cameraDistance = FLIP_CAMERA_DISTANCE * density
                }
                .semantics { contentDescription = description },
    ) {
        if (showsBack) {
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .clearAndSetSemantics {}
                        .graphicsLayer { rotationX = HALF_TURN },
                content = back,
            )
        } else {
            Box(Modifier.fillMaxSize().clearAndSetSemantics {}, content = front)
        }
    }
}

/** What a tile says on its back. */
@Composable
internal fun TileNote(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier =
            modifier.fillMaxSize().padding(PvotSpacing.M).wrapContentHeight(Alignment.Bottom),
        style = style,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        overflow = TextOverflow.Ellipsis,
    )
}
