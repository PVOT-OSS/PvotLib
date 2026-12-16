// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.data.model

import androidx.compose.ui.graphics.Color

/** The light a tile is lit with: [start] at the top left, falling to [end] behind its name. */
data class TileColors(val start: Color, val end: Color)

/** The colors tiles come in, each deep enough for white text. */
object TilePalette {
    val Blue = TileColors(Color(0xFF3D8FF2), Color(0xFF0B4FC4))
    val Sky = TileColors(Color(0xFF1C93CC), Color(0xFF075E9C))
    val Indigo = TileColors(Color(0xFF9671F6), Color(0xFF4B2E83))
    val Violet = TileColors(Color(0xFFB25FD0), Color(0xFF5F2487))
    val Green = TileColors(Color(0xFF2A9E58), Color(0xFF0A6B33))
    val Teal = TileColors(Color(0xFF1B9488), Color(0xFF005A63))
    val Ink = TileColors(Color(0xFF5A5A6B), Color(0xFF17171C))
}
