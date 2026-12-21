// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.prauga.pvot.designsystem.theme.PvotSpacing

/**
 * Extra air above a section header, on top of the tile gap: sections sit 24dp apart, and a header
 * sits 8dp above what it names, so it reads as belonging to the block under it.
 */
internal val SectionGap = PvotSpacing.L

/**
 * The title every tab opens with: one size, one weight, and the same air under it on every screen,
 * so a new tab never starts a little higher, lower or larger than the last.
 */
@Composable
internal fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier =
            modifier.padding(top = PvotSpacing.S, bottom = PvotSpacing.M).semantics { heading() },
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
    )
}
