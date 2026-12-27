// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.prauga.pvot.catalog.components.ScreenFrame
import com.prauga.pvot.catalog.components.SideBySide
import com.prauga.pvot.catalog.components.TeamMember
import com.prauga.pvot.catalog.components.TeamTiles
import com.prauga.pvot.catalog.components.rememberLinkOpener
import com.prauga.pvot.catalog.data.model.GithubUser
import com.prauga.pvot.catalog.data.repository.GithubRepository
import com.prauga.pvot.coreui.PvotSectionHeader
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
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
    val listState = rememberLazyListState()
    ScreenFrame(label, scrolled = rememberPvotTopBarCompact(listState), modifier = modifier) {
        PvotScreen(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PvotScreenDefaults.contentPadding(top = PvotSpacing.S),
            horizontalAlignment = Alignment.Start,
        ) {
            item {
                SideBySide(
                    gap = PvotSpacing.Section,
                    second = {
                        Sections {
                            AboutDetails(open, Modifier.fillMaxWidth())
                            AppearanceSettings(Modifier.fillMaxWidth())
                        }
                    },
                ) {
                    Sections {
                        AboutHero(Modifier.pvotReveal(0))
                        Section(stringResource(R.string.about_section_team)) {
                            TeamTiles(users, open, Modifier.pvotReveal(1))
                        }
                        Section(stringResource(R.string.about_section_links)) {
                            LinkTiles(open, Modifier.pvotReveal(2))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
        PvotSectionHeader(title = title)
        content()
    }
}

@Composable
private fun Sections(content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.Section), content = content)
}
