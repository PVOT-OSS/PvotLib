// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.utils.Constants
import com.prauga.pvot.catalog.utils.PreferencesManager
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow
import com.prauga.pvot.designsystem.components.slider.PvotSlider
import com.prauga.pvot.designsystem.effects.PvotGlassDefaults
import com.prauga.pvot.designsystem.effects.PvotGlassIntensity
import com.prauga.pvot.designsystem.theme.PvotSpacing

/** The license, where to report a bug and the privacy policy. */
@Composable
internal fun AboutDetails(onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    PvotListGroup(modifier, title = stringResource(R.string.about_section_details)) {
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.about_license),
                onClick = { onOpen(Constants.LICENSE_URL) },
                value = "Apache-2.0",
            )
        }
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.about_report_bug),
                onClick = { onOpen(Constants.ISSUES_URL) },
            )
        }
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.about_privacy),
                onClick = { onOpen(Constants.PRIVACY_URL) },
            )
        }
    }
}

/** How the catalog looks: the new design, how much glass, and the wallpaper's colors. */
@Composable
internal fun AppearanceSettings(modifier: Modifier = Modifier) {
    val newUi by PreferencesManager.newUiEnabled.collectAsState()
    val dynamicColor by PreferencesManager.dynamicColorEnabled.collectAsState()
    PvotListGroup(modifier, title = stringResource(R.string.about_section_settings)) {
        item { GlassSetting() }
        item {
            PvotSwitchRow(
                title = stringResource(R.string.about_dynamic_colors_title),
                checked = dynamicColor,
                onCheckedChange = PreferencesManager::setDynamicColorEnabled,
                summary = stringResource(R.string.about_dynamic_colors_subtitle),
            )
        }
        item {
            PvotSwitchRow(
                title = stringResource(R.string.about_new_ui_title),
                checked = newUi,
                onCheckedChange = PreferencesManager::setNewUiEnabled,
                summary = stringResource(R.string.about_new_ui_subtitle),
            )
        }
    }
}

@Composable
private fun GlassSetting() {
    val intensity by PreferencesManager.glassIntensity.collectAsState()
    val max = PvotGlassDefaults.maxIntensity()
    val shown = intensity.coerceAtMost(max)
    Column(Modifier.fillMaxWidth().padding(PvotSpacing.M)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.about_glass_title),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(glassSummary()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = glassLabel(shown),
                modifier = Modifier.padding(start = PvotSpacing.S),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (max > 0f) {
            PvotSlider(
                value = shown,
                onValueChange = PreferencesManager::setGlassIntensity,
                modifier = Modifier.padding(top = PvotSpacing.S),
                valueRange = 0f..max,
            )
        }
        if (PvotGlassIntensity.isReduced()) {
            Text(
                text = stringResource(R.string.about_glass_reduced),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun glassSummary(): Int =
    when {
        PvotGlassDefaults.isLensSupported -> R.string.about_glass_subtitle
        PvotGlassDefaults.isBlurSupported -> R.string.about_glass_subtitle_blur
        else -> R.string.about_glass_subtitle_flat
    }

private const val JUST_OVER = 0.02f
private const val LIGHT = 0.34f
private const val MEDIUM = 0.67f

private fun glassLabel(intensity: Float): String =
    when {
        intensity <= PvotGlassDefaults.SolidIntensity -> "Solid"
        intensity <= PvotGlassDefaults.FrostedIntensity + JUST_OVER -> "Frosted"
        intensity <= LIGHT -> "Light"
        intensity <= MEDIUM -> "Medium"
        intensity < 1f -> "Rich"
        else -> "Full"
    }
