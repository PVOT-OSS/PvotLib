// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.hub

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.button.PvotButtonStyle
import com.prauga.pvot.designsystem.motion.PvotPageTransitions
import com.prauga.pvot.designsystem.theme.PvotShapes
import com.prauga.pvot.designsystem.theme.PvotSpacing

private enum class StackPage {
    Inbox,
    Message,
    Compose,
}

@Composable
internal fun PageTransitionsDemo(modifier: Modifier = Modifier) {
    var page by remember { mutableStateOf(StackPage.Inbox) }
    AnimatedContent(
        targetState = page,
        modifier = modifier.fillMaxWidth().height(220.dp).clip(PvotShapes.Card),
        transitionSpec = {
            when {
                targetState == StackPage.Message -> PvotPageTransitions.push()
                targetState == StackPage.Compose -> PvotPageTransitions.presentSheet()
                initialState == StackPage.Message -> PvotPageTransitions.pop()
                else -> PvotPageTransitions.dismissSheet()
            }
        },
        label = "stack",
    ) { shown ->
        StackPageContent(page = shown, onNavigate = { page = it })
    }
}

@Composable
private fun StackPageContent(page: StackPage, onNavigate: (StackPage) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier =
            Modifier.fillMaxSize()
                .background(
                    when (page) {
                        StackPage.Inbox -> colors.surfaceContainer
                        StackPage.Message -> colors.surfaceContainerHigh
                        StackPage.Compose -> colors.primaryContainer
                    },
                )
                .padding(PvotSpacing.L),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
    ) {
        Text(
            text =
                when (page) {
                    StackPage.Inbox -> "Inbox"
                    StackPage.Message -> "A message, pushed"
                    StackPage.Compose -> "A draft, presented"
                },
            style = MaterialTheme.typography.titleMedium,
            color = if (page == StackPage.Compose) colors.onPrimaryContainer else colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (page == StackPage.Inbox) {
            PvotButton(
                text = "Open a message",
                onClick = { onNavigate(StackPage.Message) },
                modifier = Modifier.fillMaxWidth(),
            )
            PvotButton(
                text = "Compose",
                onClick = { onNavigate(StackPage.Compose) },
                modifier = Modifier.fillMaxWidth(),
                style = PvotButtonStyle.Tonal,
            )
        } else {
            PvotButton(
                text = "Back",
                onClick = { onNavigate(StackPage.Inbox) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
