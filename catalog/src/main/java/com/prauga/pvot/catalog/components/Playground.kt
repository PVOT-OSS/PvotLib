// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.designsystem.components.PvotSegmentedControl
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.progress.PvotProgressRing
import com.prauga.pvot.designsystem.components.slider.PvotSlider
import com.prauga.pvot.designsystem.theme.PvotSpacing

private const val START = 0.6f
private const val PERCENT = 100

/**
 * A few of the library's controls to play with: the slider fills the ring, the choice colors it.
 */
@Composable
internal fun Playground(modifier: Modifier = Modifier) {
    var mood by rememberSaveable { mutableIntStateOf(0) }
    var amount by rememberSaveable { mutableFloatStateOf(START) }
    val scheme = MaterialTheme.colorScheme
    val colors = listOf(scheme.primary, scheme.secondary, scheme.tertiary)
    val color by animateColorAsState(colors[mood], label = "ring")
    val amountLabel = stringResource(R.string.home_try_amount)
    PvotListGroup(modifier.fillMaxWidth(), title = stringResource(R.string.home_try)) {
        item {
            PvotSegmentedControl(
                options = stringArrayResource(R.array.home_try_moods).toList(),
                selectedIndex = mood,
                onSelect = { mood = it },
                modifier = Modifier.fillMaxWidth().padding(PvotSpacing.M),
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(PvotSpacing.M),
                horizontalArrangement = Arrangement.spacedBy(PvotSpacing.L),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PvotSlider(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.weight(1f).semantics { contentDescription = amountLabel },
                )
                PvotProgressRing(
                    progress = { amount },
                    modifier = Modifier.size(56.dp),
                    color = color,
                ) {
                    Text(
                        text = (amount * PERCENT).toInt().toString(),
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                    )
                }
            }
        }
    }
}
