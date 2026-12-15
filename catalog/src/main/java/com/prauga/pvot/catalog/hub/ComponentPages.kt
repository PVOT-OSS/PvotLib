// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.hub

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.GlassDemo
import com.prauga.pvot.catalog.components.GlassPanel
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.coreui.PvotErrorContent
import com.prauga.pvot.coreui.PvotLoadingContent
import com.prauga.pvot.coreui.PvotSectionHeader
import com.prauga.pvot.designsystem.components.PvotBottomSheet
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.PvotChoiceSheet
import com.prauga.pvot.designsystem.components.PvotDialog
import com.prauga.pvot.designsystem.components.PvotDialogAction
import com.prauga.pvot.designsystem.components.PvotDialogActionStyle
import com.prauga.pvot.designsystem.components.PvotDialogContent
import com.prauga.pvot.designsystem.components.PvotOnboardingSheet
import com.prauga.pvot.designsystem.components.PvotPageSheet
import com.prauga.pvot.designsystem.components.PvotPersistentSheet
import com.prauga.pvot.designsystem.components.PvotSearchField
import com.prauga.pvot.designsystem.components.PvotSheetDetent
import com.prauga.pvot.designsystem.components.PvotSheetItem
import com.prauga.pvot.designsystem.components.PvotSkeleton
import com.prauga.pvot.designsystem.components.PvotStatus
import com.prauga.pvot.designsystem.components.PvotTileGrid
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.button.PvotButtonStyle
import com.prauga.pvot.designsystem.components.picker.PvotClockPicker
import com.prauga.pvot.designsystem.components.picker.PvotDurationPicker
import com.prauga.pvot.designsystem.components.picker.PvotTimePickerDialog
import com.prauga.pvot.designsystem.components.rememberPvotPageSheetState
import com.prauga.pvot.designsystem.components.rememberPvotPersistentSheetState
import com.prauga.pvot.designsystem.components.slider.PvotRangeSlider
import com.prauga.pvot.designsystem.components.slider.PvotSlider
import com.prauga.pvot.designsystem.components.textfield.PvotTextField
import com.prauga.pvot.designsystem.motion.PvotDurations
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.navigation.PvotNavBar
import com.prauga.pvot.designsystem.navigation.PvotNavBarItem
import com.prauga.pvot.designsystem.navigation.PvotTabItem
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.launch

// ───────────────────────────── Navigation bar ─────────────────────────────

private val NavTabs =
    listOf(
        PvotTabItem(R.drawable.ic_home, R.string.tab_home, R.string.cd_home),
        PvotTabItem(R.drawable.ic_apps, R.string.tab_apps, R.string.cd_apps),
        PvotTabItem(R.drawable.ic_catalog, R.string.tab_catalog, R.string.cd_catalog),
        PvotTabItem(R.drawable.ic_about, R.string.tab_about, R.string.cd_about),
    )

@Composable
internal fun NavBarPage(onBack: () -> Unit) {
    var compact by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }
    var slotTab by remember { mutableIntStateOf(0) }
    DetailPage(
        title = "Navigation bar",
        summary =
            "A floating bar of bare icons; the selected one opens into a pill. Drag a finger " +
                "along the bar and a lens follows it, previewing items; lift to select. Compact " +
                "mode shrinks it to icons.",
        onBack = onBack,
        code =
            "PvotNavBar(\n    selectedTab = selectedTab,\n    onTabClick = { selectedTab = it },\n" +
                "    tabs = tabs,\n    compact = scrolledDown\n)",
    ) {
        DemoSection(title = "Tab list", caption = "Selected: ${stringTab(tab)}") {
            PvotNavBar(
                selectedTab = tab,
                onTabClick = { tab = it },
                tabs = NavTabs,
                compact = compact,
            )
            OptionSwitch(label = "Compact", checked = compact, onCheckedChange = { compact = it })
        }
        DemoSection(
            title = "Slots",
            caption = "Your own icon and label content in PvotNavBarItem",
        ) {
            PvotNavBar(compact = compact) {
                NavTabs.forEachIndexed { index, item ->
                    PvotNavBarItem(
                        selected = index == slotTab,
                        onClick = { slotTab = index },
                        icon = {
                            Icon(
                                painter = painterResource(item.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        },
                        label = { Text(text = stringTab(index), maxLines = 1) },
                    )
                }
            }
        }
    }
}

private fun stringTab(index: Int) = listOf("Home", "Apps", "Catalog", "About")[index]

// ───────────────────────────── Cards ─────────────────────────────

@Composable
internal fun CardsPage(onBack: () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    DetailPage(
        title = "Card",
        summary =
            "A rounded, translucent surface. Give it onClick and it becomes a button with " +
                "press feedback; leave it out and it is just a container.",
        onBack = onBack,
        code =
            "PvotCard(onClick = { open() }) {\n    Text(\"Tap me\", Modifier.padding(PvotSpacing.L))\n}",
    ) {
        DemoSection(title = "Static", framed = false) {
            PvotCard(modifier = Modifier.fillMaxWidth()) {
                CardBody("A static card", "No onClick, so no press feedback.")
            }
        }
        DemoSection(title = "Clickable", caption = "Tapped $taps times", framed = false) {
            PvotCard(modifier = Modifier.fillMaxWidth(), onClick = { taps++ }) {
                CardBody("A clickable card", "Press and hold: it squashes on a spring.")
            }
        }
        DemoSection(
            title = "Expandable",
            caption = "Content changes size with animateContentSize",
            framed = false,
        ) {
            PvotCard(
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                onClick = { expanded = !expanded },
            ) {
                CardBody(
                    title = if (expanded) "Tap to collapse" else "Tap to expand",
                    body =
                        if (expanded) {
                            "Cards can grow to show more. Keep the motion short and let the neighbours " +
                                "slide with it so the page never jumps."
                        } else {
                            "Hidden detail inside."
                        },
                )
            }
        }
        DemoSection(title = "Outlined", framed = false) {
            PvotCard(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                CardBody("An outlined card", "Pass border for emphasis without a heavier fill.")
            }
        }
        DemoSection(title = "Disabled", framed = false) {
            PvotCard(modifier = Modifier.fillMaxWidth(), onClick = {}, enabled = false) {
                CardBody("A disabled card", "enabled = false mutes it and ignores taps.")
            }
        }
        DemoSection(
            title = "Tile grid",
            caption = "Equal tiles with an icon, a title and a value",
            framed = false,
        ) {
            PvotTileGrid(
                title = "Saved in this backup",
                status = PvotStatus.Good,
                actionLabel = "See all",
                onAction = {},
            ) {
                tile(
                    "Photos",
                    "9,013 items",
                    icon = { Icon(painterResource(R.drawable.ic_t_camera), null) },
                    onClick = {},
                )
                tile(
                    "Contacts",
                    "512 contacts",
                    icon = { Icon(painterResource(R.drawable.ic_t_user), null) },
                    onClick = {},
                )
                tile(
                    "Messages",
                    "594 MB",
                    icon = { Icon(painterResource(R.drawable.ic_t_message_circle), null) },
                )
                tile(
                    "Calendar",
                    "3 calendars",
                    icon = { Icon(painterResource(R.drawable.ic_t_calendar), null) },
                )
                tile("Notes", "45 items")
            }
        }
    }
}

@Composable
private fun CardBody(title: String, body: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(PvotSpacing.L),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val DemoWords =
    listOf(
        "abandon",
        "ability",
        "able",
        "about",
        "above",
        "absent",
        "absorb",
        "abstract",
        "absurd",
        "abuse",
        "access",
        "accident",
    )

@Composable
private fun OnboardingDemo(
    visible: Boolean,
    step: Int,
    onStep: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val icon: @Composable () -> Unit = {
        Icon(painterResource(R.drawable.ic_t_check), null, modifier = Modifier.size(56.dp))
    }
    when (step) {
        0 ->
            PvotOnboardingSheet(
                visible = visible,
                title = "Back up this phone",
                message =
                    "Your photos, contacts and apps are saved to a drive you choose, encrypted with a key only you hold.",
                icon = icon,
                primaryActionLabel = "Continue",
                onPrimaryAction = { onStep(1) },
                secondaryActionLabel = "Not now",
                onSecondaryAction = onClose,
                onDismissRequest = onClose,
            )
        1 ->
            PvotOnboardingSheet(
                visible = visible,
                title = "Save your recovery phrase",
                message =
                    "Write these 12 words down. They are the only way to open your backup on a new phone.",
                primaryActionLabel = "I saved it",
                onPrimaryAction = { onStep(2) },
                dismissible = false,
                secure = true,
            ) {
                DemoWords.chunked(3).forEachIndexed { row, words ->
                    Row(horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                        words.forEachIndexed { column, word ->
                            Text(
                                text = "${row * 3 + column + 1}. $word",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        else ->
            PvotOnboardingSheet(
                visible = visible,
                title = "You're all set",
                message = "The first backup starts the next time this phone is charging.",
                icon = icon,
                primaryActionLabel = "Done",
                onPrimaryAction = onClose,
                onDismissRequest = onClose,
            )
    }
}

// ───────────────────────────── Skeleton ─────────────────────────────

@Composable
internal fun SkeletonPage(onBack: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    DetailPage(
        title = "Skeleton",
        summary =
            "A shimmering placeholder for content that is on its way. Match the shape of what " +
                "will replace it and crossfade, so the page doesn't jump when data lands.",
        onBack = onBack,
        code =
            "if (loading) {\n    PvotSkeleton(Modifier.fillMaxWidth().height(16.dp))\n} else {\n    Text(title)\n}",
    ) {
        DemoSection(title = "Loading to loaded", caption = "Flip the switch to see the handoff") {
            Crossfade(
                targetState = loading,
                animationSpec = tween(PvotDurations.Medium),
                label = "skeletonHandoff",
            ) { isLoading ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isLoading) {
                        PvotSkeleton(modifier = Modifier.size(48.dp), shape = CircleShape)
                        Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                            PvotSkeleton(Modifier.fillMaxWidth(0.6f).height(16.dp))
                            PvotSkeleton(Modifier.fillMaxWidth().height(12.dp))
                            PvotSkeleton(Modifier.fillMaxWidth(0.8f).height(12.dp))
                        }
                    } else {
                        IconBadge(icon = R.drawable.ic_t_check, size = 48)
                        Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS)) {
                            Text(
                                "Loaded",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                "The real content takes the placeholder's place.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            OptionSwitch(label = "Loading", checked = loading, onCheckedChange = { loading = it })
        }
        DemoSection(
            title = "Shapes",
            caption = "The default has 8dp corners; pass shape for avatars and pills",
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PvotSkeleton(Modifier.size(56.dp), shape = CircleShape)
                PvotSkeleton(Modifier.size(width = 120.dp, height = 56.dp))
                PvotSkeleton(Modifier.size(width = 80.dp, height = 32.dp), shape = CircleShape)
            }
        }
    }
}

// ───────────────────────────── Pickers ─────────────────────────────

@Composable
internal fun PickersPage(onBack: () -> Unit) {
    var time by remember { mutableStateOf(LocalTime.of(7, 30)) }
    var duration by remember { mutableStateOf(25.minutes) }
    var timeDialog by remember { mutableStateOf(false) }
    DetailPage(
        title = "Pickers",
        summary =
            "Wheel pickers for a time of day and for a duration. They speak java.time and " +
                "kotlin.time, snap to values and follow the theme.",
        onBack = onBack,
        code =
            "var time by remember { mutableStateOf(LocalTime.of(7, 30)) }\n" +
                "PvotClockPicker(time = time, onTimeChange = { time = it })",
    ) {
        DemoSection(
            title = "Clock picker",
            caption = "Selected ${time.format(DateTimeFormatter.ofPattern("HH:mm"))}",
        ) {
            PvotClockPicker(time = time, onTimeChange = { time = it })
            Row(horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                TextButton(onClick = { time = LocalTime.now().withSecond(0).withNano(0) }) {
                    Text("Set to now")
                }
                TextButton(onClick = { timeDialog = true }) { Text("In a dialog") }
            }
        }
        DemoSection(
            title = "Duration picker",
            caption =
                "Selected " +
                    duration.toComponents { h, m, s, _ ->
                        String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
                    },
        ) {
            PvotDurationPicker(duration = duration, onDurationChange = { duration = it })
            Row(horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                listOf(5, 25, 60).forEach { m ->
                    TextButton(onClick = { duration = m.minutes }) { Text("$m min") }
                }
            }
        }
    }
    PvotTimePickerDialog(
        visible = timeDialog,
        initial = time,
        onDismiss = { timeDialog = false },
        onConfirm = {
            time = it
            timeDialog = false
        },
    )
}

// ───────────────────────────── State content ─────────────────────────────

private enum class DemoState(val label: String) {
    Loading("Loading"),
    Empty("Empty"),
    Error("Error"),
    Success("Loaded"),
}

@Composable
internal fun StatesPage(onBack: () -> Unit) {
    var state by remember { mutableStateOf(DemoState.Loading) }
    var retries by remember { mutableIntStateOf(0) }
    DetailPage(
        title = "State content",
        summary =
            "What a screen shows while it loads, when there is nothing to list and when " +
                "something fails. Model it as UiState and switch between the matching components.",
        onBack = onBack,
        code =
            "when (val s = uiState) {\n    UiState.Loading -> PvotLoadingContent()\n" +
                "    is UiState.Error -> PvotErrorContent(title, s.message, onRetry)\n    is UiState.Success -> Content(s.data)\n}",
    ) {
        DemoSection(title = "UiState", caption = "Pick a state; the content cross-fades") {
            ChoiceChips(DemoState.entries, state, { state = it }, { it.label })
            AnimatedContent(
                targetState = state,
                modifier = Modifier.fillMaxWidth().height(220.dp),
                transitionSpec = {
                    fadeIn(
                        tween(PvotDurations.Medium, delayMillis = PvotDurations.Short / 2),
                    ) togetherWith fadeOut(tween(PvotDurations.Short))
                },
                label = "stateContent",
            ) { shown ->
                Box(
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when (shown) {
                        DemoState.Loading -> PvotLoadingContent()
                        DemoState.Empty ->
                            PvotEmptyContent(
                                message = "No recent calls",
                                icon = {
                                    Icon(
                                        painterResource(R.drawable.ic_t_phone),
                                        contentDescription = null,
                                    )
                                },
                                actionLabel = "Open dialpad",
                                onAction = { state = DemoState.Success },
                            )
                        DemoState.Error ->
                            PvotErrorContent(
                                title = "Couldn't load",
                                message =
                                    "Check your connection and try again. Retried $retries times.",
                                onRetry = { retries++ },
                            )
                        DemoState.Success ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
                            ) {
                                repeat(3) { index ->
                                    GlassPanel(
                                        modifier = Modifier.fillMaxWidth().pvotReveal(index),
                                    ) {
                                        Text(
                                            text = "Item ${index + 1}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(PvotSpacing.L),
                                        )
                                    }
                                }
                            }
                    }
                }
            }
        }
        DemoSection(title = "Empty, message only", caption = "Icon and action are optional") {
            PvotEmptyContent(message = "Nothing here yet")
        }
        DemoSection(title = "Section header", caption = "Titles a group of items") {
            PvotSectionHeader(modifier = Modifier.fillMaxWidth(), title = "Recent apps")
        }
    }
}

// ───────────────────────────── Slider ─────────────────────────────

@Composable
internal fun SliderPage(onBack: () -> Unit) {
    var volume by remember { mutableFloatStateOf(0.4f) }
    var level by remember { mutableFloatStateOf(3f) }
    var range by remember { mutableStateOf(20f..70f) }
    var brightness by remember { mutableFloatStateOf(0.7f) }
    var enabled by remember { mutableStateOf(true) }
    DetailPage(
        title = "Slider",
        summary =
            "Pvot's own slider: a slim track and one round thumb. Touch anywhere to jump, " +
                "drag to scrub; under the finger the thumb lifts into a lens that swells the " +
                "track. It replaces the Material slider everywhere in Pvot.",
        onBack = onBack,
        code =
            "var value by remember { mutableFloatStateOf(0.4f) }\n" +
                "PvotSlider(value = value, onValueChange = { value = it })\n\n" +
                "PvotSlider(\n    value = level,\n    onValueChange = { level = it },\n" +
                "    valueRange = 0f..6f,\n    steps = 5\n)",
    ) {
        DemoSection(title = "Continuous", caption = "Volume ${(volume * 100).toInt()}%") {
            PvotSlider(value = volume, onValueChange = { volume = it }, enabled = enabled)
            OptionSwitch(label = "Enabled", checked = enabled, onCheckedChange = { enabled = it })
        }
        DemoSection(
            title = "Stepped",
            caption = "Level ${level.toInt()} of 6; snaps and ticks on each stop",
        ) {
            PvotSlider(
                value = level,
                onValueChange = { level = it },
                valueRange = 0f..6f,
                steps = 5,
                enabled = enabled,
            )
        }
        DemoSection(
            title = "Range",
            caption =
                "${range.start.toInt()} to ${range.endInclusive.toInt()}; the thumbs never cross",
        ) {
            PvotRangeSlider(
                value = range,
                onValueChange = { range = it },
                valueRange = 0f..100f,
                enabled = enabled,
            )
        }
        DemoSection(title = "With icons", caption = "Brightness ${(brightness * 100).toInt()}%") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
            ) {
                Icon(
                    painterResource(R.drawable.ic_t_eye_off),
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PvotSlider(
                    value = brightness,
                    onValueChange = { brightness = it },
                    modifier = Modifier.weight(1f),
                    enabled = enabled,
                )
                Icon(
                    painterResource(R.drawable.ic_t_eye),
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ───────────────────────────── Dialogs & sheets ─────────────────────────────

@Composable
internal fun OverlaysPage(onBack: () -> Unit) {
    var alert by remember { mutableStateOf(false) }
    var onboarding by remember { mutableStateOf(false) }
    var onboardingStep by remember { mutableIntStateOf(0) }
    var destructive by remember { mutableStateOf(false) }
    var rename by remember { mutableStateOf(false) }
    var actions by remember { mutableStateOf(false) }
    var filters by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }
    var pageSheet by remember { mutableStateOf(false) }
    var choice by remember { mutableIntStateOf(1) }
    var name by remember { mutableStateOf("Morning routine") }
    var draft by remember { mutableStateOf(name) }
    var radius by remember { mutableFloatStateOf(5f) }
    var topics by remember { mutableStateOf(setOf("Design")) }
    val send = rememberSnackbarSender()
    val haptics = LocalHapticFeedback.current

    DetailPage(
        title = "Dialogs & sheets",
        summary =
            "Dialogs interrupt for one decision; sheets keep the screen behind them in view. " +
                "Both ease in and out, and both are driven by a plain visible flag.",
        onBack = onBack,
        code =
            "PvotDialog(\n    visible = show,\n    onDismissRequest = { show = false },\n" +
                "    title = \"Delete this item?\",\n    message = \"You can't undo this.\",\n    destructive = true,\n" +
                "    icon = { Icon(painterResource(R.drawable.ic_trash), null) }\n) {\n" +
                "    PvotDialogAction(\"Delete\", onClick = ::delete, style = PvotDialogActionStyle.Destructive)\n" +
                "    PvotDialogAction(\"Cancel\", onClick = { show = false })\n}\n\n" +
                "PvotBottomSheet(visible = open, onDismissRequest = { open = false }, title = \"Share\") {\n" +
                "    PvotSheetItem(title = \"Copy link\", onClick = ::copy)\n}\n\n" +
                "PvotPersistentSheet(state = rememberPvotPersistentSheetState(), peekHeight = 72.dp) {\n" +
                "    SearchField()\n}\n\n" +
                "val sheet = rememberPvotPageSheetState()\n" +
                "PvotPageSheet(onDismissRequest = { composing = false }, state = sheet) {\n" +
                "    Composer(onSend = { scope.launch { sheet.hide(); composing = false } })\n}",
    ) {
        DemoSection(title = "Dialogs", caption = "Tap outside or go back to dismiss") {
            Button(onClick = { alert = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Confirm")
            }
            OutlinedButton(onClick = { destructive = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Destructive")
            }
            OutlinedButton(
                onClick = {
                    draft = name
                    rename = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("With a field")
            }
        }
        DemoSection(
            title = "Dialog card",
            caption =
                "PvotDialogContent: the card alone, for a window you already have. No title here",
        ) {
            PvotDialogContent(
                title = null,
                message = "Couldn't connect the call. Check the number and try again.",
            ) {
                PvotDialogAction(
                    "OK",
                    onClick = { send("Dismissed") },
                    style = PvotDialogActionStyle.Primary,
                )
            }
        }
        DemoSection(
            title = "Bottom sheets",
            caption = "Drag down, tap the scrim or go back to dismiss",
        ) {
            Button(onClick = { actions = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Action list")
            }
            OutlinedButton(onClick = { filters = true }, modifier = Modifier.fillMaxWidth()) {
                Text("With controls")
            }
            OutlinedButton(onClick = { choosing = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Choice: ${SnoozeChoices[choice]}")
            }
        }
        DemoSection(
            title = "Onboarding sheet",
            caption =
                "One sheet steps through a setup flow; the second step can't be dismissed or screenshotted",
        ) {
            TextButton(
                onClick = {
                    onboardingStep = 0
                    onboarding = true
                },
            ) {
                Text("Start setup")
            }
            OnboardingDemo(
                visible = onboarding,
                step = onboardingStep,
                onStep = { onboardingStep = it },
                onClose = { onboarding = false },
            )
        }
        DemoSection(
            title = "Page sheet",
            caption = "Nearly full height, like a compose sheet; Send slides it away with hide()",
        ) {
            PvotButton(
                text = "New message",
                onClick = { pageSheet = true },
                modifier = Modifier.fillMaxWidth(),
                style = PvotButtonStyle.Tonal,
            )
        }
        DemoSection(
            title = "Persistent sheet",
            caption = "Stays over content you can still use; drag it between three heights",
            framed = false,
        ) {
            PersistentSheetDemo()
        }
        DemoSection(title = "Snackbar", caption = "A brief message that fades itself") {
            TextButton(onClick = { send("This is a snackbar") }) { Text("Show snackbar") }
        }
    }

    PvotDialog(
        visible = alert,
        onDismissRequest = { alert = false },
        title = "Turn on notifications?",
        message = "We'll only tell you about things you asked to follow.",
        icon = { Icon(painterResource(R.drawable.ic_t_bell), null) },
    ) {
        PvotDialogAction(
            "Turn on",
            onClick = {
                alert = false
                send("Notifications on")
            },
            style = PvotDialogActionStyle.Primary,
        )
        PvotDialogAction("Not now", onClick = { alert = false })
    }
    PvotDialog(
        visible = destructive,
        onDismissRequest = { destructive = false },
        title = "Delete this item?",
        message = "It will be removed from every device. You can't undo this.",
        icon = { Icon(painterResource(R.drawable.ic_t_trash), null) },
        destructive = true,
    ) {
        PvotDialogAction(
            "Delete",
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                destructive = false
                send("Deleted")
            },
            style = PvotDialogActionStyle.Destructive,
        )
        PvotDialogAction("Keep it", onClick = { destructive = false })
    }
    PvotDialog(
        visible = rename,
        onDismissRequest = { rename = false },
        title = "Rename routine",
        content = {
            PvotTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = "Name",
                maxLength = 24,
            )
        },
    ) {
        PvotDialogAction(
            "Save",
            onClick = {
                name = draft.trim().ifEmpty { name }
                rename = false
                send("Renamed to $name")
            },
            style = PvotDialogActionStyle.Primary,
            enabled = draft.isNotBlank(),
        )
        PvotDialogAction("Cancel", onClick = { rename = false })
    }

    PvotChoiceSheet(
        visible = choosing,
        title = "Snooze length",
        entries = SnoozeChoices,
        selected = choice,
        onDismiss = { choosing = false },
        onSelect = {
            choice = it
            choosing = false
        },
    )
    PvotBottomSheet(visible = actions, onDismissRequest = { actions = false }, title = "Share") {
        listOf(
                Triple("Copy link", "Anyone with it can view", R.drawable.ic_t_copy),
                Triple(
                    "Send to a friend",
                    "Pick from your contacts",
                    R.drawable.ic_t_message_circle,
                ),
                Triple("Save for later", "Find it in your favorites", R.drawable.ic_t_heart),
            )
            .forEach { (title, subtitle, icon) ->
                PvotSheetItem(
                    title = title,
                    subtitle = subtitle,
                    icon = { Icon(painterResource(icon), null) },
                    onClick = {
                        actions = false
                        send(title)
                    },
                )
            }
        PvotSheetItem(
            title = "Remove",
            icon = { Icon(painterResource(R.drawable.ic_t_trash), null) },
            destructive = true,
            onClick = {
                actions = false
                send("Removed")
            },
        )
    }
    if (pageSheet) {
        PageSheetDemo(
            onClose = { pageSheet = false },
            onSend = {
                pageSheet = false
                send("Message sent")
            },
        )
    }
    PvotBottomSheet(visible = filters, onDismissRequest = { filters = false }, title = "Filters") {
        Column(
            modifier = Modifier.padding(horizontal = PvotSpacing.S),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        ) {
            ChoiceChips(
                options = listOf("Design", "Android", "Compose", "Motion"),
                selected = topics.first(),
                onSelect = { topics = setOf(it) },
                label = { it },
            )
            OptionSlider(
                label = "Max distance",
                value = radius,
                onValueChange = { radius = it },
                valueRange = 1f..20f,
                valueText = "${radius.toInt()} km",
            )
            PvotDialogAction(
                "Show results",
                onClick = {
                    filters = false
                    send("${topics.first()} within ${radius.toInt()} km")
                },
                style = PvotDialogActionStyle.Primary,
            )
        }
    }
}

@Composable
private fun PageSheetDemo(onClose: () -> Unit, onSend: () -> Unit) {
    val state = rememberPvotPageSheetState()
    val scope = rememberCoroutineScope()
    var to by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    PvotPageSheet(onDismissRequest = onClose, state = state) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = PvotSpacing.L)
                    .padding(bottom = PvotSpacing.L),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PvotButton(
                    text = "Cancel",
                    onClick = { scope.launch { state.hide() }.invokeOnCompletion { onClose() } },
                    style = PvotButtonStyle.Text,
                )
                Text(
                    text = "New message",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                PvotButton(
                    text = "Send",
                    onClick = { scope.launch { state.hide() }.invokeOnCompletion { onSend() } },
                    enabled = to.isNotBlank(),
                )
            }
            PvotTextField(
                value = to,
                onValueChange = { to = it },
                modifier = Modifier.fillMaxWidth(),
                label = "To",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            PvotTextField(
                value = subject,
                onValueChange = { subject = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Subject",
                singleLine = true,
            )
            PvotTextField(
                value = body,
                onValueChange = { body = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Message",
                minLines = 6,
            )
        }
    }
}

@Composable
private fun PersistentSheetDemo() {
    val state = rememberPvotPersistentSheetState()
    val scope = rememberCoroutineScope()
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(440.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.tertiaryContainer,
                        ),
                    ),
                ),
    ) {
        Text(
            text = "Showing: ${state.currentDetent}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(PvotSpacing.L),
        )
        PvotPersistentSheet(state = state, peekHeight = 72.dp, windowInsets = WindowInsets(0)) {
            PvotSheetItem(
                title = "Search",
                subtitle = "Tap to open, or drag the sheet",
                icon = { Icon(painterResource(R.drawable.ic_t_search), null) },
                onClick = { scope.launch { state.animateTo(PvotSheetDetent.Expanded) } },
            )
            listOf("Home", "Work", "Recent place").forEach { place ->
                PvotSheetItem(
                    title = place,
                    icon = { Icon(painterResource(R.drawable.ic_t_heart), null) },
                    onClick = { scope.launch { state.animateTo(PvotSheetDetent.Collapsed) } },
                )
            }
        }
    }
}

// ───────────────────────────── Text fields ─────────────────────────────

@Composable
internal fun InputsPage(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var bio by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var glassQuery by remember { mutableStateOf("") }
    var enabled by remember { mutableStateOf(true) }
    val emailInvalid = email.isNotEmpty() && !email.contains("@")
    DetailPage(
        title = "Text fields",
        summary =
            "A soft filled field. The label rests inside and floats up as you type, a ring fades " +
                "in on focus, and a field that turns invalid shakes once. The whole surface is the tap target.",
        onBack = onBack,
        code =
            "PvotTextField(\n    value = email,\n    onValueChange = { email = it },\n    label = \"Email\",\n" +
                "    isError = invalid,\n" +
                "    supportingText = if (invalid) \"Enter a valid email\" else null\n)\n\n" +
                "PvotSearchField(\n    query = query,\n    onQueryChange = { query = it },\n" +
                "    onSearch = ::search\n)",
    ) {
        DemoSection(title = "Basic", caption = "Tap anywhere on the field", framed = false) {
            PvotTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Name",
                supportingText = "How should we address you?",
                singleLine = true,
                enabled = enabled,
            )
            OptionSwitch(label = "Enabled", checked = enabled, onCheckedChange = { enabled = it })
        }
        DemoSection(
            title = "Validation",
            caption = "Type an address without an @ and it shakes",
            framed = false,
        ) {
            PvotTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Email",
                singleLine = true,
                isError = emailInvalid,
                supportingText = if (emailInvalid) "Enter a valid email" else "We never share it",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                enabled = enabled,
            )
        }
        DemoSection(
            title = "Password",
            caption = "The trailing button reveals the text",
            framed = false,
        ) {
            PvotTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Password",
                singleLine = true,
                visualTransformation =
                    if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                leadingIcon = { Icon(painterResource(R.drawable.ic_t_settings), null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            painter =
                                painterResource(
                                    if (showPassword) R.drawable.ic_t_eye_off
                                    else R.drawable.ic_t_eye,
                                ),
                            contentDescription =
                                if (showPassword) "Hide password" else "Show password",
                        )
                    }
                },
                enabled = enabled,
            )
        }
        DemoSection(
            title = "Multiline with counter",
            caption = "Stops accepting text at the limit",
            framed = false,
        ) {
            PvotTextField(
                value = bio,
                onValueChange = { bio = it },
                modifier = Modifier.fillMaxWidth(),
                label = "Bio",
                minLines = 3,
                maxLength = 80,
                enabled = enabled,
            )
        }
        DemoSection(
            title = "Search",
            caption = "Pill shape, icons and a placeholder",
            framed = false,
        ) {
            PvotTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Search",
                singleLine = true,
                shape = CircleShape,
                leadingIcon = { Icon(painterResource(R.drawable.ic_t_search), null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(painterResource(R.drawable.ic_t_x), "Clear")
                        }
                    }
                },
                enabled = enabled,
            )
        }
        DemoSection(
            title = "Glass search field",
            caption = "PvotSearchField: a glass capsule with a clear button and no focus ring",
            framed = false,
        ) {
            val send = rememberSnackbarSender()
            PvotSearchField(
                query = glassQuery,
                onQueryChange = { glassQuery = it },
                modifier = Modifier.fillMaxWidth(),
                onSearch = { send("Searching for \"$glassQuery\"") },
            )
        }
        DemoSection(title = "Read only", framed = false) {
            PvotTextField(
                value = "pvot-oss@example.com",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = "Account",
                readOnly = true,
                singleLine = true,
                enabled = enabled,
            )
        }
    }
}

// ───────────────────────────── Glass ─────────────────────────────

@Composable
internal fun GlassPage(onBack: () -> Unit) {
    DetailPage(
        title = "Glass",
        summary =
            "Surfaces that show what is behind them. Experimental: this is the first cut and " +
                "is being reworked for speed on low-end devices.",
        onBack = onBack,
        code =
            "val backdrop = rememberPvotGlassBackdrop()\n\nBox(Modifier.pvotGlassBackdrop(backdrop)) { Content() }\n" +
                "PvotGlassCard(backdrop = backdrop) { Text(\"On glass\") }",
    ) {
        DemoSection(
            title = "Live demo",
            caption = "Glass card and button over a moving background",
            framed = false,
        ) {
            GlassDemo()
        }
        DemoSection(
            title = "Materials",
            caption =
                "Pick by what sits on the glass: text only on Regular or Thick, whose surface tint keeps it readable",
            framed = false,
        ) {
            GlassMaterialsDemo()
        }
        DemoSection(
            title = "Build your own",
            caption =
                "Modifier.pvotGlassSurface is the recipe every glass control uses: press, shadow, edge, glass, rim, click",
            framed = false,
        ) {
            BuildYourOwnGlassDemo()
        }
    }
}

private val SnoozeChoices = listOf("5 minutes", "10 minutes", "15 minutes", "30 minutes")
