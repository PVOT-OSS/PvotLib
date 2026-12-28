// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PvotSettingsScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun aRowFollowsItsStateAndAboutComesLast() {
        var on by mutableStateOf(false)
        var about = 0
        composeTestRule.setContent {
            PvotAppTheme {
                PvotSettingsScreen(title = "Settings", onAbout = { about++ }) {
                    group(title = "Sound", footer = "Only while the screen is on.") {
                        item { PvotSwitchRow("Vibrate", on, { on = it }) }
                    }
                }
            }
        }
        composeTestRule.onNodeWithText("Only while the screen is on.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vibrate").performClick().assertIsOn()
        composeTestRule.onNodeWithText("About").performClick()
        assertEquals(1, about)
    }

    @Test
    fun aTabHasNoBackButton() {
        composeTestRule.setContent {
            PvotAppTheme { PvotSettingsScreen(title = "Settings") { item {} } }
        }
        composeTestRule.onNodeWithContentDescription("Back").assertDoesNotExist()
    }

    @Test
    fun aboutOpensTheIssuesOfTheRepository() {
        val opened = mutableListOf<String>()
        composeTestRule.setContent {
            CompositionLocalProvider(LocalUriHandler provides recorder { opened += it }) {
                PvotAppTheme { About() }
            }
        }
        composeTestRule.onNodeWithText("Version 1.2.0").assertIsDisplayed()
        composeTestRule.onNodeWithText("Privacy policy").assertDoesNotExist()
        composeTestRule.onNodeWithText("Report a bug").performScrollTo().performClick()
        assertEquals(listOf("https://example.org/app/issues"), opened)
    }

    @Test
    fun aLinkNothingCanOpenDoesNotCrash() {
        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalUriHandler provides recorder { throw IllegalArgumentException(it) },
            ) {
                PvotAppTheme { About() }
            }
        }
        composeTestRule.onNodeWithText("Source code").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Source code").assertIsDisplayed()
    }

    @Composable
    private fun About() {
        PvotAboutScreen(
            appName = "Sample",
            version = "1.2.0",
            license = "Apache-2.0",
            sourceUrl = "https://example.org/app",
            onBack = {},
        )
    }

    private fun recorder(open: (String) -> Unit): UriHandler =
        object : UriHandler {
            override fun openUri(uri: String) = open(uri)
        }
}
