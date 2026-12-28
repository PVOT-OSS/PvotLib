// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.theme.PvotSpacing

/**
 * Shows [content], covered by a lock screen while [lock] is locked. The cover asks for the phone's
 * fingerprint, face or screen lock as soon as it appears, and hides the app from the recent apps
 * thumbnail while the lock is on (Android 13 and later).
 *
 * @param lock The process's app lock, from [PvotAppLock.get]
 * @param appName The app's name, shown on the cover and in the prompt
 * @param modifier The modifier applied to the gate
 * @param content The app's screens; they stay composed underneath so nothing is lost on unlock
 */
@Composable
public fun PvotAppLockGate(
    lock: PvotAppLock,
    appName: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state by lock.state.collectAsState()
    val covered = !state.loaded || state.locked
    val activity = LocalContext.current.findActivity()
    LaunchedEffect(activity, state.enabled) {
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(!state.enabled)
        }
    }
    Box(modifier) {
        Box(if (covered) Modifier.clearAndSetSemantics {} else Modifier) { content() }
        if (covered) {
            BackHandler { activity?.moveTaskToBack(true) }
            LockCover(lock, appName, prompt = state.loaded)
        }
    }
}

@Composable
private fun LockCover(lock: PvotAppLock, appName: String, prompt: Boolean) {
    val unlock =
        rememberDeviceAuthentication(
            lock,
            stringResource(R.string.pvot_app_lock_prompt, appName),
            onResult = {},
        )
    LaunchedEffect(prompt) { if (prompt) unlock() }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(PvotSpacing.L),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.L, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(R.drawable.pvot_ic_lock),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(PvotAppLockDefaults.IconSize),
            )
            Text(
                text = stringResource(R.string.pvot_app_lock_locked, appName),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            if (prompt) {
                PvotButton(text = stringResource(R.string.pvot_app_lock_unlock), onClick = unlock)
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
