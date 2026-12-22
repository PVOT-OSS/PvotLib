// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Test

/** The literals the XML theme is generated from match the scheme Compose derives. */
class PvotXmlSchemeTest {

    @Test
    fun literalsMatchTheDefaultAccentScheme() {
        val s = pvotColorScheme(PvotAccent.Default)
        val pairs =
            listOf(
                "Primary" to (PvotPrimaryDark to s.primary),
                "OnPrimary" to (PvotOnPrimaryDark to s.onPrimary),
                "PrimaryContainer" to (PvotPrimaryContainerDark to s.primaryContainer),
                "OnPrimaryContainer" to (PvotOnPrimaryContainerDark to s.onPrimaryContainer),
                "Secondary" to (PvotSecondaryDark to s.secondary),
                "OnSecondary" to (PvotOnSecondaryDark to s.onSecondary),
                "SecondaryContainer" to (PvotSecondaryContainerDark to s.secondaryContainer),
                "OnSecondaryContainer" to (PvotOnSecondaryContainerDark to s.onSecondaryContainer),
                "Tertiary" to (PvotTertiaryDark to s.tertiary),
                "OnTertiary" to (PvotOnTertiaryDark to s.onTertiary),
                "TertiaryContainer" to (PvotTertiaryContainerDark to s.tertiaryContainer),
                "OnTertiaryContainer" to (PvotOnTertiaryContainerDark to s.onTertiaryContainer),
                "Error" to (PvotErrorDark to s.error),
                "OnError" to (PvotOnErrorDark to s.onError),
                "ErrorContainer" to (PvotErrorContainerDark to s.errorContainer),
                "OnErrorContainer" to (PvotOnErrorContainerDark to s.onErrorContainer),
                "Background" to (PvotBackgroundDark to s.background),
                "OnBackground" to (PvotOnBackgroundDark to s.onBackground),
                "Surface" to (PvotSurfaceDark to s.surface),
                "OnSurface" to (PvotOnSurfaceDark to s.onSurface),
                "SurfaceVariant" to (PvotSurfaceVariantDark to s.surfaceVariant),
                "OnSurfaceVariant" to (PvotOnSurfaceVariantDark to s.onSurfaceVariant),
                "Outline" to (PvotOutlineDark to s.outline),
                "OutlineVariant" to (PvotOutlineVariantDark to s.outlineVariant),
                "InverseSurface" to (PvotInverseSurfaceDark to s.inverseSurface),
                "InverseOnSurface" to (PvotInverseOnSurfaceDark to s.inverseOnSurface),
                "InversePrimary" to (PvotInversePrimaryDark to s.inversePrimary),
            )
        pairs.forEach { (role, pair) -> assertEquals(role, pair.first, pair.second) }
    }
}
