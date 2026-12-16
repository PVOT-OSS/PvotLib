// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.hub

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.BuildConfig
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.utils.Constants
import com.prauga.pvot.designsystem.components.PvotAboutScreen
import com.prauga.pvot.designsystem.components.PvotSettingsScreen
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow

private enum class SettingsDemo {
    Page,
    Settings,
    About,
}

@Composable
internal fun SettingsPage(onBack: () -> Unit) {
    var demo by remember { mutableStateOf(SettingsDemo.Page) }
    when (demo) {
        SettingsDemo.Page ->
            SettingsDetail(
                onBack = onBack,
                onSettings = { demo = SettingsDemo.Settings },
                onAbout = { demo = SettingsDemo.About },
            )
        SettingsDemo.Settings -> {
            BackHandler { demo = SettingsDemo.Page }
            SampleSettings(
                onBack = { demo = SettingsDemo.Page },
                onAbout = { demo = SettingsDemo.About },
            )
        }
        SettingsDemo.About -> {
            BackHandler { demo = SettingsDemo.Settings }
            SampleAbout(onBack = { demo = SettingsDemo.Settings })
        }
    }
}

@Composable
private fun SettingsDetail(onBack: () -> Unit, onSettings: () -> Unit, onAbout: () -> Unit) {
    DetailPage(
        title = "Settings and About",
        summary =
            "The same settings and About pages in every app. The app brings its rows; the title, " +
                "groups, notes and spacing come from here.",
        onBack = onBack,
        code =
            "PvotSettingsScreen(\n    title = \"Settings\",\n    onBack = ::finish,\n" +
                "    onAbout = ::openAbout\n) {\n" +
                "    group(title = \"Appearance\", footer = \"Follows the system.\") {\n" +
                "        item { PvotSwitchRow(\"Dark theme\", dark, onDarkChange) }\n    }\n}\n\n" +
                "PvotAboutScreen(\n    appName = \"Weather\",\n    version = \"1.2.0\",\n" +
                "    license = \"Apache-2.0\",\n    sourceUrl = repository,\n" +
                "    onBack = ::finish\n)",
    ) {
        DemoSection(title = "Full screen") {
            PvotButton("Open settings", onSettings, Modifier.fillMaxWidth())
            PvotButton("Open About", onAbout, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SampleSettings(onBack: () -> Unit, onAbout: () -> Unit) {
    var dark by remember { mutableStateOf(false) }
    var vibrate by remember { mutableStateOf(true) }
    PvotSettingsScreen(title = "Settings", onBack = onBack, onAbout = onAbout) {
        group(title = "Appearance", footer = "Follows the system until you choose.") {
            item { PvotSwitchRow("Dark theme", dark, { dark = it }) }
            item { PvotPreferenceRow("Text size", onClick = {}, value = "Default") }
        }
        group(title = "Sound") {
            item {
                PvotSwitchRow(
                    title = "Vibrate",
                    checked = vibrate,
                    onCheckedChange = { vibrate = it },
                    summary = "When a timer ends",
                )
            }
        }
    }
}

@Composable
private fun SampleAbout(onBack: () -> Unit) {
    PvotAboutScreen(
        appName = stringResource(R.string.about_app_name),
        version = BuildConfig.VERSION_NAME,
        license = "Apache-2.0",
        sourceUrl = Constants.GITHUB_REPO_URL,
        onBack = onBack,
        icon = {
            Icon(
                painter = painterResource(R.drawable.ic_t_settings),
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        description = stringResource(R.string.about_description),
        licenseUrl = "https://www.apache.org/licenses/LICENSE-2.0",
    )
}
