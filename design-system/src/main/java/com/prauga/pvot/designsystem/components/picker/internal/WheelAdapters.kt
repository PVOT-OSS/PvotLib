// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.picker.internal

import android.os.Build
import androidx.annotation.RequiresApi
import com.prauga.pvot.designsystem.R
import java.time.LocalTime
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private fun twoDigits(value: Int): String = String.format(Locale.getDefault(), "%02d", value)

private fun plain(value: Int): String = value.toString(10)

@RequiresApi(Build.VERSION_CODES.O)
internal fun LocalTime.toWheelConfigs(
    is24Hour: Boolean = true,
    amPm: List<String> = emptyList(),
): List<WheelConfig> =
    if (!is24Hour) toTwelveHourWheelConfigs(amPm)
    else
        listOf(
            WheelConfig(
                values = (0..23).toList(),
                label = ::twoDigits,
                suffixRes = R.string.pvot_picker_suffix_hours,
                descriptionRes = R.string.pvot_picker_label_hours,
                initialIndex = hour,
            ),
            WheelConfig(
                values = (0..59).toList(),
                label = ::twoDigits,
                suffixRes = R.string.pvot_picker_suffix_minutes,
                descriptionRes = R.string.pvot_picker_label_minutes,
                initialIndex = minute,
            ),
        )

@RequiresApi(Build.VERSION_CODES.O)
private fun LocalTime.toTwelveHourWheelConfigs(amPm: List<String>): List<WheelConfig> =
    listOf(
        WheelConfig(
            values = (1..12).toList(),
            label = ::plain,
            descriptionRes = R.string.pvot_picker_label_hours,
            initialIndex = (hour + 11) % 12,
        ),
        WheelConfig(
            values = (0..59).toList(),
            label = ::twoDigits,
            suffixRes = R.string.pvot_picker_suffix_minutes,
            descriptionRes = R.string.pvot_picker_label_minutes,
            initialIndex = minute,
        ),
        WheelConfig(
            values = listOf(0, 1),
            label = { amPm.getOrElse(it) { if (it == 0) "AM" else "PM" } },
            descriptionRes = R.string.pvot_picker_label_period,
            initialIndex = hour / 12,
        ),
    )

private const val DIAL_HOURS = 12

/**
 * Hour and minute wheel values back to a time; a third value is AM (0) or PM (1) on a 12-hour dial.
 */
@RequiresApi(Build.VERSION_CODES.O)
internal fun wheelValuesToLocalTime(values: List<Int>): LocalTime {
    require(values.size >= 2) { "Need at least hour and minute values" }
    if (values.size == 2) return LocalTime.of(values[0], values[1])
    return LocalTime.of(values[0] % DIAL_HOURS + values[2] * DIAL_HOURS, values[1])
}

internal fun Duration.toWheelConfigs(): List<WheelConfig> {
    require(this >= Duration.ZERO && this < 24.hours) { "Duration must be in [0h, 24h), was $this" }
    val totalSeconds = inWholeSeconds
    val hours = (totalSeconds / 3600).toInt()
    val minutes = ((totalSeconds % 3600) / 60).toInt()
    val seconds = (totalSeconds % 60).toInt()

    return listOf(
        WheelConfig(
            values = (0..23).toList(),
            label = ::plain,
            suffixRes = R.string.pvot_picker_suffix_hours,
            descriptionRes = R.string.pvot_picker_label_hours,
            initialIndex = hours,
        ),
        WheelConfig(
            values = (0..59).toList(),
            label = ::plain,
            suffixRes = R.string.pvot_picker_suffix_minutes,
            descriptionRes = R.string.pvot_picker_label_minutes,
            initialIndex = minutes,
        ),
        WheelConfig(
            values = (0..59).toList(),
            label = ::plain,
            suffixRes = R.string.pvot_picker_suffix_seconds,
            descriptionRes = R.string.pvot_picker_label_seconds,
            initialIndex = seconds,
        ),
    )
}

internal fun wheelValuesToDuration(values: List<Int>): Duration {
    require(values.size >= 3) { "Need hours, minutes, and seconds values" }
    return values[0].hours + values[1].minutes + values[2].seconds
}
