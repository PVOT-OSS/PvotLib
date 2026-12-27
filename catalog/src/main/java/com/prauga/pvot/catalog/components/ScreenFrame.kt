// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.prauga.pvot.designsystem.motion.PvotDurations
import com.prauga.pvot.designsystem.navigation.PvotTopBar
import com.prauga.pvot.designsystem.navigation.PvotTopBarDefaults

/** A tab, or with [onBack] a page inside one: its title in a pinned bar, over [content]. */
@Composable
internal fun ScreenFrame(
    title: String,
    scrolled: Boolean,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val bar by
        animateColorAsState(
            targetValue = if (scrolled) scheme.surfaceContainer else Color.Transparent,
            animationSpec = tween(PvotDurations.Short),
            label = "screenBar",
        )
    Column(modifier.fillMaxSize()) {
        PvotTopBar(
            title = title,
            onBack = onBack,
            compact = true,
            backdrop = null,
            colors = PvotTopBarDefaults.themeColors().copy(compactContainerColor = bar),
            inlineTitle = onBack == null,
        )
        Box(
            modifier =
                Modifier.weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                    ),
            content = content,
        )
    }
}
