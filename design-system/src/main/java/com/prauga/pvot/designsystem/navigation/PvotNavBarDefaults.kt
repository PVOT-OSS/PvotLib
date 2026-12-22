// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.navigation

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.effects.PvotGlassDefaults
import com.prauga.pvot.designsystem.theme.PvotAccent
import com.prauga.pvot.designsystem.theme.PvotColorScheme
import com.prauga.pvot.designsystem.theme.PvotSpacing

/** Defaults for [PvotNavBar] and its items. */
public object PvotNavBarDefaults {

    /** Padding either side of an expanded item's content. */
    public val ItemHorizontalPadding: Dp = PvotSpacing.L

    /** Gap between an item's icon and its label. */
    public val IconTextGap: Dp = PvotSpacing.S

    /** How much wider and taller than the item under it the lens is while a drag holds it. */
    public val LensGrow: DpSize = DpSize(24.dp, 16.dp)

    /** Start of the brand gradient behind a selected item. */
    public val GradientStart: Color = PvotAccent.Default.main
    /** End of the brand gradient behind a selected item. */
    public val GradientEnd: Color = PvotAccent.Default.partner
    /** Fill behind an unselected item; none, so only the selected item is marked. */
    public val CollapsedChipColor: Color = Color.Transparent
    /** Fill behind the bar itself. */
    public val ContainerColor: Color = PvotColorScheme.surfaceVariant
    /** Icon and label color of a selected item. */
    public val IconSelectedColor: Color = Color.White
    /** Icon color of an unselected item. */
    public val IconUnselectedColor: Color = PvotColorScheme.onSurfaceVariant
    /** Ripple drawn over an item while it is pressed. */
    public val RippleColor: Color = Color.White.copy(alpha = 0.25f)

    /** How much lighter than the bar the lens is while a finger scrubs along the tabs. */
    public const val ScrubLensAlpha: Float = PvotGlassDefaults.HeldLensAlpha

    /** How much wider than its tab the lens grows while a finger scrubs. */
    public val ScrubLensGrow: Dp = 10.dp

    /** How much taller than the pill the lens grows while a finger scrubs. */
    public val ScrubLensRise: Dp = 4.dp

    /** How long a finger rests on the bar before it starts scrubbing without sliding. */
    public const val ScrubHoldMillis: Long = 260L

    /** How much the icon under the lens swells while scrubbing. */
    public const val ScrubIconSwell: Float = 0.1f

    /** The icons' scale in the compact bar. */
    public const val CompactIconScale: Float = 0.9f

    /** How far content scrolls in one direction before the bar changes form. */
    public val CompactThreshold: Dp = 24.dp

    /** The brand gradient behind a selected item. */
    public val Gradient: Brush = Brush.horizontalGradient(listOf(GradientStart, GradientEnd))

    /** Nav bar colors on the brand palette, each overridable. */
    public fun colors(
        gradient: Brush = Gradient,
        collapsedChipColor: Color = CollapsedChipColor,
        containerColor: Color = ContainerColor,
        iconSelectedColor: Color = IconSelectedColor,
        iconUnselectedColor: Color = IconUnselectedColor,
        rippleColor: Color = RippleColor,
    ): PvotNavBarColors =
        PvotNavBarColors(
            gradient = gradient,
            collapsedChipColor = collapsedChipColor,
            containerColor = containerColor,
            iconSelectedColor = iconSelectedColor,
            iconUnselectedColor = iconUnselectedColor,
            rippleColor = rippleColor,
        )

    /**
     * Nav bar colors derived from [colorScheme]: a translucent pill tinted with the accent behind a
     * selected icon drawn in the accent itself.
     */
    public fun colors(colorScheme: ColorScheme): PvotNavBarColors {
        val pill = colorScheme.primary.copy(alpha = SELECTED_PILL_ALPHA)
        return PvotNavBarColors(
            gradient = SolidColor(pill),
            collapsedChipColor = Color.Transparent,
            containerColor = colorScheme.surfaceContainerHigh,
            iconSelectedColor = colorScheme.primary,
            iconUnselectedColor = colorScheme.onSurfaceVariant,
            rippleColor = colorScheme.primary.copy(alpha = RIPPLE_ALPHA),
            highlightColor = pill,
            iconHighlightedColor = colorScheme.primary,
        )
    }

    /**
     * Nav bar colors derived from the theme's color scheme, so they follow light, dark and dynamic
     * color.
     */
    @Composable public fun themeColors(): PvotNavBarColors = colors(MaterialTheme.colorScheme)

    /**
     * Nav bar colors for a bar drawn as glass: the [themeColors] selected item over a clear bar,
     * with unselected icons in the theme's content color and no chip behind them.
     */
    @Composable
    public fun glassColors(): PvotNavBarColors {
        val onSurface = MaterialTheme.colorScheme.onSurface
        return themeColors()
            .copy(
                collapsedChipColor = Color.Transparent,
                containerColor = Color.Transparent,
                iconUnselectedColor = onSurface,
                rippleColor = onSurface.copy(alpha = 0.12f),
            )
    }
}

private const val SELECTED_PILL_ALPHA = 0.28f
private const val RIPPLE_ALPHA = 0.12f
