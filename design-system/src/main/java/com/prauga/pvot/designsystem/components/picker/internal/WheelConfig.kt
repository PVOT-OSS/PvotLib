// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.picker.internal

import androidx.annotation.StringRes

internal data class WheelConfig(
    val values: List<Int>,
    val label: (Int) -> String = { it.toString() },
    @StringRes val suffixRes: Int? = null,
    @StringRes val descriptionRes: Int? = null,
    val initialIndex: Int = 0,
)
