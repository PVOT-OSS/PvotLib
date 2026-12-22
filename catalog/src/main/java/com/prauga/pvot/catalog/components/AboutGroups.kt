// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.utils.Constants
import com.prauga.pvot.catalog.utils.PreferencesManager
import com.prauga.pvot.designsystem.components.PvotSegmentedControl
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow
import com.prauga.pvot.designsystem.effects.PvotGlassDefaults
import com.prauga.pvot.designsystem.effects.PvotGlassIntensity
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlin.math.abs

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

/** How the catalog looks: how much glass, and the wallpaper's colors. */
@Composable
internal fun AppearanceSettings(modifier: Modifier = Modifier) {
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
    }
}

private const val LightAmount = 0.25f
private const val MediumAmount = 0.6f

/** The three amounts of glass the catalog offers; the preference is stored as the amount. */
private enum class GlassLevel(val amount: Float) {
    Light(LightAmount),
    Medium(MediumAmount),
    Full(1f),
}

@Composable
private fun GlassSetting() {
    val intensity by PreferencesManager.glassIntensity.collectAsState()
    val canBlur = PvotGlassDefaults.isBlurSupported
    val reduced = PvotGlassIntensity.isReduced()
    // An older saved value, from when this was a slider, lands on the nearest of the three.
    val selected = GlassLevel.entries.minBy { abs(it.amount - intensity) }
    Column(
        Modifier.fillMaxWidth().padding(PvotSpacing.M),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
    ) {
        Column {
            Text(
                text = stringResource(R.string.about_glass_title),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text =
                    stringResource(
                        when {
                            !canBlur -> R.string.about_glass_subtitle_flat
                            reduced -> R.string.about_glass_reduced
                            else -> R.string.about_glass_subtitle
                        },
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PvotSegmentedControl(
            options = stringArrayResource(R.array.about_glass_levels).toList(),
            selectedIndex = selected.ordinal,
            onSelect = { PreferencesManager.setGlassIntensity(GlassLevel.entries[it].amount) },
            modifier = Modifier.fillMaxWidth(),
            enabled = canBlur && !reduced,
        )
    }
}
