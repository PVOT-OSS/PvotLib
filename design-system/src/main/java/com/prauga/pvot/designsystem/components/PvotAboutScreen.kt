// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.prauga.pvot.designsystem.R
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.theme.PvotSpacing

/** Defaults for [PvotAboutScreen]. */
public object PvotAboutScreenDefaults {

    /** Who maintains the app, unless it says otherwise. */
    public const val Maintainer: String = "PVOT-OSS"

    /** Where bugs are reported for a GitHub repository at [sourceUrl]. */
    public fun issuesUrl(sourceUrl: String): String = sourceUrl.trimEnd('/') + "/issues"
}

/**
 * What an app is and where it comes from: its icon, name and version, who maintains it, its
 * license, its source and where to report a bug. The same page in every app.
 *
 * The page's labels are string resources named `pvot_about_*`; an app translates or rewords one by
 * declaring a string with the same name.
 *
 * @param appName The app's name
 * @param version The version people quote in a bug report, such as "1.2.0"
 * @param license The app's own license, such as "GPL-3.0-or-later"
 * @param sourceUrl The app's source repository
 * @param onBack Called when the back button is pressed
 * @param modifier Modifier for the screen
 * @param icon The app's icon over its name, typically an `Image`; null for none
 * @param description What the app does, in a sentence
 * @param maintainer Who maintains the app
 * @param licenseUrl The full text of the license; null leaves the license as plain text
 * @param issuesUrl Where to report a bug
 * @param privacyPolicyUrl The app's privacy policy; null for no row
 * @param onOpenLicenses Opens the licenses of the libraries the app uses; null for no row
 * @param content Groups after the standard one, such as an app's data sources
 */
@Composable
public fun PvotAboutScreen(
    appName: String,
    version: String,
    license: String,
    sourceUrl: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    description: String? = null,
    maintainer: String = PvotAboutScreenDefaults.Maintainer,
    licenseUrl: String? = null,
    issuesUrl: String = PvotAboutScreenDefaults.issuesUrl(sourceUrl),
    privacyPolicyUrl: String? = null,
    onOpenLicenses: (() -> Unit)? = null,
    content: PvotSettingsScope.() -> Unit = {},
) {
    val open = rememberLinkOpener()
    PvotSettingsScreen(
        title = stringResource(R.string.pvot_about_title),
        modifier = modifier,
        onBack = onBack,
    ) {
        item(key = "pvotAboutHeader") { AboutHeader(appName, version, icon, description) }
        group(key = "pvotAboutApp") {
            item {
                PvotListRow(
                    title = stringResource(R.string.pvot_about_maintainer),
                    supportingText = maintainer,
                )
            }
            item {
                val title = stringResource(R.string.pvot_about_license)
                if (licenseUrl == null) {
                    PvotListRow(title = title, supportingText = license)
                } else {
                    PvotPreferenceRow(title, onClick = { open(licenseUrl) }, summary = license)
                }
            }
            if (onOpenLicenses != null) {
                item {
                    PvotPreferenceRow(
                        title = stringResource(R.string.pvot_about_open_source_licenses),
                        onClick = onOpenLicenses,
                    )
                }
            }
            item {
                PvotPreferenceRow(
                    title = stringResource(R.string.pvot_about_source),
                    onClick = { open(sourceUrl) },
                )
            }
            item {
                PvotPreferenceRow(
                    title = stringResource(R.string.pvot_about_report_bug),
                    onClick = { open(issuesUrl) },
                )
            }
            if (privacyPolicyUrl != null) {
                item {
                    PvotPreferenceRow(
                        title = stringResource(R.string.pvot_about_privacy_policy),
                        onClick = { open(privacyPolicyUrl) },
                    )
                }
            }
        }
        content()
    }
}

@Composable
private fun AboutHeader(
    appName: String,
    version: String,
    icon: (@Composable () -> Unit)?,
    description: String?,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(PvotSpacing.L),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        icon?.invoke()
        Text(
            text = appName,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.pvot_about_version, version),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (description != null) {
            Text(
                text = description,
                modifier = Modifier.padding(top = PvotSpacing.S),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun rememberLinkOpener(): (String) -> Unit {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val failure = stringResource(R.string.pvot_about_link_failed)
    return { url ->
        try {
            uriHandler.openUri(url)
        } catch (_: IllegalArgumentException) {
            Toast.makeText(context, failure, Toast.LENGTH_SHORT).show()
        }
    }
}
