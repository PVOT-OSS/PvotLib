// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private val Base = Typography()

private fun TextStyle.titled(weight: FontWeight, tracking: TextUnit = 0.sp): TextStyle =
    copy(fontWeight = weight, letterSpacing = tracking)

/**
 * The Pvot type scale: Material's sizes in the system font, with weight doing the ranking.
 *
 * Display and headline sizes are bold and tracked in a little, titles are semi-bold, and body text
 * stays regular, so a screen's title, a section and its content read apart at a glance.
 */
public val PvotTypography: Typography =
    Typography(
        displayLarge = Base.displayLarge.titled(FontWeight.Bold, (-0.02).em),
        displayMedium = Base.displayMedium.titled(FontWeight.Bold, (-0.02).em),
        displaySmall = Base.displaySmall.titled(FontWeight.Bold, (-0.02).em),
        headlineLarge = Base.headlineLarge.titled(FontWeight.Bold, (-0.01).em),
        headlineMedium = Base.headlineMedium.titled(FontWeight.Bold, (-0.01).em),
        headlineSmall = Base.headlineSmall.titled(FontWeight.Bold, (-0.01).em),
        titleLarge = Base.titleLarge.titled(FontWeight.SemiBold),
        titleMedium = Base.titleMedium.titled(FontWeight.SemiBold),
        titleSmall = Base.titleSmall.titled(FontWeight.SemiBold),
        bodyLarge = Base.bodyLarge.copy(letterSpacing = 0.15.sp),
        labelLarge = Base.labelLarge.titled(FontWeight.SemiBold),
    )
