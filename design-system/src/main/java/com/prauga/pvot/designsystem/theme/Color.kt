// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * One accent of the Pvot palette: the hue an app is recognised by.
 *
 * Pvot is dark only. Its surfaces are near-neutral greys that take a faint tint from the accent,
 * and colour lives in a few places: the selected tab, the thumb and fill of a control, the glow
 * behind the glass at the top of a screen. Every accent is a vivid pastel: lifted toward light at
 * nearly the most chroma the screen can show there, so each passes the same contrast on the same
 * surfaces and an app can switch accents freely.
 *
 * Pick one of the [Presets] and hand it to `PvotAppTheme(accent = ...)`; the whole color scheme is
 * derived from it.
 *
 * @param name A short, user-facing name, such as "Lilac"
 * @param main The accent itself: Material `primary`, filled controls, the selected item
 * @param partner A second hue that pairs with [main]: Material `secondary`, the far side of the
 *   glow, gradients
 * @param soft [main] lifted toward white: text and icons on an accent container
 * @param onMain Content on [main]
 */
@Immutable
public data class PvotAccent(
    val name: String,
    val main: Color,
    val partner: Color,
    val soft: Color,
    val onMain: Color,
) {
    /** The accent presets, in colour-wheel order. */
    public companion object {
        /** A clear, bright blue with an aqua partner. */
        public val Azure: PvotAccent =
            accent("Azure", 0xFF39A4FD, 0xFF2BD5E7, 0xFFB5D9FC, 0xFF03213A)

        /** A pale sky blue with a mint partner. */
        public val Sky: PvotAccent = accent("Sky", 0xFF18D2FD, 0xFF2BDBB7, 0xFF91E2FC, 0xFF002533)

        /** A sea teal with a fresh green partner. */
        public val Teal: PvotAccent = accent("Teal", 0xFF18D3BF, 0xFF2BE26A, 0xFF69EEDB, 0xFF002822)

        /** A leafy green with a lime partner. */
        public val Green: PvotAccent =
            accent("Green", 0xFF17DB69, 0xFFA5D125, 0xFF99EBAA, 0xFF04270F)

        /** A zesty lime with a teal partner. */
        public val Lime: PvotAccent = accent("Lime", 0xFF94EE18, 0xFF2BDCB1, 0xFFCDF0AE, 0xFF142503)

        /** A warm sunflower yellow with an orange partner. */
        public val Sunflower: PvotAccent =
            accent("Sunflower", 0xFFFECD49, 0xFFFCA862, 0xFFF8DC96, 0xFF2B1D00)

        /** A juicy tangerine with a pink partner. */
        public val Tangerine: PvotAccent =
            accent("Tangerine", 0xFFFE9054, 0xFFFC9FAD, 0xFFFCC7AD, 0xFF351503)

        /** A lively red with a peach partner. */
        public val Red: PvotAccent = accent("Red", 0xFFFD7273, 0xFFFCA677, 0xFFFCC4C2, 0xFF371112)

        /** A candy pink with a peach partner. */
        public val Pink: PvotAccent = accent("Pink", 0xFFFE82B8, 0xFFFCA584, 0xFFFCC1D7, 0xFF341121)

        /** A soft lilac with a rose partner. The Pvot default. */
        public val Lilac: PvotAccent =
            accent("Lilac", 0xFFD7B8FF, 0xFFFFA8CE, 0xFFE3D3FE, 0xFF251737)

        /** The accent an app gets when it names none. */
        public val Default: PvotAccent = Lilac

        /** Every preset, in colour-wheel order, for an accent picker. */
        public val Presets: List<PvotAccent> =
            listOf(Azure, Sky, Teal, Green, Lime, Sunflower, Tangerine, Red, Pink, Lilac)

        private fun accent(name: String, main: Long, partner: Long, soft: Long, onMain: Long) =
            PvotAccent(name, Color(main), Color(partner), Color(soft), Color(onMain))
    }
}

/**
 * The neutral greys under every accent, before the accent's tint is mixed in. They are lifted off
 * pure black on purpose: a black ground under vivid colour reads as gloom, not as depth.
 */
internal object PvotNeutrals {
    val Background = Color(0xFF0D0D0E)
    val ContainerLowest = Color(0xFF080809)
    val ContainerLow = Color(0xFF131315)
    val Container = Color(0xFF18181A)
    val ContainerHigh = Color(0xFF1F1F21)
    val ContainerHighest = Color(0xFF27272A)
    val Bright = Color(0xFF323235)
    val Content = Color(0xFFF4F4F2)
    val ContentVariant = Color(0xFFABABB0)
    val Outline = Color(0xFF76767C)
    val OutlineVariant = Color(0xFF323235)

    /** How much of the accent tints the background, the surfaces, text and lines. */
    const val BackgroundTint = 0.035f
    const val SurfaceTint = 0.045f
    const val ContentTint = 0.03f
    const val ContentVariantTint = 0.08f
    const val OutlineTint = 0.06f

    /** How much of a hue fills a container role over [Container]. */
    const val ContainerMix = 0.40f
    const val PartnerContainerMix = 0.28f
    const val SoftContainerMix = 0.2f

    /** How far toward black content on a filled hue sits. */
    const val OnFillDarken = 0.82f

    /** How far toward white text on a partner container sits. */
    const val PartnerSoften = 0.55f
}

internal fun Color.tint(accent: Color, amount: Float): Color = lerp(this, accent, amount)

// The scheme for the default accent, written out for the XML theme in design-system-views, which is
// generated from these literals by `tokensDump`. Compose derives the same values at run time
// through
// pvotColorScheme; PvotXmlSchemeTest keeps the two in step. "Dark" marks the theme they fill; there
// is no light arrangement.
internal val PvotPrimaryDark: Color = Color(0xFFD7B8FF)
internal val PvotOnPrimaryDark: Color = Color(0xFF251737)
internal val PvotPrimaryContainerDark: Color = Color(0xFF625672)
internal val PvotOnPrimaryContainerDark: Color = Color(0xFFE3D3FE)
internal val PvotSecondaryDark: Color = Color(0xFFFFA8CE)
internal val PvotOnSecondaryDark: Color = Color(0xFF12080C)
internal val PvotSecondaryContainerDark: Color = Color(0xFF57414D)
internal val PvotOnSecondaryContainerDark: Color = Color(0xFFFFD8E9)
internal val PvotTertiaryDark: Color = Color(0xFFE3D3FE)
internal val PvotOnTertiaryDark: Color = Color(0xFF251737)
internal val PvotTertiaryContainerDark: Color = Color(0xFF413D48)
internal val PvotOnTertiaryContainerDark: Color = Color(0xFFE3D3FE)
internal val PvotErrorDark: Color = Color(0xFFFF6B6E)
internal val PvotOnErrorDark: Color = Color(0xFF3D0709)
internal val PvotErrorContainerDark: Color = Color(0xFF723E40)
internal val PvotOnErrorContainerDark: Color = Color(0xFFFFD2D3)
internal val PvotBackgroundDark: Color = Color(0xFF121214)
internal val PvotOnBackgroundDark: Color = Color(0xFFF3F2F3)
internal val PvotSurfaceDark: Color = Color(0xFF121214)
internal val PvotOnSurfaceDark: Color = Color(0xFFF3F2F3)
internal val PvotSurfaceVariantDark: Color = Color(0xFF262529)
internal val PvotOnSurfaceVariantDark: Color = Color(0xFFAEACB6)
internal val PvotOutlineDark: Color = Color(0xFF7C7A84)
internal val PvotOutlineVariantDark: Color = Color(0xFF3B3940)
internal val PvotInverseSurfaceDark: Color = Color(0xFFF3F2F3)
internal val PvotInverseOnSurfaceDark: Color = Color(0xFF1F1E22)
internal val PvotInversePrimaryDark: Color = Color(0xFF0D0912)

// Error: one red for every accent, at the same brightness as the accents.
/** Material `error` of the Pvot palette. */
public val PvotError: Color = Color(0xFFFF6B6E)

/** Material `onError` of the Pvot palette. */
public val PvotOnError: Color = Color(0xFF3D0709)

/** Material `onErrorContainer` of the Pvot palette. */
public val PvotOnErrorContainer: Color = Color(0xFFFFD2D3)

/** Material `scrim` of the Pvot palette. */
public val PvotScrim: Color = Color(0xFF000000)

// Success - Green, for PvotExtendedColors
/** `success` of the Pvot palette. */
public val PvotSuccess: Color = Color(0xFF5FD48A)

/** `onSuccess` of the Pvot palette. */
public val PvotOnSuccess: Color = Color(0xFF00391A)

/** `successContainer` of the Pvot palette. */
public val PvotSuccessContainer: Color = Color(0xFF1C3A28)

/** `onSuccessContainer` of the Pvot palette. */
public val PvotOnSuccessContainer: Color = Color(0xFFB9F0C8)

// Warning - Amber, for PvotExtendedColors
/** `warning` of the Pvot palette. */
public val PvotWarning: Color = Color(0xFFF5C451)

/** `onWarning` of the Pvot palette. */
public val PvotOnWarning: Color = Color(0xFF402D00)

/** `warningContainer` of the Pvot palette. */
public val PvotWarningContainer: Color = Color(0xFF3D3218)

/** `onWarningContainer` of the Pvot palette. */
public val PvotOnWarningContainer: Color = Color(0xFFFFDEA6)

/**
 * The call buttons' red, for ending and declining a call. Vivid and the same under every accent,
 * like the green: the button that ends a call must be found at a glance over any background.
 */
public val PvotCallEnd: Color = Color(0xFFE5372B)

/** Content on [PvotCallEnd]. */
public val PvotOnCallEnd: Color = Color(0xFFFFFFFF)

/** The call buttons' green, for answering or placing a call. */
public val PvotCallAnswer: Color = Color(0xFF1FA855)

/** Content on [PvotCallAnswer]. */
public val PvotOnCallAnswer: Color = Color(0xFFFFFFFF)
