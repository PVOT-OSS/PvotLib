// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.picker

import android.os.Build
import android.text.format.DateFormat
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.prauga.pvot.designsystem.components.picker.internal.MultiWheelEngine
import com.prauga.pvot.designsystem.components.picker.internal.toWheelConfigs
import com.prauga.pvot.designsystem.components.picker.internal.wheelValuesToLocalTime
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import java.text.DateFormatSymbols
import java.time.LocalTime

/**
 * A time picker for selecting a time of day (hours and minutes).
 *
 * @param time The currently selected time
 * @param onTimeChange Called when the user selects a new time
 * @param modifier Modifier for the picker container
 * @param colors Color configuration for the wheels
 * @param is24Hour Whether to show a 0–23 hour wheel, or 1–12 with an AM/PM wheel; follows the
 *   phone's setting by default
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
public fun PvotClockPicker(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
    colors: PvotPickerColors = PvotPickerDefaults.themeColors(),
    is24Hour: Boolean = DateFormat.is24HourFormat(LocalContext.current),
) {
    val amPm = remember { DateFormatSymbols.getInstance().amPmStrings.toList() }
    MultiWheelEngine(
        configs = time.toWheelConfigs(is24Hour, amPm),
        onValuesSelected = { values -> onTimeChange(wheelValuesToLocalTime(values)) },
        modifier = modifier,
        colors = colors,
    )
}

@Preview(
    name = "Pvot Clock Picker",
    showBackground = true,
    backgroundColor = 0xFF121212,
    widthDp = 360,
    heightDp = 200,
)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun PvotClockPickerPreview() {
    PvotAppTheme {
        Surface(modifier = Modifier.fillMaxWidth()) {
            PvotClockPicker(time = LocalTime.of(0, 0), onTimeChange = {})
        }
    }
}
