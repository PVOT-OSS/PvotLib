// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.prauga.pvot.designsystem.R
import com.prauga.pvot.designsystem.navigation.PvotTopBarDefaults

/**
 * An overflow [PvotMenu] drawn like a
 * [PvotTopBarAction][com.prauga.pvot.designsystem.navigation.PvotTopBarAction]: a bare icon in the
 * bar's content colour instead of a glass circle, so it sits evenly among the bar's other actions.
 *
 * @param entries The menu's items and separators, in order
 * @param contentDescription What the button opens, for TalkBack, such as "More options"
 * @param modifier Modifier for the button
 * @param icon The button's icon; three dots by default
 * @param enabled Whether the button responds to touch
 */
@Composable
public fun PvotTopBarMenu(
    entries: List<PvotMenuEntry>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = R.drawable.pvot_ic_dots,
    enabled: Boolean = true,
) {
    val tint = LocalContentColor.current
    PvotMenu(
        entries = entries,
        contentDescription = contentDescription,
        modifier = modifier.size(PvotTopBarDefaults.ActionSize),
        icon = icon,
        enabled = enabled,
        backdrop = null,
        colors =
            PvotMenuDefaults.themeColors()
                .copy(triggerColor = Color.Transparent, triggerContentColor = tint),
    )
}
