// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import com.prauga.pvot.designsystem.components.background.PvotGlowBackground
import com.prauga.pvot.designsystem.effects.LocalPvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.PvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.pvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.rememberPvotGlassBackdrop
import com.prauga.pvot.designsystem.navigation.LocalPvotTopBarFold
import com.prauga.pvot.designsystem.navigation.PvotTopBarFold
import com.prauga.pvot.designsystem.theme.PvotSpacing

/** Defaults for [PvotScreenScaffold]. */
public object PvotScreenScaffoldDefaults {

    /** The gap between the floating action and the edges of the screen. */
    public val FloatingActionMargin: Dp = PvotSpacing.L
}

/**
 * The frame of a screen with glass over it: the background and the content inside one glass
 * backdrop, and the bars, floating action, snackbars and overlays over it, each drawn as glass over
 * that backdrop by default.
 *
 * It wires what every glass screen otherwise repeats: the backdrop, the opaque background inside
 * it, [LocalPvotGlassBackdrop] for the chrome, and the padding that keeps the content clear of the
 * top bar. Content scrolls under the bars, which is what makes the glass worth drawing; the padding
 * is for the first item, not a frame. It is the top bar's expanded height and stays so while a
 * `PvotTopBar` folds: the compact bar floats over the content instead of pushing it about mid
 * scroll. Inside [content] the local is null, since glass inside its own backdrop shows only its
 * fill; glass that belongs with the content goes in [overlay].
 *
 * ```
 * PvotScreenScaffold(
 *     topBar = { PvotTopBar(title, compact = compact) },
 *     bottomBar = { PvotNavBar(selected, onSelect, tabs) },
 * ) { padding ->
 *     PvotScreen(contentPadding = PvotScreenDefaults.contentPadding(top = padding.calculateTopPadding())) { … }
 * }
 * ```
 *
 * The bottom padding is 0: [PvotScreen] already clears the nav bar through
 * [LocalPvotNavBarSizes][com.prauga.pvot.designsystem.navigation.LocalPvotNavBarSizes].
 *
 * @param modifier Modifier for the scaffold, which fills the window edge to edge
 * @param backdrop The backdrop the chrome's glass shows; one per scaffold
 * @param background What draws over the theme background under the content, inside the backdrop. A
 *   [PvotGlowBackground] by default: the accent's soft light at the top, which the glass of the top
 *   bar and the first cards frosts into a wash of colour. Pass `{}` for the plain ground, or a
 *   `PvotPhotoBackground` for a screen about a photo, such as a call
 * @param topBar The bar at the top, over the content; typically a `PvotTopBar`
 * @param bottomBar The bar at the bottom, over the content; typically a `PvotNavBar`
 * @param floatingAction The floating action above the bottom bar's end, lifted above a showing
 *   snackbar; typically a `PvotFab`
 * @param snackbarHost The snackbar host above the bottom bar
 * @param overlay Sheets, dialogs and anything else drawn last, over everything
 * @param fullBleedContent Whether the content runs under a camera cutout or navigation bar at the
 *   sides, as a photo grid does; it then keeps its own text and controls clear of them
 * @param sampleContent Whether the chrome's glass frosts the content under it. Pass false when the
 *   content hosts a WebView: it draws through a native callback that runs once per frame, so
 *   copying it into the glass crashes the render thread. The glass then shows its tint alone
 * @param content The screen, given the padding that clears the top bar, or the status bar when
 *   there is no top bar; unless [fullBleedContent], it is already kept clear of a camera cutout or
 *   navigation bar at the sides
 */
@Composable
public fun PvotScreenScaffold(
    modifier: Modifier = Modifier,
    backdrop: PvotGlassBackdrop = rememberPvotGlassBackdrop(),
    background: @Composable BoxScope.() -> Unit = {
        PvotGlowBackground(Modifier.matchParentSize())
    },
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingAction: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {},
    fullBleedContent: Boolean = false,
    sampleContent: Boolean = true,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    var topBarHeight by remember { mutableIntStateOf(0) }
    var bottomBarHeight by remember { mutableIntStateOf(0) }
    var snackbarHeight by remember { mutableIntStateOf(0) }
    val topBarFold = remember { PvotTopBarFold() }
    // A screen with no top bar still clears the status bar; a top bar already pads itself by it.
    val statusBar = WindowInsets.statusBars.getTop(density)
    val contentPadding =
        with(density) {
            PaddingValues(
                top =
                    pvotScaffoldTopPadding(topBarHeight, topBarFold.foldedHeight, statusBar).toDp(),
            )
        }
    val aboveBottomBar = with(density) { bottomBarHeight.toDp() }
    val aboveSnackbar by
        animateDpAsState(
            targetValue = with(density) { snackbarHeight.toDp() },
            label = "pvotFabAboveSnackbar",
        )

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Box(modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        // The background goes inside the backdrop: glass frosts what is
                        // recorded there, and a backdrop without an opaque background lets the
                        // content show through sharp.
                        .then(if (sampleContent) Modifier.pvotGlassBackdrop(backdrop) else Modifier)
                        .background(MaterialTheme.colorScheme.background),
            ) {
                background()
                CompositionLocalProvider(LocalPvotGlassBackdrop provides null) {
                    Box(
                        if (fullBleedContent) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier.fillMaxSize()
                                .windowInsetsPadding(
                                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                                )
                        },
                    ) {
                        content(contentPadding)
                    }
                }
            }
            CompositionLocalProvider(
                LocalPvotGlassBackdrop provides backdrop.takeIf { sampleContent },
            ) {
                Box(
                    modifier =
                        Modifier.align(Alignment.TopCenter)
                            .onSizeChanged { topBarHeight = it.height }
                            // TalkBack reads the top bar before the content it floats over.
                            .semantics {
                                isTraversalGroup = true
                                traversalIndex = -1f
                            },
                ) {
                    CompositionLocalProvider(LocalPvotTopBarFold provides topBarFold) { topBar() }
                }
                Box(
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .onSizeChanged { bottomBarHeight = it.height }
                            .semantics { isTraversalGroup = true },
                ) {
                    bottomBar()
                }
                Box(
                    modifier =
                        Modifier.align(Alignment.BottomEnd)
                            .padding(bottom = aboveBottomBar + aboveSnackbar)
                            .then(
                                if (bottomBarHeight == 0) Modifier.navigationBarsPadding()
                                else Modifier,
                            )
                            .padding(PvotScreenScaffoldDefaults.FloatingActionMargin),
                ) {
                    floatingAction()
                }
                Box(
                    modifier =
                        Modifier.align(Alignment.BottomCenter)
                            .padding(bottom = aboveBottomBar)
                            .then(
                                if (bottomBarHeight == 0) Modifier.navigationBarsPadding()
                                else Modifier,
                            )
                            .onSizeChanged { snackbarHeight = it.height },
                ) {
                    snackbarHost()
                }
                overlay()
            }
        }
    }
}

/**
 * The content's top padding: the top bar as measured plus whatever a `PvotTopBar` has folded away,
 * so a folding bar pads by its expanded height throughout; never less than the status bar.
 */
internal fun pvotScaffoldTopPadding(topBarHeight: Int, foldedHeight: Int, statusBar: Int): Int =
    maxOf(topBarHeight + foldedHeight, statusBar)
