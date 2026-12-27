// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.hub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.GlassPanel
import com.prauga.pvot.catalog.components.ScreenFrame
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.PvotSwitch
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.button.PvotButtonStyle
import com.prauga.pvot.designsystem.components.slider.PvotSlider
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlinx.coroutines.launch

internal val LocalCatalogSnackbar = staticCompositionLocalOf { SnackbarHostState() }

internal val SectionGap = PvotSpacing.Section
internal val ItemGap = PvotSpacing.M

@Composable
internal fun rememberCopier(): (text: String, message: String) -> Unit {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val snackbar = LocalCatalogSnackbar.current
    val scope = rememberCoroutineScope()
    return { text, message ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("pvot", text))
        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }
}

@Composable
internal fun rememberSnackbarSender(): (String) -> Unit {
    val snackbar = LocalCatalogSnackbar.current
    val scope = rememberCoroutineScope()
    return { message ->
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }
}

@Composable
internal fun DetailPage(
    title: String,
    summary: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    code: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val listState = rememberLazyListState()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos {}
        entered = true
    }
    ScreenFrame(
        title = title,
        scrolled = rememberPvotTopBarCompact(listState),
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        onBack = onBack,
    ) {
        PvotScreen(
            modifier = Modifier.fillMaxSize().imePadding(),
            state = listState,
            contentPadding = PvotScreenDefaults.contentPadding(top = PvotSpacing.S),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(SectionGap),
        ) {
            item(key = "summary") {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!entered) return@PvotScreen
            item(key = "demos") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SectionGap),
                    content = content,
                )
            }
            if (code != null) {
                item(key = "usage") {
                    DemoSection(title = "Usage", framed = false) { CodeBlock(code) }
                }
            }
        }
    }
}

@Composable
internal fun DemoSection(
    title: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    framed: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ItemGap),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            if (caption != null) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (framed) {
            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(PvotSpacing.L),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(ItemGap),
                    content = content,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(ItemGap), content = content)
        }
    }
}

@Composable
internal fun CodeBlock(code: String, modifier: Modifier = Modifier) {
    val copy = rememberCopier()
    GlassPanel(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(start = PvotSpacing.L, top = PvotSpacing.S, bottom = PvotSpacing.S),
            verticalAlignment = Alignment.Top,
        ) {
            SelectionContainer(modifier = Modifier.weight(1f)) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier =
                        Modifier.padding(top = PvotSpacing.S)
                            .horizontalScroll(rememberScrollState()),
                )
            }
            IconButton(onClick = { copy(code, "Code copied") }) {
                Icon(
                    painter = painterResource(R.drawable.ic_t_copy),
                    contentDescription = "Copy code",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
internal fun TextAction(label: String, onClick: () -> Unit) {
    PvotButton(label, onClick = onClick, style = PvotButtonStyle.Text)
}

@Composable
internal fun OptionSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        PvotSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
internal fun OptionSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    valueText: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        PvotSlider(value = value, onValueChange = onValueChange, valueRange = valueRange)
    }
}

@Composable
internal fun <T> ChoiceChips(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label(option)) },
                shape = CircleShape,
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
            )
        }
    }
}

@Composable
internal fun IconBadge(@DrawableRes icon: Int, modifier: Modifier = Modifier, size: Int = 44) {
    Box(
        modifier =
            modifier
                .size(size.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size((size / 2).dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
