// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.motion

import com.prauga.pvot.designsystem.theme.ThemeChangeMillis

/** Shared animation durations, in milliseconds. */
public object PvotDurations {
    /** Quick state changes, such as a nav item scaling on selection. */
    public const val Short: Int = 200
    /** A nav item growing into or shrinking out of its expanded pill. */
    public const val Medium: Int = 240
    /** A list item revealing into place. */
    public const val Long: Int = 260
    /** The whole scheme easing to a new accent, slow enough to see the hue travel. */
    public const val ThemeChange: Int = ThemeChangeMillis
    /** One breath of the glow behind the glass: in and out once. */
    public const val GlowBreath: Int = 14_000
}
