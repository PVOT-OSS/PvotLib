// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.components.PvotSkeleton

@Composable
fun FeedCardSkeleton(modifier: Modifier = Modifier) {
    GlassPanel(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PvotSkeleton(Modifier.fillMaxWidth(0.25f).height(10.dp))
            PvotSkeleton(Modifier.fillMaxWidth(0.7f).height(18.dp))
            PvotSkeleton(Modifier.fillMaxWidth().height(12.dp))
            PvotSkeleton(Modifier.fillMaxWidth(0.9f).height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                PvotSkeleton(Modifier.fillMaxWidth(0.3f).height(10.dp))
                PvotSkeleton(Modifier.fillMaxWidth(0.3f).height(10.dp))
            }
        }
    }
}
