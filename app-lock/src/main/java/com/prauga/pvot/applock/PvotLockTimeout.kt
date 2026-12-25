// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

import androidx.annotation.StringRes
import java.util.concurrent.TimeUnit

/**
 * How long the app may stay in the background before [PvotAppLock] locks it again.
 *
 * @property millis The time away, in milliseconds, after which the app locks
 */
public enum class PvotLockTimeout(public val millis: Long, @StringRes internal val label: Int) {
    /** Locks as soon as the app leaves the screen. */
    Immediately(0L, R.string.pvot_app_lock_immediately),

    /** Locks after a minute away. */
    OneMinute(TimeUnit.MINUTES.toMillis(1), R.string.pvot_app_lock_one_minute),

    /** Locks after five minutes away. */
    FiveMinutes(TimeUnit.MINUTES.toMillis(FIVE_MINUTES), R.string.pvot_app_lock_five_minutes),
}

private const val FIVE_MINUTES = 5L
