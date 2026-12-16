// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.BuildConfig
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.data.model.TilePalette
import com.prauga.pvot.designsystem.components.PvotGlassSurface
import com.prauga.pvot.designsystem.components.background.PvotLiveBackground
import com.prauga.pvot.designsystem.effects.PvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.pvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.pvotGlassRim
import com.prauga.pvot.designsystem.effects.rememberPvotGlassBackdrop
import com.prauga.pvot.designsystem.theme.PvotSpacing

private val HeroCorner = 36.dp
private val LogoCorner = 32.dp
private val Pink = Color(0xFFD0327C)
private const val SCRIM_ALPHA = 0.45f

/** The app's mark in glass over slowly drifting color, with its name, version and purpose. */
@Composable
internal fun AboutHero(modifier: Modifier = Modifier) {
    val backdrop = rememberPvotGlassBackdrop()
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 340.dp)
                .clip(RoundedCornerShape(HeroCorner))
                .pvotGlassRim(cornerRadius = HeroCorner),
    ) {
        PvotLiveBackground(
            modifier = Modifier.matchParentSize().pvotGlassBackdrop(backdrop),
            colors =
                listOf(
                    TilePalette.Indigo.start,
                    Pink,
                    TilePalette.Blue.start,
                    TilePalette.Violet.start,
                    TilePalette.Indigo.start,
                ),
            base = TilePalette.Indigo.end,
        )
        Box(
            Modifier.matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = SCRIM_ALPHA)),
                    ),
                ),
        )
        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center).padding(PvotSpacing.L * 2),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlassLogo(backdrop)
            Text(
                text = stringResource(R.string.about_app_name),
                modifier = Modifier.padding(top = PvotSpacing.S).semantics { heading() },
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
            Text(
                text = stringResource(R.string.about_description),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun GlassLogo(backdrop: PvotGlassBackdrop) {
    PvotGlassSurface(
        backdrop = backdrop,
        modifier = Modifier.size(112.dp),
        cornerRadius = LogoCorner,
        contentPadding = PaddingValues(),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
