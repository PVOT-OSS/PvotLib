// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every accent preset keeps every text and icon pair of its scheme readable. */
class PvotAccentTest {

    @Test
    fun everyAccentMeetsBodyTextContrast() =
        PvotAccent.Presets.forEach { accent ->
            val s = pvotColorScheme(accent)
            val name = accent.name
            assertAtLeast(4.5, name, "onPrimary", s.onPrimary, s.primary)
            assertAtLeast(4.5, name, "onPrimaryContainer", s.onPrimaryContainer, s.primaryContainer)
            assertAtLeast(4.5, name, "onSecondary", s.onSecondary, s.secondary)
            assertAtLeast(
                4.5,
                name,
                "onSecondaryContainer",
                s.onSecondaryContainer,
                s.secondaryContainer,
            )
            assertAtLeast(4.5, name, "onTertiary", s.onTertiary, s.tertiary)
            assertAtLeast(4.5, name, "onErrorContainer", s.onErrorContainer, s.errorContainer)
            assertAtLeast(4.5, name, "onBackground", s.onBackground, s.background)
            assertAtLeast(
                4.5,
                name,
                "onSurfaceVariant",
                s.onSurfaceVariant,
                s.surfaceContainerHighest,
            )
        }

    @Test
    fun everyAccentStandsOutAsAnIconOnTheBackground() =
        PvotAccent.Presets.forEach { accent ->
            val s = pvotColorScheme(accent)
            assertAtLeast(3.0, accent.name, "primary", s.primary, s.background)
            assertAtLeast(3.0, accent.name, "secondary", s.secondary, s.background)
        }

    @Test
    fun presetsHaveUniqueNames() {
        val names = PvotAccent.Presets.map { it.name }
        assertTrue("duplicate accent names in $names", names.toSet().size == names.size)
    }

    private fun assertAtLeast(min: Double, accent: String, role: String, fg: Color, bg: Color) {
        val ratio = contrastRatio(fg, bg)
        assertTrue("$accent $role contrast is $ratio, under $min", ratio >= min)
    }
}
