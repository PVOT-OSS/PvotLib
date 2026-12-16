// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.AboutDetails
import com.prauga.pvot.catalog.components.AboutHero
import com.prauga.pvot.catalog.components.AppearanceSettings
import com.prauga.pvot.catalog.components.LinkTiles
import com.prauga.pvot.catalog.components.TeamMember
import com.prauga.pvot.catalog.components.TeamTiles
import com.prauga.pvot.catalog.components.rememberLinkOpener
import com.prauga.pvot.catalog.data.model.GithubUser
import com.prauga.pvot.catalog.data.repository.GithubRepository
import com.prauga.pvot.coreui.PvotSectionHeader
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlinx.coroutines.launch

@Composable
fun AboutScreen(label: String, modifier: Modifier = Modifier) {
    val users = remember { mutableStateMapOf<TeamMember, GithubUser>() }
    val open = rememberLinkOpener()
    LaunchedEffect(Unit) {
        TeamMember.entries.forEach { member ->
            launch { GithubRepository.getUser(member.username).onSuccess { users[member] = it } }
        }
    }
    PvotScreen(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.L),
    ) {
        item {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item { AboutHero(Modifier.pvotReveal(0)) }
        item { SectionTitle(stringResource(R.string.about_section_team)) }
        item { TeamTiles(users, open, Modifier.pvotReveal(1)) }
        item { SectionTitle(stringResource(R.string.about_section_links)) }
        item { LinkTiles(open, Modifier.pvotReveal(2)) }
        item { AboutDetails(open, Modifier.fillMaxWidth().padding(top = PvotSpacing.S)) }
        item { AppearanceSettings(Modifier.fillMaxWidth().padding(top = PvotSpacing.S)) }
    }
}

@Composable
private fun SectionTitle(title: String) {
    PvotSectionHeader(modifier = Modifier.fillMaxWidth(), title = title)
}
