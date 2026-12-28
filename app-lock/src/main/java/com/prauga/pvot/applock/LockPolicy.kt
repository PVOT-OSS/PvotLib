// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

internal object LockPolicy {
    fun lockOnReturn(enabled: Boolean, awayMillis: Long, timeout: PvotLockTimeout): Boolean =
        enabled && awayMillis >= timeout.millis
}
