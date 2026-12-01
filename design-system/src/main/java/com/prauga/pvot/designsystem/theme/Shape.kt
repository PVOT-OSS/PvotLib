// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The only corner radii Pvot uses: 12, 14, 16 and 18dp. Nothing is rounder than 18dp except a
 * true circle or capsule; larger radii make a surface look inflated and cartoonish. Use these for
 * a radius a component needs as a `Dp` (a glass surface, a drawn rounded rect); use [PvotShapes]
 * for a `Shape`.
 */
public object PvotCorners {
    /** 12dp: small elements, such as chips, swatches and skeleton placeholders. */
    public val Small: Dp = 12.dp
    /** 14dp: rows and selections inside a card, such as a picker's selection row. */
    public val Medium: Dp = 14.dp
    /** 16dp: cards and grouped surfaces. */
    public val Large: Dp = 16.dp
    /** 18dp: the largest radius, for dialogs, sheets, menus and floating panels. */
    public val ExtraLarge: Dp = 18.dp
}

/** Shared corner shapes, on the [PvotCorners] scale. */
public object PvotShapes {
    /** Small elements, such as skeleton placeholders. */
    public val Small: Shape = RoundedCornerShape(12.dp)
    /** The selection row of a picker wheel. */
    public val Selection: Shape = RoundedCornerShape(14.dp)
    /** Cards and grouped surfaces. */
    public val Card: Shape = RoundedCornerShape(16.dp)
    /** Dialogs, sheets, menus and floating panels: the roundest corner Pvot draws. */
    public val Overlay: Shape = RoundedCornerShape(18.dp)
    /** Fully rounded elements, such as an unselected nav item. */
    public val Pill: Shape = CircleShape
}
