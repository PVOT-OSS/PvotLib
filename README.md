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

## App lock

`app-lock` covers an app with the phone's fingerprint, face or screen lock. The app stores no
PIN or biometric data; the device handles verification.

```kotlin
dependencies {
    implementation("com.prauga.pvot:app-lock:1.2.0")
}
```

Get the process-wide lock, wrap the app's content in `PvotAppLockGate`, and offer
`PvotAppLockSettings` in the app's settings:

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.prauga.pvot.applock.PvotAppLock
import com.prauga.pvot.applock.PvotAppLockGate
import com.prauga.pvot.applock.PvotAppLockSettings

@Composable
fun App() {
    val lock = PvotAppLock.get(LocalContext.current)
    PvotAppLockGate(lock, appName = "Notes") {
        // Screens stay composed underneath the lock.
        AppContent()
    }
}

@Composable
fun AppLockSettings() {
    val lock = PvotAppLock.get(LocalContext.current)
    PvotAppLockSettings(lock, title = "App lock")
}
```

The lock turns on after the user confirms they are them. Once enabled, the app locks when it
starts and when it comes back after the chosen timeout (`PvotLockTimeout`). The gate also hides
the app from recent-app thumbnails on Android 13 and later.

## Build

```sh
./gradlew build
./gradlew spotlessCheck detekt dependencyGuard :quality:konsist:test
```

## License

Apache-2.0. Third-party notices are in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
