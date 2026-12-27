// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.components.AppTileBlock
import com.prauga.pvot.catalog.components.ScreenFrame
import com.prauga.pvot.catalog.components.TileBlock
import com.prauga.pvot.catalog.components.TileGap
import com.prauga.pvot.catalog.components.randomTileBlocks
import com.prauga.pvot.catalog.components.rememberLinkOpener
import com.prauga.pvot.catalog.data.model.PvotApp
import com.prauga.pvot.designsystem.components.PvotPullToRefreshBox
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlin.random.Random
import kotlinx.coroutines.delay

private val MinBlockWidth = 280.dp
private const val SHUFFLE_MILLIS = 450L

// Outlives the screen, so the tiles stay put across tabs until a pull or a new process.
private var wallSeed by mutableIntStateOf(Random.nextInt())

@Composable
fun AppsScreen(label: String, modifier: Modifier = Modifier) {
    val seed = wallSeed
    val blocks = remember(seed) { appBlocks(Random(seed)) }
    var shuffling by remember { mutableStateOf(false) }
    LaunchedEffect(shuffling) {
        if (shuffling) {
            delay(SHUFFLE_MILLIS)
            wallSeed = Random.nextInt()
            shuffling = false
        }
    }
    val open = rememberLinkOpener()
    val gridState = rememberLazyGridState()
    ScreenFrame(label, scrolled = rememberPvotTopBarCompact(gridState), modifier = modifier) {
        PvotPullToRefreshBox(
            isRefreshing = shuffling,
            onRefresh = { shuffling = true },
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(MinBlockWidth),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PvotScreenDefaults.contentPadding(top = PvotSpacing.S),
                horizontalArrangement = Arrangement.spacedBy(TileGap),
                verticalArrangement = Arrangement.spacedBy(TileGap),
            ) {
                itemsIndexed(
                    items = blocks,
                    key = { index, _ -> "$seed-$index" },
                    contentType = { _, (block, _) -> block },
                ) { index, (block, apps) ->
                    AppTileBlock(
                        block = block,
                        apps = apps,
                        onOpen = { open(it.storeUrl) },
                        modifier = Modifier.pvotReveal(index),
                    )
                }
            }
        }
    }
}

private fun appBlocks(random: Random): List<Pair<TileBlock, List<PvotApp>>> {
    val apps = PvotApp.entries.shuffled(random).iterator()
    return randomTileBlocks(PvotApp.entries.size, random).map { block ->
        block to List(block.tiles) { apps.next() }
    }
}
