// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

/**
 * What [PvotAppLock] knows right now.
 *
 * @property loaded Whether the saved settings have been read; until then the app stays covered
 * @property enabled Whether the user turned the lock on
 * @property timeout How long the app may be away before it locks
 * @property locked Whether the app is covered and waits for the user to unlock it
 */
public data class PvotAppLockState(
    val loaded: Boolean = false,
    val enabled: Boolean = false,
    val timeout: PvotLockTimeout = PvotLockTimeout.OneMinute,
    val locked: Boolean = false,
)
