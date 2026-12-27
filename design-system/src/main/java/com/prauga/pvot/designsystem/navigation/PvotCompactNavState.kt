// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/**
 * Whether a [PvotNavBar] should be compact, worked out from scrolling. Put
 * `Modifier.nestedScroll(state.connection)` on the screen's container and pass [compact] to the
 * bar.
 *
 * Only content that really scrolls counts, and only after it has moved the threshold in one
 * direction, so a nudge or a list too short to scroll never makes the bar flicker. Reaching the top
 * always brings the full bar back.
 */
@Stable
public class PvotCompactNavState internal constructor(private val thresholdPx: Float) {

    /** True while the content has been scrolled toward its end. */
    public var compact: Boolean by mutableStateOf(false)
        private set

    private var travel = 0f

    /** Shows the full bar again and starts counting afresh. */
    public fun expand() {
        travel = 0f
        compact = false
    }

    /** Watches every vertical scroll beneath it and consumes nothing. */
    public val connection: NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val dy = consumed.y
                if (dy != 0f) {
                    if ((dy < 0f) != (travel < 0f)) travel = 0f
                    travel += dy
                    if (travel < -thresholdPx) compact = true
                    else if (travel > thresholdPx) compact = false
                }
                if (available.y > 0f) expand()
                return Offset.Zero
            }
        }
}

/**
 * Remembers a [PvotCompactNavState].
 *
 * @param resetKey The current destination; a change shows the full bar
 * @param threshold How far the content scrolls in one direction before the bar changes
 */
@Composable
public fun rememberPvotCompactNavState(
    resetKey: Any?,
    threshold: Dp = PvotNavBarDefaults.CompactThreshold,
): PvotCompactNavState {
    val thresholdPx = with(LocalDensity.current) { threshold.toPx() }
    val state = remember(thresholdPx) { PvotCompactNavState(thresholdPx) }
    LaunchedEffect(resetKey) { state.expand() }
    return state
}
