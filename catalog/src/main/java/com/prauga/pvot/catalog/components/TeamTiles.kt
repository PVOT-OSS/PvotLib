// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.prauga.pvot.catalog.data.model.GithubUser
import com.prauga.pvot.catalog.data.model.TileColors
import com.prauga.pvot.catalog.data.model.TilePalette
import com.prauga.pvot.designsystem.theme.PvotSpacing

/** Someone who builds Pvot; [colors] show behind their photo until it loads. */
internal enum class TeamMember(
    val username: String,
    val role: String,
    val colors: TileColors,
) {
    Saalim("danascape", "Lead Developer", TilePalette.Indigo),
    Shivansh("sxivansx", "Lead Designer", TilePalette.Teal),
    Debayan("debz-g", "Silver Developer", TilePalette.Violet);

    val profileUrl: String
        get() = "https://github.com/$username"
}

private const val LEAD_WEIGHT = 2f
private const val SCRIM_ALPHA = 0.7f

// Two thirds of the width, less its share of the gaps, makes the first tile a square.
private const val MOSAIC_RATIO = 1.5f

/** The team as a mosaic of photos that turn over to their bios, with [users] as they load. */
@Composable
internal fun TeamTiles(
    users: Map<TeamMember, GithubUser>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lead = TeamMember.entries.first()
    Row(
        modifier = modifier.fillMaxWidth().aspectRatio(MOSAIC_RATIO),
        horizontalArrangement = Arrangement.spacedBy(TileGap),
    ) {
        MemberTile(lead, users[lead], true, onOpen, Modifier.weight(LEAD_WEIGHT).fillMaxHeight())
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            TeamMember.entries.drop(1).forEach {
                MemberTile(it, users[it], false, onOpen, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun MemberTile(
    member: TeamMember,
    user: GithubUser?,
    large: Boolean,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val type = MaterialTheme.typography
    val name = user?.name ?: member.username
    val bio = user?.bio ?: member.role
    LiveTile(
        colors = member.colors,
        description = "$name, ${member.role}, $bio",
        onClick = { onOpen(member.profileUrl) },
        modifier = modifier,
        back = { TileNote(bio, if (large) type.titleLarge else type.labelMedium) },
    ) {
        AsyncImage(
            model = user?.avatarUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            Modifier.fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = SCRIM_ALPHA)),
                    ),
                ),
        )
        Column(Modifier.align(Alignment.BottomStart).padding(PvotSpacing.M)) {
            Text(
                text = name,
                style = if (large) type.titleLarge else type.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = member.role,
                style = if (large) type.bodyMedium else type.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
