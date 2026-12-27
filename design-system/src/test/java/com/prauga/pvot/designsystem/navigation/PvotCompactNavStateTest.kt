// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.navigation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PvotCompactNavStateTest {
    private val state = PvotCompactNavState(thresholdPx = 24f)

    private fun scroll(consumed: Float, available: Float = 0f) {
        state.connection.onPostScroll(
            Offset(0f, consumed),
            Offset(0f, available),
            NestedScrollSource.UserInput,
        )
    }

    @Test
    fun aNudgeKeepsTheFullBar() {
        scroll(-20f)
        assertFalse(state.compact)
    }

    @Test
    fun scrollingPastTheThresholdCompacts() {
        repeat(3) { scroll(-10f) }
        assertTrue(state.compact)
    }

    @Test
    fun aListThatCannotScrollNeverCompacts() {
        repeat(10) { scroll(consumed = 0f, available = -50f) }
        assertFalse(state.compact)
    }

    @Test
    fun aChangeOfDirectionStartsTheCountAgain() {
        scroll(-20f)
        scroll(5f)
        scroll(-20f)
        assertFalse(state.compact)
    }

    @Test
    fun reachingTheTopExpands() {
        scroll(-40f)
        scroll(consumed = 0f, available = 3f)
        assertFalse(state.compact)
    }
}
