// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.pvot.android.library)
    alias(libs.plugins.pvot.android.compose)
    alias(libs.plugins.pvot.android.api)
    `maven-publish`
    alias(libs.plugins.dependency.guard)
}

dependencyGuard { configuration("releaseRuntimeClasspath") }

android {
    namespace = "com.prauga.pvot.applock"
    defaultConfig { minSdk = 24 }
    publishing { singleVariant("release") { withSourcesJar() } }
}

kotlin { explicitApi() }

dependencies {
    api(project(":design-system"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.process)

    testImplementation(libs.junit)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "app-lock"
            afterEvaluate { from(components["release"]) }
            pom {
                name.set("Pvot App Lock")
                description.set(
                    "Locks a Pvot app behind the phone's fingerprint, face or screen lock.",
                )
            }
        }
    }
}
