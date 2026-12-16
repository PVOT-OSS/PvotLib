// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import kotlin.random.Random

/** A two-to-one block of tiles; blocks stack without gaps whatever their order. */
enum class TileBlock(val tiles: Int) {
    Wide(tiles = 1),
    Pair(tiles = 2),
    MediumThenStrips(tiles = 3),
    StripsThenMedium(tiles = 3),
    MediumThenMixed(tiles = 4),
    MixedThenMedium(tiles = 4),
    MediumThenSmall(tiles = 5),
    SmallThenMedium(tiles = 5),
}

/**
 * Blocks in a random order that hold exactly [count] tiles, with no two alike in a row unless the
 * last tiles fit no other block.
 */
fun randomTileBlocks(count: Int, random: Random): List<TileBlock> = buildList {
    var left = count
    while (left > 0) {
        val fitting = TileBlock.entries.filter { it.tiles <= left }
        val block = fitting.filter { it != lastOrNull() }.ifEmpty { fitting }.random(random)
        add(block)
        left -= block.tiles
    }
}
