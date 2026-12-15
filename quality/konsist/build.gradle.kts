// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.pvot.detekt)
}

dependencies {
    testImplementation(libs.konsist)
    testImplementation(libs.junit)
}

tasks.test {
    inputs
        .files(
            fileTree(isolated.rootProject.projectDirectory) {
                include("**/*.kt", "**/*.kts")
                exclude(
                    "**/build/**",
                    "*/dependencies/**",
                    ".gradle/**",
                    ".kotlin/**",
                    ".claude/**",
                )
            },
        )
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
