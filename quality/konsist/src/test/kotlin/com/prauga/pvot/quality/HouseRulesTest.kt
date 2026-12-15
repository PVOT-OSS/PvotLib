// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.quality

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

class HouseRulesTest {
    private val scope = Konsist.scopeFromProject()

    @Test
    fun designSystemPackagesImportOnlyEarlierLayers() {
        scope.files
            .filter { it.path.contains(MAIN_SOURCES) }
            .filter {
                layerOf(it.packagee?.name.orEmpty()).let { layer ->
                    layer != null && layer != ADAPTIVE
                }
            }
            .assertTrue { file ->
                val own = layerOf(file.packagee?.name.orEmpty())
                own in LAYERS &&
                    file.imports
                        .mapNotNull { layerOf(it.name) }
                        .all {
                            it == own ||
                                it == ADAPTIVE ||
                                LAYERS.indexOf(it) in 0 until LAYERS.indexOf(own)
                        }
            }
    }

    @Test
    fun adaptiveImportsNothingFromTheLibrary() {
        scope.files
            .filter { it.packagee?.name?.startsWith("$DESIGN_SYSTEM.$ADAPTIVE") == true }
            .assertFalse { file ->
                file.hasImport {
                    it.name.startsWith("$DESIGN_SYSTEM.") &&
                        !it.name.startsWith("$DESIGN_SYSTEM.$ADAPTIVE")
                }
            }
    }

    @Test
    fun coreUiDoesNotUseTheDesignSystem() {
        scope.files
            .filter { it.packagee?.name?.startsWith(CORE_UI) == true }
            .assertFalse { file -> file.hasImport { it.name.startsWith(DESIGN_SYSTEM) } }
    }

    @Test
    fun nothingLogsThroughAndroidLog() {
        scope.files.assertFalse { file -> file.hasImport { it.name == "android.util.Log" } }
    }

    private companion object {
        const val DESIGN_SYSTEM = "com.prauga.pvot.designsystem"
        const val CORE_UI = "com.prauga.pvot.coreui"
        const val ADAPTIVE = "adaptive"
        const val MAIN_SOURCES = "/src/main/"
        val LAYERS = listOf("theme", "motion", "effects", "navigation", "components", "platform")

        fun layerOf(name: String): String? =
            name
                .takeIf { it.startsWith("$DESIGN_SYSTEM.") }
                ?.removePrefix("$DESIGN_SYSTEM.")
                ?.substringBefore('.')
                ?.takeIf { it.first().isLowerCase() }
    }
}
