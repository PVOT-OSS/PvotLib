// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.picker

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthCellsTest {

    @Test
    fun sundayStartPadsTheFirstWeek() {
        val cells = monthCells(YearMonth.of(2026, 12), DayOfWeek.SUNDAY)
        assertNull(cells[0])
        assertNull(cells[1])
        assertEquals(LocalDate.of(2026, 12, 1), cells[2])
    }

    @Test
    fun mondayStartPadsTheFirstWeek() {
        val cells = monthCells(YearMonth.of(2026, 12), DayOfWeek.MONDAY)
        assertNull(cells[0])
        assertEquals(LocalDate.of(2026, 12, 1), cells[1])
    }

    @Test
    fun cellsFillWholeWeeks() {
        val cells = monthCells(YearMonth.of(2026, 2), DayOfWeek.MONDAY)
        assertEquals(0, cells.size % 7)
        assertEquals(28, cells.count { it != null })
        assertEquals(LocalDate.of(2026, 2, 28), cells.last { it != null })
    }
}
