<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# Revamping an existing app onto PvotLib

A playbook for moving an app (PvotMeasure, PvotCalculator, Messages, ...) from its current UI to the
Pvot design system. The aim is not a reskin: the app should end up using the library's components
and tokens, so it looks and moves like every other Pvot app and gets future fixes for free.

Read [CLAUDE.md](../CLAUDE.md) first for the rules that apply everywhere. This file is the process.

## Principles

1. **Components over styling.** If the library has the component, use it. Do not restyle a Material
   widget to resemble one. See the table in CLAUDE.md.
2. **Behavior stays, presentation changes.** Do not change what the app does, its data layer,
   navigation graph or business logic, unless the user asked. A revamp that quietly changes behavior
   is hard to review and easy to regress.
3. **Fix the library, not the app.** If a component is missing or wrong, the fix belongs in PvotLib
   (GUIDE.md section 8). Do not paste a one-off workaround into the app; report the gap.
4. **Small, reviewable steps, each one runnable.** The app builds and launches after every step.
5. **Do not commit or push.** Hand the user a summary per step and let them commit.

## 0. Before touching code

- Read the app's README, module layout and screens. List every screen and every distinct UI element.
- Build it and run it on the device first. Screenshot each screen as the "before".
- Find the existing design: theme, colors, fonts, custom views, icon set, animations. Note anything
  the library cannot express (a custom canvas, camera overlay, AR view). Those stay as they are,
  wrapped in the new theme.
- Check the app's license is compatible (Apache-2.0 is). Add Tabler's notice to the app's third-party
  file when its icons are adopted.

Write a short inventory for the user: screens, components found, and the Pvot component each maps
to. Get a nod on anything ambiguous before starting.

## 1. Add the dependency

From the Maven repository (preferred) or as a source include, see README "Installation". Components
added after 1.0.0 only exist in a newer release or when including from source; check CHANGELOG.

```kotlin
// libs.versions.toml
pvot-design-system = { group = "com.prauga.pvot", name = "design-system", version.ref = "pvot" }
pvot-core-ui       = { group = "com.prauga.pvot", name = "core-ui", version.ref = "pvot" }
pvot-design-system-views = { group = "com.prauga.pvot", name = "design-system-views", version.ref = "pvot" }  // XML apps
```

Compose UI, Material 3 and Activity Compose come with the library. Remove any duplicate declarations
in the app's own catalog that now conflict.

## 2. Theme first

Everything else depends on this being right.

1. Make the main activity extend `PvotBaseActivity` (edge-to-edge) and call `setPvotContent { }`.
2. Wrap the content in `PvotAppTheme`. Keep dynamic color off unless the app already offered it.
3. Delete the app's own `MaterialTheme`, color and typography definitions, and the XML theme's color
   attributes the Compose UI no longer reads. Keep the XML theme only for window background and the
   splash.
4. Replace hardcoded `Color(0x...)` in composables with `MaterialTheme.colorScheme` roles. Where the
   old color has no role, pick the nearest role; do not add a new color.
5. Build, run, screenshot. Even before any component changes the app should look recognisably Pvot:
   violet primary, tinted surfaces, black dark background.

**A View-based app** (XML layouts, Material Components or AppCompat widgets) takes the theme first and
Compose later:

1. Add `design-system-views` and re-parent the app's base theme on `PvotTheme` (or `PvotTheme.Light`
   / `PvotTheme.Dark` where the app picks the mode itself, `PvotTheme.Dialog` for dialog activities).
   If the base theme was AppCompat, Material Components widgets now work; AppCompat widgets keep
   working.
2. Point the app's own theme attributes at Pvot roles instead of its old colors: backgrounds to
   `?android:colorBackground` or `?attr/colorSurface`, dividers to `?attr/colorOutlineVariant`,
   soft fills (message bubbles, search fields) to `?attr/colorSurfaceVariant`, accents to
   `?attr/colorPrimary`. Delete the old color definitions as they fall out of use.
3. Check every style that set `android:background` to `?attr/colorPrimary` to mean "the toolbar
   color": under `PvotTheme` primary is the violet accent, so toolbars want `?attr/colorSurface`.
4. Build, run, screenshot every screen in light and dark. Then continue with step 3 below only for
   screens being reworked, each hosted in a `ComposeView` under `PvotAppTheme`.

## 3. Scaffold and navigation

- Replace the app's bottom navigation with `PvotNavBar`. Tabs are `PvotTabItem(iconRes, labelRes,
  contentDescriptionRes)`. Keep to 3 to 5 tabs.
- Apps with a top-level screen list use `PvotScreen` for each scrolling screen, so content clears the
  nav bar and scrolls with the compact behavior.
- Add scroll-driven compaction in the scaffold: swiping up through a list compacts the bar,
  swiping down or switching tabs restores it. Copy the `NestedScrollConnection` pattern from
  `catalog/.../MainActivity.kt` and pass `compact` to the bar.
- Apps without tabs (single task apps) skip the bar; do not add one for its own sake. Use a plain
  top row with a back control and a `PvotSectionHeader`-style title.
- Screen-to-screen transitions: slide plus fade using `PvotMotion.Settle` at `PvotDurations.Long`, as
  the catalog hub does. Keep the previous screen's scroll position.

## 4. Replace components, in this order

Go screen by screen, not widget type by widget type, so each screen is finished and verifiable.

| Existing | Becomes | Notes |
|---|---|---|
| `Card`, custom surfaces | `PvotCard` | add `onClick` for tappable ones; no manual elevation |
| `LazyColumn` of items | `PvotScreen` | keep item content, use `pvotReveal(index)` for entrance |
| Spinners, shimmer | `PvotSkeleton`, `PvotLoadingContent` | skeletons shaped like the real content |
| Ad-hoc empty/error layouts | `PvotEmptyContent`, `PvotErrorContent` | drive from `UiState<T>` |
| `Slider`, `RangeSlider` | `PvotSlider`, `PvotRangeSlider` | `steps` for discrete values |
| `TextField`, `OutlinedTextField` | `PvotTextField` | label as a string; validation via `isError` + `supportingText` |
| `AlertDialog` | `PvotDialog` | `visible` flag, not conditional composition; destructive actions use `PvotDialogActionStyle.Destructive` |
| `ModalBottomSheet`, action menus | `PvotBottomSheet` + `PvotSheetItem` | menus with 2 to 6 actions fit a sheet better than a dropdown |
| Time and duration inputs | `PvotClockPicker`, `PvotDurationPicker` | |
| Section titles | `PvotSectionHeader` | |

For widgets the library does not have, keep the Material 3 component with default parameters and no
local styling; list it in the "library gaps" report (step 7).

Per screen, also apply:
- **Spacing:** screen padding `PvotSpacing.L`, items `M` apart, sections about 28dp. Remove magic
  numbers; every `dp` should be a token or have a reason.
- **States:** every screen that loads has loading, empty and error. Do not leave a blank screen.
- **Press and motion:** tappable things have press feedback (`PvotCard(onClick)` does; custom rows use
  `pvotPressScale`). Changing content animates (`animateContentSize`, crossfade, `AnimatedContent`).
- **Touch targets:** 48dp minimum. Make the whole row or surface the target, not just the label.
- **Text:** all strings in `strings.xml`. No hardcoded text.

## 5. Icons

Swap the app's icons for Phosphor icons: the Regular weight everywhere, and its Fill twin for a
selected or active state (each tab's `expandedIconRes`).

1. Find each icon on phosphoricons.com, or `phosphor.py search <term>`; prefer the closest meaning,
   not the closest shape.
2. Convert with the design-assets skill's script, which writes tinted 24dp vector drawables:
   `python3 -I ~/.claude/skills/design-assets/scripts/phosphor.py get <names> --pair --out
   app/src/main/res/drawable --prefix ic_`. `--pair` adds the `_fill` twin.
3. Tint through `LocalContentColor` (plain `Icon` with no `tint`) or a theme role. Never a hex.
4. Keep the license comment in each file and add Phosphor (MIT) to the app's third-party notices.

Domain-specific glyphs with no Phosphor equivalent (for example a ruler overlay marker) may stay as
custom drawables; draw them filled on the same 256 grid so they sit with the rest.

## 6. Handling what the library cannot do

- **Custom canvases and camera or AR views** stay. Style only what surrounds them: controls sit on
  `PvotCard` or tinted surfaces, with `MaterialTheme.colorScheme` colors and `PvotSpacing`.
- **Full-screen immersive screens** may hide the nav bar; do it with a `visible` flag and animate it.
- **Anything that would need hand-styling** a Material widget: stop and report it. Do not fork the
  look into the app.

## 7. Verify, then report

For every screen: build, install, and look at it on the device in dark and light, at default and large
font size, and with TalkBack labels present (content descriptions on icon-only controls). Exercise the
interactions: tap, long press, drag, rotate, keyboard open on any text field.

Hand the user:
1. What changed, screen by screen, with before/after if screenshots were taken.
2. What was **not** verified.
3. **Library gaps:** components the app needed that PvotLib lacks or that behaved wrongly, each with a
   concrete proposal. This list is how the library improves.
4. A suggested commit split (theme, scaffold, then one per screen). Do not run git commit or push.

## Common mistakes

- Restyling `NavigationBar` instead of using `PvotNavBar`.
- Leaving a Material `Slider` or `AlertDialog` "for now".
- Hex colors or magic `dp` creeping back in.
- Wrapping a `PvotScreen` in another scroll container (nested vertical scroll crashes).
- Showing a dialog by adding it conditionally, which loses the exit animation: pass `visible`.
- Changing behavior while changing looks.
- Declaring done without running it on the device.
