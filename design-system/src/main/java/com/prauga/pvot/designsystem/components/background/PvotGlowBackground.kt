// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.background

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Defaults for [PvotGlowBackground]. */
public object PvotGlowBackgroundDefaults {
    /** How much of the accent tints the very top of the screen. */
    public const val TopAlpha: Float = 0.27f

    /**
     * How far down the tint reaches, from the top edge. A fixed length rather than a share of the
     * screen, so it is the same height on every screen and every device.
     */
    public val Depth: Dp = 420.dp
}

/**
 * The Pvot background: the theme's near-neutral ground with one tint of the accent at the top of
 * the screen, easing out to plain ground well before the middle.
 *
 * It is a single hue in a single straight fall: no pools, no second colour, nothing that moves.
 * That keeps every screen identical at the top and lets the content and the glass over it carry the
 * personality. Glass at the top of a screen (the top bar, the first cards) frosts the tint into a
 * quiet wash; everything below sits on calm ground.
 *
 * [PvotScreenScaffold][com.prauga.pvot.designsystem.components.PvotScreenScaffold] draws it by
 * default; put it inside a glass backdrop, under the content, when building a screen by hand.
 *
 * @param modifier Modifier for the background; give it the size to fill
 * @param tint The colour at the top, the accent by default
 * @param base The ground under the tint, the screen's background
 * @param depth How far down the tint reaches
 */
@Composable
public fun PvotGlowBackground(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    base: Color = MaterialTheme.colorScheme.background,
    depth: Dp = PvotGlowBackgroundDefaults.Depth,
) {
    Canvas(modifier) {
        drawRect(base)
        val end = depth.toPx().coerceAtMost(size.height)
        val top = tint.alpha * PvotGlowBackgroundDefaults.TopAlpha
        // Several stops, eased: a straight two-stop fall shows as a band edge on a dark screen.
        drawRect(
            brush =
                Brush.verticalGradient(
                    0f to tint.copy(alpha = top),
                    MidStop to tint.copy(alpha = top * MidFade),
                    LateStop to tint.copy(alpha = top * LateFade),
                    1f to tint.copy(alpha = 0f),
                    startY = 0f,
                    endY = end,
                ),
            size = Size(size.width, end),
        )
    }
}

private const val MidStop = 0.35f
private const val MidFade = 0.6f
private const val LateStop = 0.7f
private const val LateFade = 0.2f
