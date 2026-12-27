// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.hub

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.designsystem.components.textfield.PvotTextField
import com.prauga.pvot.designsystem.theme.PvotShapes
import com.prauga.pvot.designsystem.theme.PvotSpacing

private class IconEntry(val name: String, @DrawableRes val res: Int)

private val CatalogIcons =
    listOf(
        IconEntry("home", R.drawable.ic_home),
        IconEntry("layout-grid", R.drawable.ic_apps),
        IconEntry("components", R.drawable.ic_catalog),
        IconEntry("info-circle", R.drawable.ic_about),
        IconEntry("brand-github", R.drawable.ic_github),
        IconEntry("link", R.drawable.ic_link),
        IconEntry("star", R.drawable.ic_star),
        IconEntry("arrow-left", R.drawable.ic_t_arrow_left),
        IconEntry("chevron-right", R.drawable.ic_t_chevron_right),
        IconEntry("copy", R.drawable.ic_t_copy),
        IconEntry("search", R.drawable.ic_t_search),
        IconEntry("check", R.drawable.ic_t_check),
        IconEntry("x", R.drawable.ic_t_x),
        IconEntry("plus", R.drawable.ic_t_plus),
        IconEntry("heart", R.drawable.ic_t_heart),
        IconEntry("settings", R.drawable.ic_t_settings),
        IconEntry("palette", R.drawable.ic_t_palette),
        IconEntry("typography", R.drawable.ic_t_typography),
        IconEntry("shape", R.drawable.ic_t_shape),
        IconEntry("wave-sine", R.drawable.ic_t_wave_sine),
        IconEntry("eye", R.drawable.ic_t_eye),
        IconEntry("eye-off", R.drawable.ic_t_eye_off),
        IconEntry("trash", R.drawable.ic_t_trash),
        IconEntry("bell", R.drawable.ic_t_bell),
        IconEntry("forms", R.drawable.ic_t_forms),
        IconEntry("click", R.drawable.ic_t_click),
        IconEntry("toggle-left", R.drawable.ic_t_toggle_left),
        IconEntry("list", R.drawable.ic_t_list),
        IconEntry("layout-navbar", R.drawable.ic_t_layout_navbar),
        IconEntry("loader-2", R.drawable.ic_t_loader_2),
        IconEntry("message-circle", R.drawable.ic_t_message_circle),
        IconEntry("icons", R.drawable.ic_t_icons),
        IconEntry("cards", R.drawable.ic_t_cards),
        IconEntry("rectangle", R.drawable.ic_t_rectangle),
        IconEntry("player-play", R.drawable.ic_t_player_play),
        IconEntry("arrow-back-up", R.drawable.ic_t_arrow_back_up),
    )

@Composable
internal fun IconsPage(onBack: () -> Unit) {
    var size by remember { mutableFloatStateOf(24f) }
    var query by remember { mutableStateOf("") }
    val copy = rememberCopier()
    val shown = CatalogIcons.filter { it.name.contains(query.trim(), ignoreCase = true) }
    DetailPage(
        title = "Icons",
        summary =
            "The catalog uses Tabler Icons (MIT): a 24dp outline set with a 2dp stroke and " +
                "round caps. Tap one to copy its name.",
        onBack = onBack,
        code =
            "Icon(\n    painter = painterResource(R.drawable.ic_home),\n" +
                "    contentDescription = null,\n    modifier = Modifier.size(24.dp)\n)",
    ) {
        PvotTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = "Filter icons",
            singleLine = true,
        )
        DemoSection(title = "Size", framed = false) {
            OptionSlider(
                label = "Icon size",
                value = size,
                onValueChange = { size = it },
                valueRange = 16f..48f,
                valueText = "${size.toInt()}dp",
            )
        }
        DemoSection(title = "${shown.size} icons", framed = false) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = (maxWidth / IconCellWidth).toInt().coerceAtLeast(1)
                Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                    shown.chunked(columns).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                            row.forEach { icon ->
                                IconCell(
                                    icon = icon,
                                    size = size,
                                    onClick = { copy(icon.name, "${icon.name} copied") },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

private val IconCellWidth = 88.dp

@Composable
private fun IconCell(
    icon: IconEntry,
    size: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .clip(PvotShapes.Card)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .clickable(onClick = onClick)
                .padding(vertical = PvotSpacing.M, horizontal = PvotSpacing.XS),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        Box(modifier = Modifier.height(48.dp), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(icon.res),
                contentDescription = null,
                modifier = Modifier.size(size.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = icon.name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
