// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.prauga.pvot.catalog.components.LiveBackground
import com.prauga.pvot.catalog.components.LocalBackgroundBackdrop
import com.prauga.pvot.catalog.data.repository.FeedRepository
import com.prauga.pvot.catalog.data.repository.GithubRepository
import com.prauga.pvot.catalog.hub.CatalogHub
import com.prauga.pvot.catalog.hub.LocalCatalogSnackbar
import com.prauga.pvot.catalog.legacy.CatalogNavBar
import com.prauga.pvot.catalog.legacy.LegacyIcons
import com.prauga.pvot.catalog.legacy.LocalAppIcons
import com.prauga.pvot.catalog.legacy.LocalNewUi
import com.prauga.pvot.catalog.legacy.NewIcons
import com.prauga.pvot.catalog.legacy.catalogColorScheme
import com.prauga.pvot.catalog.screens.AboutScreen
import com.prauga.pvot.catalog.screens.AppsScreen
import com.prauga.pvot.catalog.screens.CatalogScreen
import com.prauga.pvot.catalog.screens.EmptyScreen
import com.prauga.pvot.catalog.screens.HomeScreen
import com.prauga.pvot.catalog.utils.PreferencesManager
import com.prauga.pvot.designsystem.components.PvotScreenScaffold
import com.prauga.pvot.designsystem.components.PvotSnackbarHost
import com.prauga.pvot.designsystem.effects.LocalPvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.ProvidePvotGlassIntensity
import com.prauga.pvot.designsystem.effects.pvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.rememberPvotGlassBackdrop
import com.prauga.pvot.designsystem.navigation.PvotTabItem
import com.prauga.pvot.designsystem.navigation.rememberPvotCompactNavState
import com.prauga.pvot.designsystem.platform.PvotBaseActivity
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import com.prauga.pvot.designsystem.theme.PvotSpacing

class MainActivity : PvotBaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PreferencesManager.init(applicationContext)
        GithubRepository.init(applicationContext)
        FeedRepository.init(applicationContext)
        setPvotContent {
            val dynamicColor by PreferencesManager.dynamicColorEnabled.collectAsState()
            val newUi by PreferencesManager.newUiEnabled.collectAsState()
            val glassIntensity by PreferencesManager.glassIntensity.collectAsState()
            CompositionLocalProvider(
                LocalNewUi provides newUi,
                LocalAppIcons provides if (newUi) NewIcons else LegacyIcons,
            ) {
                PvotAppTheme(
                    dynamicColor = dynamicColor,
                    colorScheme = catalogColorScheme(newUi, dynamicColor),
                ) {
                    // The preference, held to the device: solid under battery saver.
                    ProvidePvotGlassIntensity(glassIntensity) { DesignSystemShowcase() }
                }
            }
        }
    }
}

@Composable
fun DesignSystemShowcase() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var openPage by rememberSaveable { mutableStateOf<String?>(null) }
    val nav = rememberPvotCompactNavState(selectedTab to openPage)
    val tabStates = rememberSaveableStateHolder()
    val snackbar = remember { SnackbarHostState() }
    val newUi = LocalNewUi.current
    val backgroundBackdrop = rememberPvotGlassBackdrop()

    val icons = LocalAppIcons.current
    val tabs =
        listOf(
            PvotTabItem(
                iconRes = icons.home,
                labelRes = R.string.tab_home,
                contentDescriptionRes = R.string.cd_home,
            ),
            PvotTabItem(
                iconRes = icons.apps,
                labelRes = R.string.tab_apps,
                contentDescriptionRes = R.string.cd_apps,
            ),
            PvotTabItem(
                iconRes = icons.catalog,
                labelRes = R.string.tab_catalog,
                contentDescriptionRes = R.string.cd_catalog,
            ),
            PvotTabItem(
                iconRes = icons.about,
                labelRes = R.string.tab_about,
                contentDescriptionRes = R.string.cd_about,
            ),
        )

    PvotScreenScaffold(
        modifier = Modifier.fillMaxSize(),
        background = {
            if (!newUi) {
                LiveBackground(
                    modifier = Modifier.fillMaxSize().pvotGlassBackdrop(backgroundBackdrop),
                )
            }
        },
        bottomBar = {
            CatalogNavBar(
                selectedTab = selectedTab,
                onTabClick = {
                    if (it == selectedTab) openPage = null
                    selectedTab = it
                    nav.expand()
                },
                tabs = tabs,
                compact = nav.compact,
                backdrop = LocalPvotGlassBackdrop.current,
            )
        },
        fullBleedContent = true,
        snackbarHost = {
            PvotSnackbarHost(
                hostState = snackbar,
                modifier = Modifier.padding(horizontal = PvotSpacing.L),
            )
        },
    ) {
        CompositionLocalProvider(
            LocalBackgroundBackdrop provides if (newUi) null else backgroundBackdrop,
            LocalCatalogSnackbar provides snackbar,
        ) {
            Box(Modifier.fillMaxSize().nestedScroll(nav.connection)) {
                tabStates.SaveableStateProvider(selectedTab) {
                    when (selectedTab) {
                        0 -> HomeScreen(label = stringResource(R.string.tab_home))
                        1 -> AppsScreen(label = stringResource(R.string.tab_apps))
                        2 ->
                            if (newUi) CatalogHub(openPage, { openPage = it })
                            else CatalogScreen(stringResource(R.string.catalog_title))
                        3 -> AboutScreen(label = stringResource(R.string.tab_about))
                        else -> EmptyScreen(label = stringResource(R.string.app_name))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DesignSystemShowcasePreview() {
    PvotAppTheme { DesignSystemShowcase() }
}
