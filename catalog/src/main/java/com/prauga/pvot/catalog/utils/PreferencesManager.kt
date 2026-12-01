// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.utils

import android.content.Context
import android.content.SharedPreferences
import com.prauga.pvot.designsystem.effects.PvotGlassDefaults
import com.prauga.pvot.designsystem.theme.PvotAccent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PreferencesManager {
    private const val PREFS_NAME = "pvot_preferences"
    private const val KEY_NEW_UI = "new_ui"
    private const val KEY_GLASS = "glass_intensity"
    private const val KEY_ACCENT = "accent"

    private lateinit var prefs: SharedPreferences
    private val _newUiEnabled = MutableStateFlow(true)
    val newUiEnabled: StateFlow<Boolean> = _newUiEnabled.asStateFlow()

    private val _accent = MutableStateFlow(PvotAccent.Default)
    val accent: StateFlow<PvotAccent> = _accent.asStateFlow()

    private val _glassIntensity = MutableStateFlow(1f)
    val glassIntensity: StateFlow<Float> = _glassIntensity.asStateFlow()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _newUiEnabled.value = prefs.getBoolean(KEY_NEW_UI, true)
        val accentName = prefs.getString(KEY_ACCENT, null)
        _accent.value =
            PvotAccent.Presets.firstOrNull { it.name == accentName } ?: PvotAccent.Default
        _glassIntensity.value =
            if (prefs.contains(KEY_GLASS)) {
                prefs.getFloat(KEY_GLASS, 1f)
            } else {
                PvotGlassDefaults.defaultIntensity()
            }
    }

    fun setNewUiEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NEW_UI, enabled).apply()
        _newUiEnabled.value = enabled
    }

    fun setAccent(accent: PvotAccent) {
        prefs.edit().putString(KEY_ACCENT, accent.name).apply()
        _accent.value = accent
    }

    fun setGlassIntensity(value: Float) {
        prefs.edit().putFloat(KEY_GLASS, value).apply()
        _glassIntensity.value = value
    }
}
