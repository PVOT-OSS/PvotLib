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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.AppTileBlock
import com.prauga.pvot.catalog.components.TileGap
import com.prauga.pvot.catalog.components.randomTileBlocks
import com.prauga.pvot.catalog.data.model.PvotApp
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.motion.pvotReveal
import kotlin.random.Random

private val MinBlockWidth = 320.dp

// Kept for the life of the process, so the tiles don't move when the tab or the screen changes.
private val LaunchSeed = Random.nextInt()

@Composable
fun AppsScreen(label: String, modifier: Modifier = Modifier) {
    val blocks = remember { appBlocks(LaunchSeed) }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val failure = stringResource(R.string.apps_open_failed)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(MinBlockWidth),
        modifier = modifier.fillMaxSize(),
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
        itemsIndexed(blocks) { index, (block, apps) ->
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

private fun appBlocks(seed: Int) =
    PvotApp.entries.iterator().let { apps ->
        randomTileBlocks(PvotApp.entries.size, Random(seed)).map { block ->
            block to List(block.tiles) { apps.next() }
        }
    }
