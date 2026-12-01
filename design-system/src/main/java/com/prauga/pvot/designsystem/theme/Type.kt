// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.prauga.pvot.designsystem.R

// The variable-font API is still marked experimental; the font itself is stable.
@OptIn(ExperimentalTextApi::class)
private fun jakarta(weight: Int): Font =
    Font(
        R.font.pvot_plus_jakarta_sans,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
    )

/**
 * Plus Jakarta Sans, the Pvot typeface: a friendly geometric sans with open counters, bundled as one
 * variable font (SIL Open Font License; see `THIRD_PARTY_NOTICES.md`).
 */
public val PvotFontFamily: FontFamily =
    FontFamily(jakarta(400), jakarta(500), jakarta(600), jakarta(700), jakarta(800))

private fun style(
    size: Int,
    line: Int,
    weight: FontWeight,
    tracking: TextUnit,
): TextStyle =
    TextStyle(
        fontFamily = PvotFontFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        letterSpacing = tracking,
    )

/**
 * The Pvot type scale, in Plus Jakarta Sans.
 *
 * Display and headline sizes are bold and tracked tight, so a screen title has real presence; titles
 * are semi-bold; body text is regular with a little air. Use tabular figures
 * (`fontFeatureSettings = "tnum"`) for numbers that change.
 */
public val PvotTypography: Typography =
    Typography(
        displayLarge = style(57, 64, FontWeight.Bold, (-0.03).em),
        displayMedium = style(45, 52, FontWeight.Bold, (-0.03).em),
        displaySmall = style(36, 44, FontWeight.Bold, (-0.025).em),
        headlineLarge = style(32, 40, FontWeight.Bold, (-0.02).em),
        headlineMedium = style(28, 36, FontWeight.Bold, (-0.02).em),
        headlineSmall = style(24, 32, FontWeight.Bold, (-0.015).em),
        titleLarge = style(22, 28, FontWeight.SemiBold, (-0.01).em),
        titleMedium = style(16, 24, FontWeight.SemiBold, 0.sp),
        titleSmall = style(14, 20, FontWeight.SemiBold, 0.sp),
        bodyLarge = style(16, 24, FontWeight.Normal, 0.1.sp),
        bodyMedium = style(14, 20, FontWeight.Normal, 0.1.sp),
        bodySmall = style(12, 16, FontWeight.Normal, 0.2.sp),
        labelLarge = style(14, 20, FontWeight.SemiBold, 0.1.sp),
        labelMedium = style(12, 16, FontWeight.SemiBold, 0.3.sp),
        labelSmall = style(11, 16, FontWeight.Medium, 0.4.sp),
    )
