// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockPolicyTest {
    @Test
    fun locksOnlyWhenEnabled() {
        assertFalse(LockPolicy.lockOnReturn(false, 600_000L, PvotLockTimeout.Immediately))
        assertTrue(LockPolicy.lockOnReturn(true, 0L, PvotLockTimeout.Immediately))
    }

    @Test
    fun waitsForTheTimeout() {
        assertFalse(LockPolicy.lockOnReturn(true, 59_999L, PvotLockTimeout.OneMinute))
        assertTrue(LockPolicy.lockOnReturn(true, 60_000L, PvotLockTimeout.OneMinute))
        assertFalse(LockPolicy.lockOnReturn(true, 120_000L, PvotLockTimeout.FiveMinutes))
    }
}
