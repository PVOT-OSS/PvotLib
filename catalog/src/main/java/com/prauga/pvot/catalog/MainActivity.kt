// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog

import android.os.Bundle
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import com.prauga.pvot.catalog.components.CatalogIcons
import com.prauga.pvot.catalog.data.repository.GithubRepository
import com.prauga.pvot.catalog.hub.CatalogHub
import com.prauga.pvot.catalog.screens.AboutScreen
import com.prauga.pvot.catalog.screens.AppsScreen
import com.prauga.pvot.catalog.screens.EmptyScreen
import com.prauga.pvot.catalog.screens.HomeScreen
import com.prauga.pvot.catalog.utils.PreferencesManager
import com.prauga.pvot.designsystem.components.PvotScreenScaffold
import com.prauga.pvot.designsystem.components.background.PvotGlowBackground
import com.prauga.pvot.designsystem.effects.LocalPvotGlassBackdrop
import com.prauga.pvot.designsystem.effects.ProvidePvotGlassIntensity
import com.prauga.pvot.designsystem.navigation.PvotNavBar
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
            val dynamicColor by PreferencesManager.dynamicColorEnabled.collectAsState()
            val glassIntensity by PreferencesManager.glassIntensity.collectAsState()
            PvotAppTheme(dynamicColor = dynamicColor) {
                // The preference, held to the device: solid under battery saver.
                ProvidePvotGlassIntensity(glassIntensity) { DesignSystemShowcase() }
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
    val icons = CatalogIcons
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

    PvotScreenScaffold(
        modifier = Modifier.fillMaxSize(),
        background = { PvotGlowBackground(Modifier.matchParentSize()) },
        bottomBar = {
            PvotNavBar(
                selectedTab = selectedTab,
                onTabClick = { selectedTab = it },
                tabs = tabs,
                compact = compactNav.compact,
                backdrop = LocalPvotGlassBackdrop.current,
            )
        },
    ) { innerPadding ->
        val containerModifier =
            Modifier.fillMaxSize()
                .nestedScroll(compactNav.connection)
                .padding(top = innerPadding.calculateTopPadding())

        when (selectedTab) {
            0 -> HomeScreen(label = "Home", modifier = containerModifier)
            1 -> AppsScreen(label = "Apps", modifier = containerModifier)
            2 -> CatalogHub(modifier = containerModifier)
            3 -> AboutScreen(label = "About", modifier = containerModifier)
            else -> EmptyScreen(label = "None", modifier = containerModifier)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DesignSystemShowcasePreview() {
    PvotAppTheme { DesignSystemShowcase() }
}
