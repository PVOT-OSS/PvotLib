// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.data.model.TileColors
import com.prauga.pvot.catalog.data.model.TilePalette
import com.prauga.pvot.catalog.legacy.LocalAppIcons
import com.prauga.pvot.catalog.utils.Constants
import com.prauga.pvot.designsystem.theme.PvotSpacing

private val LinkHeight = 92.dp

/** Where Pvot lives on the web, as a row of tiles. */
@Composable
internal fun LinkTiles(onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val icons = LocalAppIcons.current
    val tiles: @Composable (Modifier) -> Unit = { tile ->
        LinkTile(
            label = stringResource(R.string.about_link_source),
            icon = icons.github,
            colors = TilePalette.Ink,
            onClick = { onOpen(Constants.GITHUB_REPO_URL) },
            modifier = tile,
        )
        LinkTile(
            label = stringResource(R.string.about_link_org),
            icon = icons.apps,
            colors = TilePalette.Indigo,
            onClick = { onOpen(Constants.GITHUB_ORG_URL) },
            modifier = tile,
        )
        LinkTile(
            label = stringResource(R.string.about_link_website),
            icon = icons.link,
            colors = TilePalette.Sky,
            onClick = { onOpen(Constants.WEBSITE_URL) },
            modifier = tile,
        )
    }
    if (isLargeText()) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(TileGap)) {
            tiles(Modifier.fillMaxWidth())
        }
    } else {
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TileGap)) {
            tiles(Modifier.weight(1f))
        }
    }
}

@Composable
private fun LinkTile(
    label: String,
    @DrawableRes icon: Int,
    colors: TileColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Tile(colors, onClick, modifier.height(LinkHeight.grownWithText())) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.padding(PvotSpacing.M).size(26.dp),
            tint = Color.White,
        )
        Text(
            text = label,
            modifier = Modifier.align(Alignment.BottomStart).padding(PvotSpacing.M),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
