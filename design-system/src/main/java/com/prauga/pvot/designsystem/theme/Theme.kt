// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

/**
 * The Pvot color scheme for [accent].
 *
 * Pvot is dark only. The background and surfaces are near-neutral greys with a faint tint of the
 * accent, so a blue app reads a little cool and an orange one a little warm, but no surface ever
 * turns into the accent. The accent itself fills `primary`; its partner fills `secondary`; its soft
 * tone fills `tertiary`. Containers mix each hue into the base surface.
 *
 * @param accent The accent to derive the scheme from
 */
public fun pvotColorScheme(accent: PvotAccent = PvotAccent.Default): ColorScheme {
    val n = PvotNeutrals
    val main = accent.main
    val surface = n.Container.tint(main, n.SurfaceTint)
    fun surfaceOf(c: Color) = c.tint(main, n.SurfaceTint)
    fun onFill(c: Color) = lerp(c, Color.Black, n.OnFillDarken)
    return darkColorScheme(
        primary = main,
        onPrimary = accent.onMain,
        primaryContainer = lerp(surface, main, n.ContainerMix),
        onPrimaryContainer = accent.soft,
        inversePrimary = onFill(main),
        secondary = accent.partner,
        onSecondary = onFill(accent.partner),
        secondaryContainer = lerp(surface, accent.partner, n.PartnerContainerMix),
        onSecondaryContainer = lerp(accent.partner, Color.White, n.PartnerSoften),
        tertiary = accent.soft,
        onTertiary = accent.onMain,
        tertiaryContainer = lerp(surface, accent.soft, n.SoftContainerMix),
        onTertiaryContainer = accent.soft,
        error = PvotError,
        onError = PvotOnError,
        errorContainer = lerp(surface, PvotError, n.ContainerMix),
        onErrorContainer = PvotOnErrorContainer,
        background = n.Background.tint(main, n.BackgroundTint),
        onBackground = n.Content.tint(main, n.ContentTint),
        surface = n.Background.tint(main, n.BackgroundTint),
        onSurface = n.Content.tint(main, n.ContentTint),
        surfaceVariant = surfaceOf(n.ContainerHigh),
        onSurfaceVariant = n.ContentVariant.tint(main, n.ContentVariantTint),
        surfaceTint = main,
        inverseSurface = n.Content.tint(main, n.ContentTint),
        inverseOnSurface = surface,
        outline = n.Outline.tint(main, n.OutlineTint),
        outlineVariant = n.OutlineVariant.tint(main, n.OutlineTint),
        scrim = PvotScrim,
        surfaceBright = surfaceOf(n.Bright),
        surfaceDim = n.Background.tint(main, n.BackgroundTint),
        surfaceContainerLowest = surfaceOf(n.ContainerLowest),
        surfaceContainerLow = surfaceOf(n.ContainerLow),
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceOf(n.ContainerHigh),
        surfaceContainerHighest = surfaceOf(n.ContainerHighest),
    )
}

/** The Pvot color scheme for the default accent, [PvotAccent.Lilac]. */
public val PvotColorScheme: ColorScheme = pvotColorScheme(PvotAccent.Default)

/**
 * Accessor for the Pvot design system values in scope, alongside [MaterialTheme].
 *
 * Component parameters default to these, so read them here when you need a value outside a
 * component, or to derive one.
 */
public object PvotTheme {
    /** Whether the platform's dynamic colors are in effect. */
    public val isDynamicColor: Boolean
        @Composable get() = LocalPvotDynamicColor.current

    /** The success and warning roles in scope, alongside `MaterialTheme.colorScheme`. */
    public val extendedColors: PvotExtendedColors
        @Composable get() = LocalPvotExtendedColors.current

    /** The accent in scope, the one the color scheme was derived from. */
    public val accent: PvotAccent
        @Composable get() = LocalPvotAccent.current
}

internal val LocalPvotDynamicColor = staticCompositionLocalOf { false }

/**
 * The house curve, a fast start that settles softly. It lives here, below motion, so the theme can
 * ease an accent change; `PvotMotion.Settle` is this same curve.
 */
internal val SettleEasing: Easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/** How long an accent change takes to ease across the scheme; `PvotDurations.ThemeChange`. */
internal const val ThemeChangeMillis: Int = 420

internal val LocalPvotAccent = staticCompositionLocalOf { PvotAccent.Default }

/** Defaults for [PvotAppTheme]. */
public object PvotThemeDefaults {

    /** Whether the platform can supply a dynamic color scheme. */
    public val isDynamicColorSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** Whether [dynamicColor] will actually take effect on this device. */
    public fun usingDynamicColor(dynamicColor: Boolean): Boolean =
        dynamicColor && isDynamicColorSupported

    /**
     * The platform's wallpaper-derived dark scheme when [dynamicColor] is on and the platform
     * supports it, and the Pvot scheme for [accent] otherwise.
     *
     * @param accent The accent to derive the Pvot scheme from
     * @param dynamicColor Whether to prefer the platform's dynamic colors
     */
    @Composable
    public fun colorScheme(
        accent: PvotAccent = PvotAccent.Default,
        dynamicColor: Boolean = false,
    ): ColorScheme =
        if (usingDynamicColor(dynamicColor)) dynamicDarkColorScheme(LocalContext.current)
        else pvotColorScheme(accent)

    /**
     * The success and warning roles. They keep the Pvot hues under every accent and dynamic color.
     */
    public fun extendedColors(): PvotExtendedColors = PvotDefaultExtendedColors
}

/**
 * Applies the Pvot design system to [content].
 *
 * Pvot is dark only: there is no light arrangement to choose. Pick an [accent] and the whole scheme
 * is derived from it; change it at run time and every role eases to the new hue. Wraps
 * [MaterialTheme] and additionally provides the accent and whether dynamic color is in effect,
 * which Pvot components read for their defaults:
 * ```
 * PvotAppTheme(accent = PvotAccent.Teal) {
 *     PvotScreenScaffold(bottomBar = { PvotNavBar(selectedTab, onTabClick, tabs) }) { ... }
 * }
 * ```
 *
 * @param accent The accent the scheme is derived from
 * @param dynamicColor Whether to prefer the platform's wallpaper-derived colors
 * @param colorScheme The Material color scheme to apply
 * @param typography The Material type scale to apply
 * @param extendedColors The success and warning roles, read through [PvotTheme.extendedColors]
 * @param animateChanges Whether a change of [colorScheme] eases to the new colors instead of
 *   snapping
 */
@Composable
public fun PvotAppTheme(
    accent: PvotAccent = PvotAccent.Default,
    dynamicColor: Boolean = false,
    colorScheme: ColorScheme = PvotThemeDefaults.colorScheme(accent, dynamicColor),
    typography: Typography = PvotTypography,
    extendedColors: PvotExtendedColors = PvotThemeDefaults.extendedColors(),
    animateChanges: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scheme = if (animateChanges) animated(colorScheme) else colorScheme
    CompositionLocalProvider(
        LocalPvotDynamicColor provides PvotThemeDefaults.usingDynamicColor(dynamicColor),
        LocalPvotExtendedColors provides extendedColors,
        LocalPvotAccent provides accent,
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

@Composable
private fun animated(target: ColorScheme): ColorScheme {
    @Composable
    fun Color.eased(): Color =
        animateColorAsState(
                this,
                tween(ThemeChangeMillis, easing = SettleEasing),
                label = "pvotScheme",
            )
            .value
    return target.copy(
        primary = target.primary.eased(),
        onPrimary = target.onPrimary.eased(),
        primaryContainer = target.primaryContainer.eased(),
        onPrimaryContainer = target.onPrimaryContainer.eased(),
        inversePrimary = target.inversePrimary.eased(),
        secondary = target.secondary.eased(),
        onSecondary = target.onSecondary.eased(),
        secondaryContainer = target.secondaryContainer.eased(),
        onSecondaryContainer = target.onSecondaryContainer.eased(),
        tertiary = target.tertiary.eased(),
        onTertiary = target.onTertiary.eased(),
        tertiaryContainer = target.tertiaryContainer.eased(),
        onTertiaryContainer = target.onTertiaryContainer.eased(),
        background = target.background.eased(),
        onBackground = target.onBackground.eased(),
        surface = target.surface.eased(),
        onSurface = target.onSurface.eased(),
        surfaceVariant = target.surfaceVariant.eased(),
        onSurfaceVariant = target.onSurfaceVariant.eased(),
        surfaceTint = target.surfaceTint.eased(),
        inverseSurface = target.inverseSurface.eased(),
        inverseOnSurface = target.inverseOnSurface.eased(),
        errorContainer = target.errorContainer.eased(),
        outline = target.outline.eased(),
        outlineVariant = target.outlineVariant.eased(),
        surfaceBright = target.surfaceBright.eased(),
        surfaceDim = target.surfaceDim.eased(),
        surfaceContainerLowest = target.surfaceContainerLowest.eased(),
        surfaceContainerLow = target.surfaceContainerLow.eased(),
        surfaceContainer = target.surfaceContainer.eased(),
        surfaceContainerHigh = target.surfaceContainerHigh.eased(),
        surfaceContainerHighest = target.surfaceContainerHighest.eased(),
    )
}
