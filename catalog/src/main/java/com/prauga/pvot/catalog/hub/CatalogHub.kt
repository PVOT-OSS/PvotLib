// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.hub

import androidx.activity.compose.PredictiveBackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prauga.pvot.catalog.R
import com.prauga.pvot.catalog.components.GlassPanel
import com.prauga.pvot.catalog.components.ScreenFrame
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.coreui.PvotSectionHeader
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.textfield.PvotTextField
import com.prauga.pvot.designsystem.motion.PvotPageTransitions
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

private const val GESTURE_REACH = 0.12f

internal class CatalogEntry(
    val id: String,
    val title: String,
    val summary: String,
    val group: CatalogGroup,
    @DrawableRes val icon: Int,
    val keywords: String = "",
    val page: @Composable (onBack: () -> Unit) -> Unit,
)

internal enum class CatalogGroup(val title: String) {
    Foundations("Foundations"),
    Components("Pvot components"),
    Material("Material elements"),
}

@Composable
internal fun CatalogHub(
    openId: String?,
    onOpenChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries = remember { catalogEntries() }
    var query by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val index = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    val shown = remember { SeekableTransitionState(openId) }

    LaunchedEffect(openId) { shown.animateTo(openId) }
    PredictiveBackHandler(enabled = openId != null) { gesture ->
        try {
            gesture.collect { shown.seekTo(it.progress * GESTURE_REACH, targetState = null) }
            onOpenChange(null)
        } catch (e: CancellationException) {
            scope.launch { shown.animateTo(openId) }
            throw e
        }
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        rememberTransition(shown, label = "catalogPage").AnimatedContent(
            modifier = modifier.fillMaxSize(),
            transitionSpec = {
                if (targetState != null) PvotPageTransitions.push() else PvotPageTransitions.pop()
            },
        ) { id ->
            val entry = entries.firstOrNull { it.id == id }
            if (entry == null) {
                index.SaveableStateProvider("index") {
                    CatalogIndex(
                        entries = entries,
                        query = query,
                        onQueryChange = { query = it },
                        listState = listState,
                        onOpen = { onOpenChange(it.id) },
                    )
                }
            } else {
                entry.page { onOpenChange(null) }
            }
        }
    }
}

@Composable
private fun CatalogIndex(
    entries: List<CatalogEntry>,
    query: String,
    onQueryChange: (String) -> Unit,
    listState: LazyListState,
    onOpen: (CatalogEntry) -> Unit,
) {
    val needle = query.trim()
    val visible =
        if (needle.isEmpty()) entries
        else
            entries.filter {
                it.title.contains(needle, ignoreCase = true) ||
                    it.summary.contains(needle, ignoreCase = true) ||
                    it.keywords.contains(needle, ignoreCase = true)
            }

    ScreenFrame(
        title = stringResource(R.string.catalog_title),
        scrolled = rememberPvotTopBarCompact(listState),
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
    ) {
        PvotScreen(
            modifier = Modifier.fillMaxSize().imePadding(),
            state = listState,
            contentPadding = PvotScreenDefaults.contentPadding(top = PvotSpacing.S),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(ItemGap),
        ) {
            item(key = "intro") {
                Text(
                    text =
                        pluralStringResource(R.plurals.catalog_intro, entries.size, entries.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item(key = "search") { SearchField(query, onQueryChange) }

            if (visible.isEmpty()) {
                item(key = "empty") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = SectionGap),
                        contentAlignment = Alignment.Center,
                    ) {
                        PvotEmptyContent(message = "Nothing matches \"$needle\"")
                    }
                }
            }

            var revealIndex = 0
            CatalogGroup.entries.forEach { group ->
                val inGroup = visible.filter { it.group == group }
                if (inGroup.isEmpty()) return@forEach
                item(key = "header-${group.name}", contentType = "header") {
                    PvotSectionHeader(
                        modifier =
                            Modifier.fillMaxWidth().padding(top = PvotSpacing.M).animateItem(),
                        title = group.title,
                    )
                }
                inGroup.forEach { entry ->
                    val index = revealIndex++
                    item(key = entry.id, contentType = "entry") {
                        EntryRow(
                            entry = entry,
                            onClick = { onOpen(entry) },
                            modifier = Modifier.animateItem().pvotReveal(index),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    PvotTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = CircleShape,
        placeholder = "Search tokens and components",
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_t_search), contentDescription = null)
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_t_x),
                        contentDescription = "Clear search",
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
    )
}

@Composable
private fun EntryRow(entry: CatalogEntry, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassPanel(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(PvotSpacing.L),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.L),
        ) {
            IconBadge(icon = entry.icon)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_t_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
