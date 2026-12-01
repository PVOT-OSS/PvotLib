// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.BuildConfig
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.AccentPicker
import com.prauga.pvot.catalog.components.DeveloperCard
import com.prauga.pvot.catalog.components.DeveloperCardSkeleton
import com.prauga.pvot.catalog.components.GlassPanel
import com.prauga.pvot.catalog.data.model.GithubUser
import com.prauga.pvot.catalog.data.repository.GithubRepository
import com.prauga.pvot.catalog.legacy.LocalAppIcons
import com.prauga.pvot.catalog.utils.Constants
import com.prauga.pvot.catalog.utils.PreferencesManager
import com.prauga.pvot.coreui.PvotSectionHeader
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotSwitch
import com.prauga.pvot.designsystem.components.slider.PvotSlider
import com.prauga.pvot.designsystem.effects.PvotGlassDefaults
import com.prauga.pvot.designsystem.effects.PvotGlassIntensity
import com.prauga.pvot.designsystem.motion.pvotReveal
import kotlin.math.roundToInt
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

data class TeamMember(val username: String, val role: String)

private val teamMembers =
    listOf(
        TeamMember("danascape", "Lead Developer"),
        TeamMember("sxivansx", "Lead Designer"),
        TeamMember("debz-g", "Silver Developer"),
    )

data class ProjectLink(val titleRes: Int, val url: String, val iconRes: Int)

@Composable
fun AboutScreen(label: String, modifier: Modifier = Modifier) {
    val icons = LocalAppIcons.current
    val projectLinks =
        remember(icons) {
            listOf(
                ProjectLink(
                    R.string.about_link_github_repo,
                    Constants.GITHUB_REPO_URL,
                    icons.github,
                ),
                ProjectLink(R.string.about_link_github_org, Constants.GITHUB_ORG_URL, icons.github),
                ProjectLink(R.string.about_link_website, Constants.WEBSITE_URL, icons.link),
            )
        }
    var teamUsers by remember { mutableStateOf<Map<String, GithubUser>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        teamUsers =
            coroutineScope {
                    teamMembers
                        .map { member ->
                            async { member.username to GithubRepository.getUser(member.username) }
                        }
                        .awaitAll()
                }
                .mapNotNull { (username, result) -> result.getOrNull()?.let { username to it } }
                .toMap()
        isLoading = false
    }

    PvotScreen(modifier = modifier) {
        item {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        // App Info Section
        item {
            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.about_app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = stringResource(R.string.about_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
            }
        }

        // Team Section
        item {
            PvotSectionHeader(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.about_section_team),
            )
        }

        if (isLoading) {
            items(teamMembers.size) { DeveloperCardSkeleton() }
        } else {
            itemsIndexed(teamMembers) { index, member ->
                teamUsers[member.username]?.let { user ->
                    DeveloperCard(
                        user = user,
                        role = member.role,
                        modifier = Modifier.pvotReveal(index),
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(user.htmlUrl))
                            context.startActivity(intent)
                        },
                    )
                }
            }
        }

        // Project Links Section
        item {
            PvotSectionHeader(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.about_section_links),
            )
        }

        itemsIndexed(projectLinks) { index, link ->
            GlassPanel(
                modifier = Modifier.fillMaxWidth().pvotReveal(index),
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url))
                    context.startActivity(intent)
                },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(id = link.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(link.titleRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 16.dp),
                    )
                }
            }
        }

        // Settings Section
        item {
            PvotSectionHeader(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.about_section_settings),
            )
        }

        item {
            val accent by PreferencesManager.accent.collectAsState()

            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.about_accent_title),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.about_accent_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                    )
                    AccentPicker(selected = accent, onSelect = PreferencesManager::setAccent)
                }
            }
        }

        item {
            val newUiEnabled by PreferencesManager.newUiEnabled.collectAsState()

            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.about_new_ui_title),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.about_new_ui_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    PvotSwitch(
                        checked = newUiEnabled,
                        onCheckedChange = { PreferencesManager.setNewUiEnabled(it) },
                    )
                }
            }
        }

        item {
            val intensity by PreferencesManager.glassIntensity.collectAsState()

            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.about_glass_title),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text =
                                    stringResource(
                                        if (PvotGlassDefaults.isBlurSupported) {
                                            R.string.about_glass_subtitle
                                        } else {
                                            R.string.about_glass_subtitle_flat
                                        }
                                    ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        Text(
                            text =
                                glassLabel(
                                    intensity.coerceAtMost(PvotGlassDefaults.maxIntensity())
                                ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (PvotGlassDefaults.maxIntensity() > 0f) {
                        // Three stops, snapping: Solid, Frosted, Glass.
                        PvotSlider(
                            value = glassStop(intensity).toFloat(),
                            onValueChange = {
                                PreferencesManager.setGlassIntensity(GlassStops[it.roundToInt()])
                            },
                            valueRange = 0f..(GlassStops.size - 1).toFloat(),
                            steps = GlassStops.size - 2,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    if (PvotGlassIntensity.isReduced()) {
                        Text(
                            text = stringResource(R.string.about_glass_reduced),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

/** The glass slider's stops, in order: Solid, Frosted, Glass. */
private val GlassStops =
    listOf(
        PvotGlassDefaults.SolidIntensity,
        PvotGlassDefaults.FrostedIntensity,
        PvotGlassDefaults.GlassIntensity,
    )

/** The stop at or below [intensity], so an older in-between setting lands on a stop. */
private fun glassStop(intensity: Float): Int =
    GlassStops.indexOfLast { it <= intensity + 0.001f }.coerceAtLeast(0)

private fun glassLabel(intensity: Float): String =
    when (glassStop(intensity)) {
        0 -> "Solid"
        1 -> "Frosted"
        else -> "Glass"
    }
