// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val RoomForTwo = 600.dp
private const val MAX_GROWTH = 1.6f

/** [first] above [second], or beside it when there is room, as on a phone held sideways. */
@Composable
internal fun SideBySide(
    gap: Dp,
    second: @Composable (stacked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    stackedGap: Dp = gap,
    first: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val stacked = maxWidth < RoomForTwo
        Layout(
            content = {
                Column { first() }
                Column { second(stacked) }
            },
            modifier = Modifier.fillMaxWidth(),
            measurePolicy = sideBySidePolicy(gap, stackedGap),
        )
    }
}

private fun sideBySidePolicy(gap: Dp, stackedGap: Dp) =
    androidx.compose.ui.layout.MeasurePolicy { measurables, constraints ->
        val beside = constraints.maxWidth >= RoomForTwo.roundToPx()
        val space = (if (beside) gap else stackedGap).roundToPx()
        val width = if (beside) (constraints.maxWidth - space) / 2 else constraints.maxWidth
        val (top, next) =
            measurables.map { it.measure(constraints.copy(minWidth = width, maxWidth = width)) }
        val height =
            if (beside) maxOf(top.height, next.height) else top.height + space + next.height
        layout(constraints.maxWidth, height) {
            top.placeRelative(0, 0)
            if (beside) next.placeRelative(width + space, 0)
            else next.placeRelative(0, top.height + space)
        }
    }

/** This height, grown with the person's text size so a tile's words still fit. */
@Composable
internal fun Dp.grownWithText(): Dp = this * LocalDensity.current.fontScale.coerceIn(1f, MAX_GROWTH)
