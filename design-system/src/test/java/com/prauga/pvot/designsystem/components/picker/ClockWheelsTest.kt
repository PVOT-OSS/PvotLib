// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.picker

import com.prauga.pvot.designsystem.components.picker.internal.toWheelConfigs
import com.prauga.pvot.designsystem.components.picker.internal.wheelValuesToLocalTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ClockWheelsTest {

    @Test
    fun twelveHourWheelsRoundTripEveryHour() {
        (0..23).forEach { hour ->
            val time = LocalTime.of(hour, 30)
            val values = time.toWheelConfigs(is24Hour = false).map { it.values[it.initialIndex] }
            assertEquals(time, wheelValuesToLocalTime(values))
        }
    }

    @Test
    fun midnightAndNoonReadAsTwelve() {
        val midnight = LocalTime.MIDNIGHT.toWheelConfigs(is24Hour = false)
        assertEquals(12, midnight[0].values[midnight[0].initialIndex])
        assertEquals(0, midnight[2].values[midnight[2].initialIndex])
        val noon = LocalTime.NOON.toWheelConfigs(is24Hour = false)
        assertEquals(12, noon[0].values[noon[0].initialIndex])
        assertEquals(1, noon[2].values[noon[2].initialIndex])
    }

    @Test
    fun twentyFourHourWheelsStayTwoWheels() {
        assertEquals(2, LocalTime.of(13, 5).toWheelConfigs().size)
        assertEquals(LocalTime.of(13, 5), wheelValuesToLocalTime(listOf(13, 5)))
    }
}
