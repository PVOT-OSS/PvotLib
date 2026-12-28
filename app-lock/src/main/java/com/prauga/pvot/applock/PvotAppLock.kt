// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.applock

import android.app.KeyguardManager
import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import androidx.core.content.edit
import androidx.core.content.getSystemService
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Keeps an app covered until the user proves it's them with the phone's fingerprint, face or screen
 * lock. One instance serves the whole process: get it with [get], wrap the app's content in
 * [PvotAppLockGate] and offer [PvotAppLockSettings] in its settings.
 *
 * The app locks when it starts and when it comes back after [PvotAppLockState.timeout] away. The
 * phone's own lock does the checking, so the app stores no PIN or biometric data.
 */
public class PvotAppLock private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableState = MutableStateFlow(PvotAppLockState())
    private var preferences: SharedPreferences? = null
    private var leftAt: Long? = null
    private var authenticating = false

    /** The lock's current settings and whether the app is locked. */
    public val state: StateFlow<PvotAppLockState> = mutableState.asStateFlow()

    init {
        scope.launch {
            val prefs =
                withContext(Dispatchers.IO) {
                    appContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                }
            val saved = withContext(Dispatchers.IO) { prefs.toState() }
            preferences = prefs
            mutableState.value = saved
            ProcessLifecycleOwner.get().lifecycle.addObserver(processObserver)
        }
    }

    /** Whether the phone has a screen lock the app lock can ask for. */
    public fun isAvailable(): Boolean =
        appContext.getSystemService<KeyguardManager>()?.isDeviceSecure == true

    /** Turns the lock on or off. Call it only after the user has confirmed it's them. */
    public fun setEnabled(enabled: Boolean) {
        mutableState.update { it.copy(enabled = enabled, locked = false) }
        save { putBoolean(KEY_ENABLED, enabled) }
    }

    /** Sets how long the app may be away before it locks. */
    public fun setTimeout(timeout: PvotLockTimeout) {
        mutableState.update { it.copy(timeout = timeout) }
        save { putString(KEY_TIMEOUT, timeout.name) }
    }

    internal fun startAuthentication() {
        authenticating = true
    }

    internal fun finishAuthentication(succeeded: Boolean) {
        authenticating = false
        if (succeeded) mutableState.update { it.copy(locked = false) }
    }

    private fun SharedPreferences.toState(): PvotAppLockState {
        val enabled = getBoolean(KEY_ENABLED, false)
        val timeout =
            PvotLockTimeout.entries.firstOrNull { it.name == getString(KEY_TIMEOUT, null) }
                ?: PvotLockTimeout.OneMinute
        return PvotAppLockState(
            loaded = true,
            enabled = enabled,
            timeout = timeout,
            locked = enabled,
        )
    }

    private fun save(change: SharedPreferences.Editor.() -> Unit) {
        val prefs = preferences ?: return
        scope.launch(Dispatchers.IO) { prefs.edit(action = change) }
    }

    private val processObserver =
        object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                if (!authenticating) leftAt = SystemClock.elapsedRealtime()
            }

            override fun onStart(owner: LifecycleOwner) {
                val away = leftAt ?: return
                leftAt = null
                if (authenticating) return
                val current = mutableState.value
                val awayMillis = SystemClock.elapsedRealtime() - away
                if (LockPolicy.lockOnReturn(current.enabled, awayMillis, current.timeout)) {
                    mutableState.update { it.copy(locked = true) }
                }
            }
        }

    /** Gives the process's one [PvotAppLock]. */
    public companion object {
        private const val PREFERENCES = "pvot_app_lock"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_TIMEOUT = "timeout"

        @Volatile private var instance: PvotAppLock? = null

        /** The app lock of this process, made on first use. */
        public fun get(context: Context): PvotAppLock =
            instance
                ?: synchronized(this) {
                    instance ?: PvotAppLock(context).also { instance = it }
                }
    }
}
