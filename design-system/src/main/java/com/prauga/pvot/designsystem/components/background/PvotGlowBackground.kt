// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.background

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.prauga.pvot.designsystem.motion.PvotDurations
import kotlin.math.sin

/** Defaults for [PvotGlowBackground]. */
public object PvotGlowBackgroundDefaults {
    /** How strong the accent's pool of light is at its centre. */
    public const val PrimaryAlpha: Float = 0.42f

    /** How strong the partner's pool of light is at its centre. */
    public const val SecondaryAlpha: Float = 0.32f

    /** How far each pool reaches, as a share of the screen's width. */
    public const val Reach: Float = 1.05f

    /** How far down the screen the glow can reach, as a share of its height, before it is gone. */
    public const val MaxDepth: Float = 0.55f

    /** How much each pool swells and drifts during a breath, as a share of its reach. */
    public const val Breath: Float = 0.08f
}

/**
 * The Pvot background: the theme's near-neutral ground with a soft light in the accent and its
 * partner at the top of the screen, fading to plain ground well before the middle.
 *
 * This is the light the glass is lit by. Glass at the top of a screen (the top bar, the first
 * cards) frosts it into a gentle wash of colour; everything below sits on the calm ground. The
 * light breathes very slowly, so a still screen feels alive without anything moving you would
 * notice, and stands still when animations are off or the device asks for less glass.
 *
 * [PvotScreenScaffold][com.prauga.pvot.designsystem.components.PvotScreenScaffold] draws it by
 * default; put it inside a glass backdrop, under the content, when building a screen by hand.
 *
 * @param modifier Modifier for the background; give it the size to fill
 * @param primary The colour of the larger pool, at the top start
 * @param secondary The colour of the smaller pool, at the top end
 * @param base The ground under the light, the screen's background
 * @param motion How the light moves; [PvotBackgroundMotion.Still] holds it at rest
 */
@Composable
public fun PvotGlowBackground(
    modifier: Modifier = Modifier,
    primary: Color = MaterialTheme.colorScheme.primary,
    secondary: Color = MaterialTheme.colorScheme.secondary,
    base: Color = MaterialTheme.colorScheme.background,
    motion: PvotBackgroundMotion = PvotBackgroundDefaults.motion(),
) {
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(motion) {
        if (motion == PvotBackgroundMotion.Still) {
            phase = 0f
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                PvotBackgroundDefaults.stepPhase(
                        now,
                        start,
                        last,
                        PvotBackgroundDefaults.SlowFrameMillis,
                        PvotDurations.GlowBreath,
                    )
                    ?.let {
                        last = now
                        phase = it
                    }
            }
        }
    }
    Canvas(modifier) {
        drawRect(base)
        val d = PvotGlowBackgroundDefaults
        val breath = sin(phase)
        pool(
            primary.copy(alpha = primary.alpha * d.PrimaryAlpha),
            Offset(size.width * (0.12f + 0.04f * breath), 0f),
            size.width * d.Reach * (1f + d.Breath * breath),
        )
        pool(
            secondary.copy(alpha = secondary.alpha * d.SecondaryAlpha),
            Offset(size.width * (0.92f - 0.04f * breath), size.height * 0.04f),
            size.width * d.Reach * 0.8f * (1f - d.Breath * breath),
        )
    }
}

private fun DrawScope.pool(color: Color, center: Offset, reach: Float) {
    val radius = reach.coerceAtMost(size.height * PvotGlowBackgroundDefaults.MaxDepth)
    drawCircle(
        brush =
            Brush.radialGradient(
                0f to color,
                0.45f to color.copy(alpha = color.alpha * 0.45f),
                1f to color.copy(alpha = 0f),
                center = center,
                radius = radius,
            ),
        radius = radius,
        center = center,
    )
}
