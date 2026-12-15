// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class DetektConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("dev.detekt")
            extensions.configure<DetektExtension> {
                config.setFrom(
                    isolated.rootProject.projectDirectory.file("config/detekt/detekt.yml"),
                )
                buildUponDefaultConfig.set(true)
                baseline.set(layout.projectDirectory.file("detekt-baseline.xml"))
            }
            dependencies { add("detektPlugins", libs.lib("detekt-compose")) }
        }
}
