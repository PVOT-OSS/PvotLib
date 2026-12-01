// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.util.lerp
import com.prauga.pvot.designsystem.R
import com.prauga.pvot.designsystem.effects.PvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.PvotGlassDefaults
import com.prauga.pvot.designsystem.effects.pvotGlass
import com.prauga.pvot.designsystem.effects.pvotGlassRim
import com.prauga.pvot.designsystem.motion.PvotMotion
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * The tab-list [PvotNavBar]: a glass capsule of icons, as wide as its tabs, with an accent pill
 * that glides to the selected one.
 *
 * Hold and scrub: press anywhere and either rest for [PvotNavBarDefaults.ScrubHoldMillis] or start
 * sliding, and the pill lifts into a lighter lens that follows the finger, each icon lighting as
 * it passes under, with a tick at every tab. Letting go settles the lens on the nearest tab and
 * selects it; a plain tap selects directly. Every movement is critically damped.
 *
 * Compact: the capsule eases into a slimmer, lower form inside a fixed full-height slot, so the
 * content's clearance never changes. The pill's position and lift and the compact morph are read
 * only in layout and draw, so a glide, a scrub or the morph never recomposes the bar.
 */
@Composable
internal fun TabNavBar(
    selectedTab: Int,
    onTabClick: (Int) -> Unit,
    tabs: List<PvotTabItem>,
    selectedIconRes: (PvotTabItem) -> Int,
    selectedDescriptionRes: (PvotTabItem) -> Int,
    modifier: Modifier,
    backdrop: PvotGlassBackdrop?,
    sizes: PvotNavBarSizes,
    colors: PvotNavBarColors,
    compact: Boolean,
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val count = tabs.size.coerceAtLeast(1)
    val select by rememberUpdatedState(onTabClick)
    // 0 is the full bar, 1 compact: a slow, critically damped ease, interruptible mid-way.
    val shrink =
        animateFloatAsState(
            if (compact) 1f else 0f,
            PvotMotion.glideSpring(),
            label = "navCompact",
        )
    // The pill's position, in tabs, and how far it has lifted into the scrub lens.
    val position = remember { Animatable(selectedTab.coerceAtLeast(0).toFloat()) }
    val lift = remember { Animatable(0f) }
    var scrubbing by remember { mutableStateOf(false) }
    var releases by remember { mutableIntStateOf(0) }

    // Follow the selection, and settle back onto it after every release, even if the caller kept
    // the old tab.
    LaunchedEffect(selectedTab, releases) {
        if (!scrubbing && selectedTab >= 0) {
            position.animateTo(selectedTab.toFloat(), PvotMotion.restSpring())
        }
    }

    val glassIntensity = PvotGlassDefaults.currentIntensity()
    val glassStyle = PvotGlassDefaults.style(glassIntensity)
    val capsule = PvotGlassDefaults.CapsuleRadius

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = sizes.horizontalPadding, vertical = PvotSpacing.M),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val inner = sizes.contentPaddingHorizontal
        val barWidth = minOf(maxWidth, sizes.tabWidth * count + inner * 2)
        val compactWidth =
            minOf(barWidth, sizes.compactTabWidth * count + sizes.compactContentPadding * 2)
        Box(
            Modifier.layout { measurable, _ ->
                    // The capsule morphs inside a fixed full-height slot, resting on its bottom
                    // edge, so it lowers as it slims and nothing around it re-measures.
                    val t = shrink.value
                    val slotHeight = sizes.barHeight.roundToPx()
                    val width = lerp(barWidth.toPx(), compactWidth.toPx(), t).roundToInt()
                    val height =
                        lerp(sizes.barHeight.toPx(), sizes.compactBarHeight.toPx(), t).roundToInt()
                    val placeable = measurable.measure(Constraints.fixed(width, height))
                    layout(width, slotHeight) { placeable.place(0, slotHeight - height) }
                }
                .shadow(
                    sizes.barShadowElevation,
                    CircleShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = PvotGlassDefaults.ShadowAlpha),
                    spotColor = Color.Black.copy(alpha = PvotGlassDefaults.ShadowAlpha),
                )
                .then(
                    if (backdrop != null) {
                        with(PvotGlassDefaults) { Modifier.edge(glassIntensity, CircleShape) }
                            .pvotGlass(backdrop, capsule, glassStyle)
                            .pvotGlassRim(capsule, alpha = glassIntensity)
                    } else {
                        Modifier.clip(CircleShape).background(colors.containerColor)
                    }
                )
                .layout { measurable, constraints ->
                    // The inner padding eases from full to compact with the morph.
                    val pad =
                        lerp(
                                inner.toPx(),
                                sizes.compactContentPadding.toPx(),
                                shrink.value,
                            )
                            .roundToInt()
                    val placeable = measurable.measure(constraints.offset(-pad * 2, -pad * 2))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(pad, pad)
                    }
                }
                .pointerInput(count) {
                    // The width is read live: it changes as the bar morphs.
                    fun slot() = size.width.toFloat() / count
                    fun slotAt(x: Float) = (x / slot()).toInt().coerceIn(0, count - 1)
                    fun along(x: Float) = (x / slot() - 0.5f).coerceIn(0f, (count - 1).toFloat())

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var held = false
                        var released = false
                        // A tap, a hold or a slide.
                        val decided =
                            withTimeoutOrNull(PvotNavBarDefaults.ScrubHoldMillis) {
                                while (true) {
                                    val change =
                                        awaitPointerEvent().changes.firstOrNull {
                                            it.id == down.id
                                        } ?: return@withTimeoutOrNull
                                    if (!change.pressed) {
                                        released = true
                                        return@withTimeoutOrNull
                                    }
                                    if (
                                        abs(change.position.x - down.position.x) >
                                            viewConfiguration.touchSlop
                                    ) {
                                        held = true
                                        return@withTimeoutOrNull
                                    }
                                }
                            }
                        if (decided == null) held = true
                        if (released) {
                            val target = slotAt(down.position.x)
                            if (target != restingTab(position.value)) {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            }
                            select(target)
                            releases++
                            return@awaitEachGesture
                        }
                        if (!held) return@awaitEachGesture

                        // Scrubbing: the lens follows the finger.
                        scrubbing = true
                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        scope.launch { lift.animateTo(1f, PvotMotion.restSpring()) }
                        var hover = slotAt(down.position.x)
                        var x = down.position.x
                        scope.launch { position.animateTo(along(x), PvotMotion.quickSpring()) }
                        while (true) {
                            val change =
                                awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                    ?: break
                            if (!change.pressed) break
                            x = change.position.x
                            change.consume()
                            // Half way to the finger each frame: smooth, and close behind it.
                            scope.launch {
                                position.snapTo(lerp(position.value, along(x), FollowRate))
                            }
                            val now = slotAt(x)
                            if (now != hover) {
                                hover = now
                                haptics.performHapticFeedback(
                                    HapticFeedbackType.SegmentFrequentTick
                                )
                            }
                        }
                        scrubbing = false
                        scope.launch { lift.animateTo(0f, PvotMotion.restSpring()) }
                        select(hover)
                        releases++
                    }
                }
        ) {
            TabPill(position, lift, count, colors)
            Row(Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, tab ->
                    TabIcon(
                        tab = tab,
                        index = index,
                        selected = index == selectedTab,
                        selectedIconRes = selectedIconRes(tab),
                        selectedDescriptionRes = selectedDescriptionRes(tab),
                        position = position,
                        lift = lift,
                        shrink = shrink,
                        iconSize = sizes.collapsedIconSize,
                        colors = colors,
                        onClick = { select(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** The pill: a soft accent capsule at rest, a larger, lighter lens with a lit rim while scrubbing. */
@Composable
private fun BoxScope.TabPill(
    position: Animatable<Float, *>,
    lift: Animatable<Float, *>,
    count: Int,
    colors: PvotNavBarColors,
) {
    Box(
        Modifier.matchParentSize().layout { measurable, constraints ->
            val slot = constraints.maxWidth.toFloat() / count
            val l = lift.value
            // The lens grows a little past its tab and up toward the bar's edge while held.
            val width = (slot + PvotNavBarDefaults.ScrubLensGrow.toPx() * l).roundToInt()
            val height =
                (constraints.maxHeight + PvotNavBarDefaults.ScrubLensRise.toPx() * l).roundToInt()
            val placeable = measurable.measure(Constraints.fixed(width, height))
            layout(constraints.maxWidth, constraints.maxHeight) {
                val x = (slot * position.value + (slot - width) / 2f).roundToInt()
                placeable.place(x, (constraints.maxHeight - height) / 2)
            }
        }
    ) {
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer { alpha = 1f - lift.value }
                .clip(CircleShape)
                .background(colors.highlightColor)
        )
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer { alpha = lift.value }
                .clip(CircleShape)
                .background(colors.iconUnselectedColor.copy(alpha = PvotNavBarDefaults.ScrubLensAlpha))
                .pvotGlassRim(PvotGlassDefaults.CapsuleRadius)
        )
    }
}

@Composable
private fun TabIcon(
    tab: PvotTabItem,
    index: Int,
    selected: Boolean,
    @DrawableRes selectedIconRes: Int,
    @StringRes selectedDescriptionRes: Int,
    position: Animatable<Float, *>,
    lift: Animatable<Float, *>,
    shrink: State<Float>,
    iconSize: Dp,
    colors: PvotNavBarColors,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val description =
        stringResource(if (selected) selectedDescriptionRes else tab.contentDescriptionRes)
    val badgeDescription =
        pluralStringResource(R.plurals.pvot_nav_badge_description, tab.badgeCount, tab.badgeCount)
    val label = if (tab.badgeCount > 0) "$description, $badgeDescription" else description
    val outline = painterResource(tab.iconRes)
    val filled = painterResource(selectedIconRes)
    Box(
        modifier.fillMaxHeight().semantics {
            this.selected = selected
            role = Role.Tab
            contentDescription = label
            onClick(label = label) {
                onClick()
                true
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.graphicsLayer {
                // The icon under the lens swells a little while scrubbing; every icon eases to
                // 90% in the compact bar.
                val near = (1f - abs(position.value - index)).coerceIn(0f, 1f)
                val s =
                    (1f + PvotNavBarDefaults.ScrubIconSwell * near * lift.value) *
                        (1f - (1f - PvotNavBarDefaults.CompactIconScale) * shrink.value)
                scaleX = s
                scaleY = s
            }
        ) {
            // The outline at rest, and the filled accent twin over it, cross-fading as the pill
            // passes: the highlight follows the pill instead of switching at the end.
            Icon(
                outline,
                contentDescription = null,
                tint = colors.iconUnselectedColor,
                modifier =
                    Modifier.size(iconSize).graphicsLayer {
                        alpha = abs(position.value - index).coerceIn(0f, 1f)
                    },
            )
            Icon(
                filled,
                contentDescription = null,
                tint = colors.iconHighlightedColor,
                modifier =
                    Modifier.size(iconSize).graphicsLayer {
                        alpha = (1f - abs(position.value - index)).coerceIn(0f, 1f)
                    },
            )
            if (tab.badgeCount > 0) {
                Badge(Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-8).dp)) {
                    Text(
                        if (tab.badgeCount > MaxBadge) {
                            stringResource(R.string.pvot_nav_badge_overflow, MaxBadge)
                        } else {
                            tab.badgeCount.toString()
                        }
                    )
                }
            }
        }
    }
}

/** The tab the pill rests on, or null while it is between tabs. */
private fun restingTab(position: Float): Int? =
    if (abs(position - position.roundToInt()) < 0.01f) position.roundToInt() else null

/** How far the lens closes on the finger each frame of a scrub. */
private const val FollowRate = 0.55f

private const val MaxBadge = 999
