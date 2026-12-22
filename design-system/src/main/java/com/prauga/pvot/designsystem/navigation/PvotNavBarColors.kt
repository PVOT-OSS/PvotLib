// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.navigation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Color configuration for [PvotNavBar].
 *
 * @param gradient Fill behind a selected item
 * @param collapsedChipColor Fill behind an unselected item
 * @param containerColor Fill behind the bar itself
 * @param iconSelectedColor Icon and label color of a selected item
 * @param iconUnselectedColor Icon color of an unselected item
 * @param rippleColor Ripple drawn over an item while it is pressed
 * @param highlightColor The pill that glides behind the selected tab of a tab bar
 * @param iconHighlightedColor Icon color of the tab the pill rests on, cross-faded as it passes
 */
@Immutable
public data class PvotNavBarColors(
    val gradient: Brush,
    val collapsedChipColor: Color,
    val containerColor: Color,
    val iconSelectedColor: Color,
    val iconUnselectedColor: Color,
    val rippleColor: Color,
    val highlightColor: Color = Color.Transparent,
    val iconHighlightedColor: Color = iconSelectedColor,
)
