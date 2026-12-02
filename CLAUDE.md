<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# PvotLib

PvotLib is the Pvot design system: a Jetpack Compose library (`design-system`, `core-ui`) plus a
catalog app (`catalog`) that shows every token and component. PVOT-OSS improves existing open source
apps, and this library is how those apps get one consistent look. It is used two ways:

| You are... | Read this first |
|---|---|
| Moving an **existing app** onto the design system (for example PvotMeasure) | [docs/REVAMP_EXISTING_APP.md](docs/REVAMP_EXISTING_APP.md) |
| Starting a **new app** on the design system | [docs/NEW_APP.md](docs/NEW_APP.md) |
| Adding or changing a **library component** | [docs/GUIDE.md](docs/GUIDE.md) sections 7 and 8, then the rules below |

[docs/GUIDE.md](docs/GUIDE.md) is the reference for every token, motion spec and component. Read the
catalog page for a component before using it: `catalog/.../hub/` has one page per component, with
live demos and a usage snippet.

## Working agreements

- **Never commit or push.** Make the change, then tell the user what to commit. The user owns git.
  Work happens on `feat/design-revamp` (the `fork` remote is `debz-g/PvotLib`); `origin` is
  PVOT-OSS and is not ours to push to.
- Ask before anything hard to undo or outward-facing. Keep to what was asked.
- Say what you verified and what you did not. "It builds" is not "I looked at it on the device".
- Look at UI changes on a phone, not just in the build: `./gradlew :catalog:installDebug`. The
  user's test device is an S23; the iOS simulator tools do not apply, this is Android.

## The design in one screen

- **Look:** minimal and clean. Near-neutral dark ground, colour only where it matters (selected tab,
  control fills, containers) and a soft accent glow at the top of the screen that the glass frosts.
  Generous space, soft filled surfaces with a faint rim light, no heavy outlines or shadows. **Dark
  only**: there is no light mode (see `docs/LIGHT_MODE.md`). Check a change under a few accents.
- **Motion:** short, eased, a little springy, never sluggish and never bouncing a layout. Use
  `PvotMotion` and `PvotDurations`. Press feedback on anything tappable, `pvotReveal` for list
  entrances, ease state changes with the settle curve.
- **Interaction:** think about the finger. Large touch targets (48dp minimum), the whole surface of a
  field or row is the target, haptics on meaningful ticks, drag where drag is natural (nav bar,
  sliders, sheets), undo instead of confirm where an action is reversible.
- **Icons:** Phosphor Icons (MIT), Regular weight at 24dp for everyday UI, the Fill twin for a selected
  or active state (a selected tab), as vector drawables tinted through `LocalContentColor`. Pick and
  convert them with the design-assets skill (`scripts/phosphor.py`, `references/icons.md`). Credit lives
  in `THIRD_PARTY_NOTICES.md`; keep the per-file comment.

## Component rules

Use the Pvot component whenever one exists. Do not use the Material equivalent.

| Need | Use | Never |
|---|---|---|
| Bottom navigation | `PvotNavBar` (`compact` driven by scroll) | `NavigationBar` |
| Slider, range | `PvotSlider`, `PvotRangeSlider` | Material `Slider`, `RangeSlider` |
| Text input, search | `PvotTextField` | `TextField`, `OutlinedTextField` |
| Dialog | `PvotDialog` + `PvotDialogAction` | `AlertDialog` |
| Bottom sheet | `PvotBottomSheet` + `PvotSheetItem` | `ModalBottomSheet` |
| Card / surface | `PvotCard` | `Card` |
| Screen scroll container | `PvotScreen` | bare `LazyColumn` |
| Loading placeholder | `PvotSkeleton`; `PvotLoadingContent` for a whole screen | ad-hoc shimmer |
| Loading, empty, error | `UiState<T>`, `PvotLoadingContent`, `PvotEmptyContent`, `PvotErrorContent` | one-off layouts |
| Time, duration | `PvotClockPicker`, `PvotDurationPicker` | Material time picker |
| Group title | `PvotSectionHeader` | ad-hoc `Text` |
| Button | `PvotButton` (`PvotButtonStyle`) | `Button`, `FilledTonalButton`, `TextButton` |
| Floating action button | `PvotFab` | `FloatingActionButton`, `ExtendedFloatingActionButton` |
| Top bar | `PvotTopBar` + `PvotTopBarAction` (`compact` driven by scroll) | `TopAppBar`, `LargeTopAppBar` |
| List item | `PvotListRow`, `PvotLetterTile` | `ListItem` |
| Swipe actions | `PvotSwipeRow` | `SwipeToDismissBox` |
| Fast scroll through a sectioned list | `PvotFastScroller` | a hand-made scrollbar |
| Switch | `PvotSwitch` | `Switch` |
| Settings row | `PvotSwitchRow`, `PvotPreferenceRow` | `ListItem` + `Switch` |
| Menu | `PvotMenu` + `PvotMenuItem` | `DropdownMenu`, `PopupMenu` |
| Segmented choice | `PvotSegmentedControl` | `SegmentedButton` |
| Tabs over a list | `PvotTabRow` | `TabRow`, `PrimaryTabRow` |
| Icon-only button | `PvotIconButton` | `IconButton`, `FilledIconButton` |
| Grouped rows on a card | `PvotListGroup` | `Card` + `HorizontalDivider` |
| Progress, shares | `PvotLinearProgress`, `PvotProportionBar` | `LinearProgressIndicator` |
| Snackbar | `PvotSnackbarHost` | `SnackbarHost` |

**XML apps.** A View-based app (Messages, Phone) parents its theme on `PvotTheme` from
`design-system-views` and keeps its layouts; Material Components widgets restyle on their own. Only
screens being reworked move to Compose, through a `ComposeView` under `PvotAppTheme`. The XML tokens
are generated: after changing `Color.kt`, `Shape.kt`, `Spacing.kt` or `PvotDurations.kt` run
`./gradlew tokensDump` and commit `pvot_tokens.xml`; `tokensCheck` fails CI otherwise.

Not built yet (chips, checkboxes, radio buttons, circular progress): use the Material 3
component, which `PvotAppTheme` already styles, and keep it to default parameters so a Pvot version
can replace it cleanly. If a screen needs one badly, say so and propose adding it to the library
rather than hand-styling it in the app.

## Tokens, not literals

- Color: `MaterialTheme.colorScheme.*`, derived from the app's `PvotAccent`. Never a hex in app or
  component code. Component-specific colors go in that component's `*Colors` and `*Defaults`.
- Space: `PvotSpacing` (XS 4, S 8, M 12, L 16). Screens pad L; items sit M apart; sections about 28dp.
- Shape: corners are 12, 14, 16 or 18dp and never rounder (`PvotCorners`; `PvotShapes` Small 12,
  Selection 14, Card 16, Overlay 18 for dialogs, sheets and menus), plus the circle or capsule (`Pill`).
  The bottom nav bar is the exception: it keeps its capsule radii.
- Type: `MaterialTheme.typography` (Plus Jakarta Sans). Do not set raw font sizes except inside a
  component.
- Motion: `PvotMotion`, `PvotDurations`. Do not invent durations.

## Library code rules (summary of GUIDE.md section 7)

- Explicit API mode: every public declaration says `public` and its type, and has KDoc.
- The public API is recorded in `design-system/api/design-system.api` and `core-ui/api/core-ui.api`.
  After any public change run `./gradlew apiDump` and tell the user the `.api` diff is part of the
  change. CI fails without it.
- Layers: `theme` → `effects` → `motion` → `components`, `navigation` → `platform`. A package imports
  only from earlier layers. `core-ui` does not depend on `design-system`.
- Library resources start with `pvot_`. All user-visible text in an app is a string resource.
- Components take `colors`/`sizes` parameters whose defaults come from a `*Defaults` object; the
  theme never holds component configuration.
- A new component is not done until it has: the composable with KDoc, a catalog page listed in
  `CatalogEntries.kt`, a row in the GUIDE components table, a README roadmap row, a CHANGELOG entry
  under the unreleased version, and a look on the device.

## Commands

```
./gradlew :catalog:assembleDebug     # build the catalog
./gradlew :catalog:installDebug      # install on the connected device
./gradlew apiDump                    # record public API changes
./gradlew build                      # build, test, API check, lint
```

If the wrapper's Gradle distribution cannot be downloaded, a compatible Gradle already in
`~/.gradle/wrapper/dists` can run the same tasks. Do not edit the wrapper properties to work around it.
Min SDK is 27 (24 for `design-system-views`, so XML apps on older Android can use it); compile SDK is 37.1.

## Where things are

```
design-system/   theme, effects, motion, components, navigation, platform
core-ui/         UiState and loading / error / empty content
design-system-views/  PvotTheme and the tokens as XML resources, for View-based apps (no Compose)
catalog/         the catalog app; hub/ holds the pages, legacy/ the pre-redesign UI
docs/            GUIDE.md plus the two playbooks above
```

The catalog has an "Enable New UI" switch (About, Settings). Off shows the pre-redesign UI from
`catalog/.../legacy/`; every redesign change in the catalog is gated on `LocalNewUi`. Library
defaults are the new design, with no switch.
