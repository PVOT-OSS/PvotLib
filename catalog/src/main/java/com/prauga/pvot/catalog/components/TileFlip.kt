// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import android.provider.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlin.random.Random
import kotlinx.coroutines.delay

internal const val QUARTER_TURN = 90f
internal const val HALF_TURN = 180f

private const val FLIP_DAMPING = 0.7f
private const val BACK_MILLIS = 4_000L
private const val MIN_FRONT_MILLIS = 5_000L
private const val MAX_FRONT_MILLIS = 16_000L

/**
 * The rotation of a live tile: now and then it turns to its back for a few seconds. It rests on the
 * front while the app is in the background, and never turns when animations are off.
 */
@Composable
internal fun rememberTileFlip(): State<Float> {
    val resolver = LocalContext.current.contentResolver
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var back by remember { mutableStateOf(false) }
    LaunchedEffect(lifecycle, resolver) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            back = false
            val scale =
                Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            while (scale > 0f) {
                delay(Random.nextLong(MIN_FRONT_MILLIS, MAX_FRONT_MILLIS))
                back = true
                delay(BACK_MILLIS)
                back = false
            }
        }
    }
    return animateFloatAsState(
        targetValue = if (back) HALF_TURN else 0f,
        animationSpec = spring(dampingRatio = FLIP_DAMPING, stiffness = Spring.StiffnessLow),
        label = "tileFlip",
    )
}
