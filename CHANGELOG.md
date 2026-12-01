<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# Changelog

Full notes: [pvot-oss.github.io/developer/documentation/pvotlib/release-notes](https://pvot-oss.github.io/developer/documentation/pvotlib/release-notes/)

## Unreleased

### Changed (breaking)
- Dark only, built from a `PvotAccent` (ten presets, Lilac by default); `PvotAppTheme` takes `accent` instead of `darkTheme`; the light and dark palette constants are gone
- Plus Jakarta Sans type scale (`PvotFontFamily`)
- Corners are 12, 14, 16 or 18dp (`PvotCorners`, `PvotShapes.Overlay`)
- Glass has three stops, Solid, Frosted and Glass; only a held slider thumb refracts
- `PvotNavBar` is an icon capsule with an opaque accent pill and scrubbing
- Phosphor icons replace Tabler
- Every spring is critically damped; selection is the opaque `primaryContainer`; tracks and fills are opaque surfaces; held controls lift into a plain lens

### Added
- `PvotAccent`, `pvotColorScheme`, `PvotTheme.accent`, `PvotGlowBackground`, `rememberPvotCompactNavState`
- Catalog: accent picker
- `PvotGlassDefaults.HeldLensAlpha`; `contentDescription` on `PvotGlassIconButton`; 48dp touch targets on small icon buttons and seekable progress
- `PvotOnboardingSheet`, `PvotTileGrid`, `PvotStatusDot`
- `PvotPageSheet`, `PvotPullToRefreshBox`, `PvotSearchField`
- `PvotPageTransitions`: `push`, `pop`, `presentSheet`, `dismissSheet`
- `PvotTopBar`: `subtitle`, `inlineTitle`
- `PvotScreenScaffold`: `sampleContent`, `fullBleedContent`
- Adaptive layouts: `rememberPvotWindowLayout`, `PvotTwoPane`, `PvotTabletopSplit`, `PvotCenteredContent`
- `PvotSubScreen`, `PvotChoiceSheet`, `PvotTimePickerDialog`, `PvotProgressRing`
- `PvotSwitch`, `PvotMenu` title, `PvotSwipeRow` end buttons, `PvotFastScroller` for grids
- Lift to lens on the segmented control, nav bar and slider; `Modifier.pvotGlassPress`
- `PvotGlassStyle.dome` and `saturation`
- `PvotAvatarStack`, calendar components, camera controls
- Catalog: glass playground

### Changed
- Min SDK 24 for `design-system` and `core-ui`; `java.time` components require API 26
- Scaffold and glass surface content use `onSurface`
- Glass refracts inward, with Glisse's defaults
- `PvotSwitchRow.switchColors` is a `PvotSwitchColors`

### Fixed
- A tap on a switch or segmented control no longer clicks its clickable parent
- Scaffold and top bar clear a side cutout in landscape
- Scaffold content padding stays steady while the top bar folds
- `rememberPvotTopBarCompact` no longer flickers at the fold point

## 1.0.0 (2026-11-03)

### Added
- Glass: `pvotGlass`, `pvotGlassBackdrop`, glass cards, nav bar, top bar and sheets
- `design-system-views`: `PvotTheme` for XML apps, tokens generated from Compose
- `PvotDialog`, `PvotBottomSheet`, `PvotPersistentSheet`, `PvotTextField`, `PvotSlider`, `PvotRangeSlider`
- Buttons, list rows, swipe rows, fast scroller, settings rows, segmented control, tab row
- Call controls, keypad, slide to act, progress bars, snackbar
- `core-ui`: `UiState`, loading, empty and error content
- Public API checked against `api/`
- Maven repository at https://pvot-oss.github.io/PvotLib/maven

### Changed
- Glass intensity 0 is solid
- AGP 9.5, Kotlin 2.4.21, Java 21
- New palette; nav bar is larger and takes `compact`

### Fixed
- Swipe row corners no longer show the action color
- Glass shader compiles on devices that reserve `smooth`
