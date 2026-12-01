// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import com.prauga.pvot.catalog.components.LiveBackground
import com.prauga.pvot.catalog.components.LocalBackgroundBackdrop
import com.prauga.pvot.catalog.data.repository.GithubRepository
import com.prauga.pvot.catalog.hub.CatalogHub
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
import com.prauga.pvot.designsystem.components.background.PvotGlowBackground
import com.prauga.pvot.designsystem.effects.LocalPvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.ProvidePvotGlassIntensity
import com.prauga.pvot.designsystem.effects.pvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.rememberPvotGlassBackdrop
import com.prauga.pvot.designsystem.navigation.PvotTabItem
import com.prauga.pvot.designsystem.navigation.rememberPvotCompactNavState
import com.prauga.pvot.designsystem.platform.PvotBaseActivity
import com.prauga.pvot.designsystem.theme.PvotAppTheme

class MainActivity : PvotBaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PreferencesManager.init(applicationContext)
        GithubRepository.init(applicationContext)
        setPvotContent {
            val newUi by PreferencesManager.newUiEnabled.collectAsState()
            val glassIntensity by PreferencesManager.glassIntensity.collectAsState()
            val accent by PreferencesManager.accent.collectAsState()
            CompositionLocalProvider(
                LocalNewUi provides newUi,
                LocalAppIcons provides if (newUi) NewIcons else LegacyIcons,
            ) {
                PvotAppTheme(accent = accent, colorScheme = catalogColorScheme(newUi, accent)) {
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
    // The bar eases compact after a short scroll toward the end, and back after a short scroll up,
    // at the top of a list, or on a new tab.
    val compactNav = rememberPvotCompactNavState(resetKey = selectedTab)
    // The old UI is the glass demo as it was: a live background behind glass cards and a glass
    // bar. The new UI puts the glass over the accent's glow at the top of the screen.
    val newUi = LocalNewUi.current
    val backgroundBackdrop = rememberPvotGlassBackdrop()

    val icons = LocalAppIcons.current
    val tabs =
        listOf(
            PvotTabItem(
                iconRes = icons.home,
                expandedIconRes = icons.homeSelected,
                labelRes = R.string.tab_home,
                contentDescriptionRes = R.string.cd_home,
            ),
            PvotTabItem(
                iconRes = icons.apps,
                expandedIconRes = icons.appsSelected,
                labelRes = R.string.tab_apps,
                contentDescriptionRes = R.string.cd_apps,
            ),
            PvotTabItem(
                iconRes = icons.catalog,
                expandedIconRes = icons.catalogSelected,
                labelRes = R.string.tab_catalog,
                contentDescriptionRes = R.string.cd_catalog,
            ),
            PvotTabItem(
                iconRes = icons.about,
                expandedIconRes = icons.aboutSelected,
                labelRes = R.string.tab_about,
                contentDescriptionRes = R.string.cd_about,
            ),
        )

    // The scaffold holds the backdrop, the opaque background and the glass nav bar over it.
    PvotScreenScaffold(
        modifier = Modifier.fillMaxSize(),
        background = {
            if (newUi) {
                PvotGlowBackground(Modifier.matchParentSize())
            } else {
                LiveBackground(
                    modifier = Modifier.fillMaxSize().pvotGlassBackdrop(backgroundBackdrop)
                )
            }
        },
        bottomBar = {
            CatalogNavBar(
                selectedTab = selectedTab,
                onTabClick = { selectedTab = it },
                tabs = tabs,
                compact = compactNav.compact,
                backdrop = LocalPvotGlassBackdrop.current,
            )
        },
    ) { innerPadding ->
        run {
            CompositionLocalProvider(
                LocalBackgroundBackdrop provides if (newUi) null else backgroundBackdrop
            ) {
                val containerModifier =
                    Modifier.fillMaxSize()
                        .nestedScroll(compactNav.connection)
                        .padding(top = innerPadding.calculateTopPadding())

                when (selectedTab) {
                    0 -> HomeScreen(label = "Home", modifier = containerModifier)
                    1 -> AppsScreen(label = "Apps", modifier = containerModifier)
                    2 ->
                        if (newUi) {
                            CatalogHub(modifier = containerModifier)
                        } else {
                            CatalogScreen(label = "Design Catalog", modifier = containerModifier)
                        }
                    3 -> AboutScreen(label = "About", modifier = containerModifier)
                    else -> EmptyScreen(label = "None", modifier = containerModifier)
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
