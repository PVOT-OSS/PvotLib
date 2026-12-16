// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.AppTileBlock
import com.prauga.pvot.catalog.components.TileBlock
import com.prauga.pvot.catalog.components.TileGap
import com.prauga.pvot.catalog.components.randomTileBlocks
import com.prauga.pvot.catalog.data.model.PvotApp
import com.prauga.pvot.designsystem.components.PvotPullToRefreshBox
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.motion.pvotReveal
import kotlin.random.Random
import kotlinx.coroutines.delay

private val MinBlockWidth = 320.dp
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
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val failure = stringResource(R.string.apps_open_failed)
    PvotPullToRefreshBox(
        isRefreshing = shuffling,
        onRefresh = { shuffling = true },
        modifier = modifier.fillMaxSize(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(MinBlockWidth),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PvotScreenDefaults.contentPadding(),
            horizontalArrangement = Arrangement.spacedBy(TileGap),
            verticalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            itemsIndexed(blocks, key = { index, _ -> "$seed-$index" }) { index, (block, apps) ->
                AppTileBlock(
                    block = block,
                    apps = apps,
                    onOpen = { app ->
                        try {
                            uriHandler.openUri(app.storeUrl)
                        } catch (_: IllegalArgumentException) {
                            Toast.makeText(context, failure, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.pvotReveal(index),
                )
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
