// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TileLayoutTest {

    @Test
    fun everyCountIsFilledExactly() {
        for (count in 0..40) {
            repeat(50) { seed ->
                assertEquals(count, randomTileBlocks(count, Random(seed)).sumOf { it.tiles })
            }
        }
    }

    @Test
    fun theSameSeedGivesTheSameWall() {
        assertEquals(randomTileBlocks(21, Random(7)), randomTileBlocks(21, Random(7)))
    }

    @Test
    fun aBlockRepeatsOnlyWhenNothingElseFits() {
        repeat(200) { seed ->
            val blocks = randomTileBlocks(21, Random(seed))
            blocks.zipWithNext().forEach { (first, second) ->
                assertTrue(first != second || second == TileBlock.Wide)
            }
        }
    }
}
