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
 * The bar turns compact only once the content has really scrolled a short way toward its end, and
 * back only once it has scrolled the same way back, reached its top, or the screen changed. A
 * nudge, a drag on a list too short to scroll, or a finger resting on the list never makes it
 * flicker.
 */
@Stable
public class PvotCompactNavState internal constructor(private val thresholdPx: Float) {

    /** True while the content is being read: scrolled toward its end. */
    public var compact: Boolean by mutableStateOf(false)
        private set

    // How far the content has scrolled in the current direction; negative is toward the end.
    private var travel = 0f

    /** Shows the full bar again, and starts the count over. */
    public fun expand() {
        travel = 0f
        compact = false
    }

    /** Observes every vertical scroll beneath it. Consumes nothing, so lists behave as before. */
    public val connection: NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // Only scrolling the content did counts, and only vertically.
                val dy = consumed.y
                if (dy != 0f) {
                    if ((dy < 0f) != (travel < 0f)) travel = 0f
                    travel += dy
                    if (travel < -thresholdPx) compact = true
                    else if (travel > thresholdPx) compact = false
                }
                // A pull left over at the top of the list: always the full bar.
                if (available.y > 0f) expand()
                return Offset.Zero
            }
        }
}

/**
 * A [PvotCompactNavState] that turns compact after [threshold] of scrolling toward the end, and
 * full again after the same scrolling back, at the top of the list, or when [resetKey] (the current
 * destination) changes.
 *
 * @param resetKey The current destination; a change shows the full bar
 * @param threshold How far the content must scroll in one direction before the bar changes
 */
@Composable
public fun rememberPvotCompactNavState(
    resetKey: Any?,
    threshold: Dp = PvotNavBarDefaults.CompactThreshold,
): PvotCompactNavState {
    val px = with(LocalDensity.current) { threshold.toPx() }
    val state = remember(px) { PvotCompactNavState(px) }
    LaunchedEffect(resetKey) { state.expand() }
    return state
}
