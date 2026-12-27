// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val RoomForTwo = 600.dp
private const val LARGE_TEXT = 1.3f
private const val MAX_GROWTH = 1.6f

/** [first] above [second], or beside it when there is room, as on a phone held sideways. */
@Composable
internal fun SideBySide(
    gap: Dp,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    first: @Composable () -> Unit,
) {
    Layout(
        content = {
            Column { first() }
            Column { second() }
        },
        modifier = modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val space = gap.roundToPx()
        val beside = constraints.maxWidth >= RoomForTwo.roundToPx()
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
}

/** Whether the person's text is too large for three tiles in a row to keep their words. */
@Composable internal fun isLargeText(): Boolean = LocalDensity.current.fontScale >= LARGE_TEXT

/** This height, grown with the person's text size so a tile's words still fit. */
@Composable
internal fun Dp.grownWithText(): Dp = this * LocalDensity.current.fontScale.coerceIn(1f, MAX_GROWTH)
