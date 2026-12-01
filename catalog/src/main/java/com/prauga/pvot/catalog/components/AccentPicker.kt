// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.R as PvotR
import com.prauga.pvot.designsystem.effects.pvotPressScale
import com.prauga.pvot.designsystem.motion.PvotMotion
import com.prauga.pvot.designsystem.theme.PvotAccent
import com.prauga.pvot.designsystem.theme.PvotSpacing

/**
 * A row of the accent presets, each a swatch of the accent and its partner. Picking one re-tints the
 * whole catalog, which eases to the new hue.
 */
@Composable
internal fun AccentPicker(
    selected: PvotAccent,
    onSelect: (PvotAccent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val scroll = rememberScrollState()
    // Open with the chosen accent in view: it may be at the far end of the row.
    LaunchedEffect(Unit) {
        val index = PvotAccent.Presets.indexOf(selected).coerceAtLeast(0)
        scroll.scrollTo(scroll.maxValue * index / (PvotAccent.Presets.size - 1).coerceAtLeast(1))
    }
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(scroll),
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
        ) {
            PvotAccent.Presets.forEach { accent ->
                AccentSwatch(
                    accent = accent,
                    selected = accent == selected,
                    onClick = {
                        if (accent != selected) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(accent)
                        }
                    },
                )
            }
        }
        Text(
            text = selected.name,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = PvotSpacing.S, start = PvotSpacing.XS),
        )
    }
}

@Composable
private fun AccentSwatch(accent: PvotAccent, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val ring by
        animateFloatAsState(
            targetValue = if (selected) 1f else 0f,
            animationSpec = PvotMotion.pressSpring(),
            label = "accentRing",
        )
    Box(
        modifier =
            Modifier.size(52.dp)
                .clip(CircleShape)
                .pvotPressScale(interaction)
                .clickable(interaction, indication = null, role = Role.RadioButton, onClick = onClick)
                .semantics {
                    contentDescription = accent.name
                    this.selected = selected
                },
        contentAlignment = Alignment.Center,
    ) {
        // The ring grows out from behind the swatch when it is chosen.
        Box(
            Modifier.size(48.dp)
                .scale(0.8f + 0.2f * ring)
                .border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = ring), CircleShape)
        )
        Box(
            modifier =
                Modifier.size(38.dp)
                    .scale(1f - 0.08f * ring)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(accent.main, accent.partner))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(PvotR.drawable.pvot_ic_check),
                contentDescription = null,
                tint = accent.onMain,
                modifier = Modifier.size(20.dp).scale(ring),
            )
        }
    }
}
