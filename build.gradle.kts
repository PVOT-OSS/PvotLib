// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.dependency.guard) apply false
    alias(libs.plugins.spotless)
}

val generated =
    listOf("**/build/**", ".gradle/**", ".kotlin/**", ".claude/**", ".idea/**", "*/dependencies/**")

fun sources(vararg patterns: String, excluded: List<String> = generated) =
    fileTree(rootDir) {
        include(*patterns)
        exclude(excluded)
    }

spotless {
    kotlin {
        target(sources("**/*.kt"))
        ktfmt().kotlinlangStyle()
    }
    kotlinGradle {
        target(sources("**/*.gradle.kts"))
        ktfmt().kotlinlangStyle()
    }
    format("text") {
        target(
            sources(
                "**/*.md",
                "**/*.xml",
                "**/*.yml",
                "**/*.yaml",
                "**/*.toml",
                "**/*.txt",
                "**/*.properties",
                "**/*.pro",
                "**/*.bp",
                "**/.gitignore",
                excluded = generated + "local.properties",
            ),
        )
        trimTrailingWhitespace()
        endWithNewline()
    }
}
