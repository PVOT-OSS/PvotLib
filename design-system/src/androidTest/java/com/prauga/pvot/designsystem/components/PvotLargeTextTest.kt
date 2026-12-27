// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PvotLargeTextTest {
    @get:Rule val rule = createComposeRule()

    private fun show(fontScale: Float, content: @Composable () -> Unit) {
        rule.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                PvotAppTheme(content = content)
            }
        }
    }

    @Composable
    private fun TemperatureRow() {
        PvotPreferenceRow(
            title = "Temperature",
            onClick = {},
            modifier = Modifier.width(320.dp),
            value = "Fahrenheit",
        )
    }

    @Test
    fun aValueSitsBesideItsTitleAtNormalText() {
        show(fontScale = 1f) { TemperatureRow() }
        val title = rule.onNodeWithText("Temperature", useUnmergedTree = true)
        val value = rule.onNodeWithText("Fahrenheit", useUnmergedTree = true)
        assertTrue(value.getUnclippedBoundsInRoot().left > title.getUnclippedBoundsInRoot().left)
        assertTrue(value.getUnclippedBoundsInRoot().top < title.getUnclippedBoundsInRoot().bottom)
    }

    @Test
    fun aWideValueMovesBelowItsTitleAtLargeText() {
        show(fontScale = 2f) { TemperatureRow() }
        val title = rule.onNodeWithText("Temperature", useUnmergedTree = true)
        val value = rule.onNodeWithText("Fahrenheit", useUnmergedTree = true)
        assertTrue(value.getUnclippedBoundsInRoot().top >= title.getUnclippedBoundsInRoot().bottom)
    }
}
