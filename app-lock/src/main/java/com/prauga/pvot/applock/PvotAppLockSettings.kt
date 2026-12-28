// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import com.prauga.pvot.designsystem.components.PvotBottomSheet
import com.prauga.pvot.designsystem.components.PvotSheetItem
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow

/**
 * The app lock's settings as a group of rows: a switch that turns it on or off, and how long the
 * app may be away before it locks. Turning the lock on or off asks the user to confirm it's them
 * first. Without a screen lock on the phone the switch is disabled and says why, and a row opens
 * the security settings to set one; availability is checked again when the app comes back.
 *
 * @param lock The process's app lock, from [PvotAppLock.get]
 * @param modifier The modifier applied to the group
 * @param title The group's title, if it has one
 */
@Composable
public fun PvotAppLockSettings(
    lock: PvotAppLock,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    val state by lock.state.collectAsState()
    val context = LocalContext.current
    val available = rememberLockAvailable(lock)
    var wanted by remember { mutableStateOf<Boolean?>(null) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    val confirm =
        rememberDeviceAuthentication(lock, stringResource(R.string.pvot_app_lock_confirm)) {
            succeeded ->
            val change = wanted
            wanted = null
            if (succeeded && change != null) lock.setEnabled(change)
        }
    PvotListGroup(modifier = modifier, title = title) {
        item {
            PvotSwitchRow(
                title = stringResource(R.string.pvot_app_lock_title),
                summary =
                    stringResource(
                        if (available) R.string.pvot_app_lock_summary
                        else R.string.pvot_app_lock_unavailable,
                    ),
                checked = state.enabled,
                enabled = available && state.loaded,
                icon = {
                    Icon(painterResource(R.drawable.pvot_ic_lock), contentDescription = null)
                },
                onCheckedChange = { checked ->
                    wanted = checked
                    confirm()
                },
            )
        }
        if (!available) {
            item {
                PvotPreferenceRow(
                    title = stringResource(R.string.pvot_app_lock_set_screen_lock),
                    onClick = { context.openSecuritySettings() },
                )
            }
        }
        if (state.enabled) {
            item {
                PvotPreferenceRow(
                    title = stringResource(R.string.pvot_app_lock_after),
                    value = stringResource(state.timeout.label),
                    onClick = { choosing = true },
                )
            }
        }
    }
    TimeoutSheet(
        visible = choosing,
        onDismissRequest = { choosing = false },
        onSelect = lock::setTimeout,
    )
}

@Composable
private fun rememberLockAvailable(lock: PvotAppLock): Boolean {
    var available by remember(lock) { mutableStateOf(lock.isAvailable()) }
    DisposableEffect(lock) {
        val lifecycle = ProcessLifecycleOwner.get().lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) available = lock.isAvailable()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    return available
}

@Composable
private fun TimeoutSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onSelect: (PvotLockTimeout) -> Unit,
) {
    PvotBottomSheet(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.pvot_app_lock_after),
    ) {
        PvotLockTimeout.entries.forEach { timeout ->
            PvotSheetItem(
                title = stringResource(timeout.label),
                onClick = {
                    onSelect(timeout)
                    onDismissRequest()
                },
            )
        }
    }
}

private fun Context.openSecuritySettings() {
    try {
        startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
