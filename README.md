<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# PvotLib

The Pvot design system for Jetpack Compose.

| Module | |
|---|---|
| `design-system` | Theme, tokens, motion and components |
| `core-ui` | `UiState` and loading, empty and error content |
| `app-lock` | Locks an app behind the phone's fingerprint, face or screen lock |
| `design-system-views` | `PvotTheme` for XML layouts |
| `catalog` | App that shows every component |

## Use

```kotlin
repositories {
    maven("https://pvot-oss.github.io/PvotLib/maven")
}

dependencies {
    implementation("com.prauga.pvot:design-system:1.2.0")
    implementation("com.prauga.pvot:core-ui:1.2.0")
}
```

Documentation: [pvot-oss.github.io/developer/documentation/pvotlib](https://pvot-oss.github.io/developer/documentation/pvotlib/)

## Build

```sh
./gradlew build
./gradlew spotlessCheck detekt dependencyGuard :quality:konsist:test
```

## License

Apache-2.0. Third-party notices are in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
