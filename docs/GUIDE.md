<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# PvotLib guide

The reference for the Pvot design system: how the libraries are laid out, every token, the motion
specs, each component, and the rules for working on the libraries. To add PvotLib to an app, see
[Installation](../README.md#installation).

- **Artifacts:** `com.prauga.pvot:design-system` and `com.prauga.pvot:core-ui`, released together
  under one version
- **Packages:** `com.prauga.pvot.designsystem`, `com.prauga.pvot.coreui`
- **Min SDK:** 27 (24 for `design-system-views`) · **Compile SDK:** 37.1
- **Depends on (exposed as `api`):** Compose BOM, Compose UI, Material 3, Activity Compose
- **AOSP:** built inline as `PvotDesignSystem` and `PvotCoreUi` (`Android.bp`)
- **Catalog app:** `catalog/` shows every component on a phone

```
design-system/src/main/java/com/prauga/pvot/designsystem/
├── theme/        PvotAppTheme, PvotTheme, PvotThemeDefaults, palette, PvotTypography, PvotShapes, PvotSpacing
├── effects/      pvotPressScale, pvotGlassPress, pvotGlass, pvotGlassBackdrop, pvotGlassRim, PvotGlassStyle, PvotGlassDefaults
├── motion/       PvotMotion, PvotDurations, pvotReveal
├── adaptive/     rememberPvotWindowLayout, PvotWindowLayout, PvotWindowWidth, PvotWindowHeight, PvotHinge, PvotTwoPane,
│                 PvotTabletopSplit, PvotCenteredContent, PvotAdaptiveDefaults
├── components/   PvotCard, PvotGlassCard, PvotGlassIconButton, PvotScreen, PvotSkeleton, PvotDialog, PvotDialogContent, PvotBottomSheet,
│   │             PvotSegmentedControl, PvotSnackbarHost, PvotSnackbar, PvotSlideToAct, PvotCapsule,
│   │             PvotTabRow, PvotSubScreen, PvotChoiceSheet
│   ├── call/     PvotCallButton, PvotCallActionButton, PvotCallAction, their *Colors and *Defaults
│   ├── keypad/   PvotKeypad, PvotKeypadKey, PvotKeypadColors, PvotKeypadDisplay, their *Defaults
│   ├── progress/ PvotLinearProgress, PvotProportionBar, PvotProgressRing, their *Colors and *Defaults
│   ├── button/   PvotButton, PvotButtonStyle, PvotFab, PvotIconButton, their *Colors and *Defaults
│   ├── list/     PvotListRow, PvotLetterTile, PvotAvatar, PvotAvatarStack, PvotSwipeRow, PvotSwipeAction, PvotSwitchRow, PvotPreferenceRow, PvotListGroup, PvotFastScroller
│   ├── picker/   PvotClockPicker, PvotDurationPicker, PvotTimePickerDialog, PvotPickerColors, PvotPickerDefaults
│   ├── textfield/ PvotTextField, PvotTextFieldColors, PvotTextFieldDefaults
│   └── slider/   PvotSlider, PvotRangeSlider, PvotSliderColors, PvotSliderDefaults
├── navigation/   PvotNavBar, PvotNavBarItem, PvotTabItem, PvotNavBarColors, PvotNavBarSizes, PvotNavBarDefaults,
│                 PvotTopBar, PvotTopBarAction, rememberPvotTopBarCompact
└── platform/     PvotBaseActivity, enablePvotEdgeToEdge, setPvotContent

core-ui/src/main/java/com/prauga/pvot/coreui/
└── UiState, PvotLoadingContent, PvotErrorContent, PvotEmptyContent, PvotSectionHeader
```

Packages are layered: `theme` → `effects` → `motion` → `components`, `navigation` → `platform`.
A package only imports from the layers before it; `theme` imports nothing from the library.
`adaptive` imports nothing from the library either, so any layer may use it.
`core-ui` doesn't depend on `design-system`.

---

## 1. Setup

```kotlin
class MainActivity : PvotBaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setPvotContent {
            PvotAppTheme(dynamicColor = true) {
                // content
            }
        }
    }
}
```

`PvotBaseActivity` turns on edge-to-edge before any content is set. `PvotAppTheme` installs a
Material 3 theme, so stock Material components pick up the Pvot palette too.

An activity that has to extend something else (an `AppCompatActivity`, a dialer's in-call
activity) gets the same setup from two extensions on `ComponentActivity`:

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enablePvotEdgeToEdge()
    setPvotContent { PvotAppTheme { /* content */ } }
}
```

| Parameter | Default | |
|---|---|---|
| `darkTheme` | `isSystemInDarkTheme()` | Which arrangement of the palette to use |
| `dynamicColor` | `false` | Prefer the wallpaper colors on Android 12+ |
| `colorScheme` | `PvotThemeDefaults.colorScheme(darkTheme, dynamicColor)` | Overrides both of the above |
| `typography` | `PvotTypography` | |

`PvotTheme.isDynamicColor` tells components whether dynamic color is in effect;
`PvotThemeDefaults.isDynamicColorSupported` whether the device can supply it.

A View-based app does not need Compose to look Pvot: see [XML and View-based apps](#9-xml-and-view-based-apps).

## 2. Color

Pvot is **dark only**. There is no light arrangement; [LIGHT_MODE.md](LIGHT_MODE.md) records how one
would be derived if it is ever wanted.

The look is near-neutral grey ground with colour in a few places: the selected tab, the thumb and
fill of a control, a container, and the glow behind the glass at the top of a screen. No surface
ever turns into the accent.

**Accents.** An app picks one `PvotAccent` and the whole scheme is derived from it by
`pvotColorScheme(accent)`; `PvotAppTheme(accent = ...)` does this for you, and eases every role to a
new accent when it changes. `PvotTheme.accent` reads the accent in scope. Each accent is a `main`
(Material `primary`), a `partner` (`secondary`, the far side of the glow, gradients), a `soft` tone
(`tertiary`, text on an accent container) and `onMain`. All ten are tuned to the same brightness,
each a vivid pastel: lifted toward light at nearly the most chroma sRGB can show at that lightness
(OKLCH), so every one passes the same contrast on the same surfaces (`PvotAccentTest` checks every
pair).

| `PvotAccent` | main | partner |
|---|---|---|
| `Azure` | `#39A4FD` | `#2BD5E7` |
| `Sky` | `#18D2FD` | `#2BDBB7` |
| `Teal` | `#18D3BF` | `#2BE26A` |
| `Green` | `#17DB69` | `#A5D125` |
| `Lime` | `#94EE18` | `#2BDCB1` |
| `Sunflower` | `#FECD49` | `#FCA862` |
| `Tangerine` | `#FE9054` | `#FC9FAD` |
| `Red` | `#FD7273` | `#FCA677` |
| `Pink` | `#FE82B8` | `#FCA584` |
| `Lilac` (default) | `#BC8BFD` | `#FC9BC6` |

**Neutrals.** The ground sits just off black (`#0D0D0E`), and surfaces step up by lightness
(`surfaceContainerLow` `#131315` to `surfaceContainerHighest` `#27272A`). Every grey takes a faint
tint of the accent, 3 to 8 percent, so a Teal app reads a little cool and a Tangerine one a little
warm. Containers mix the hue into the base surface (`primaryContainer` is 32 percent of `main`).

**Semantic roles.** Material has no success or warning role, so `PvotTheme.extendedColors` adds
them: `success`, `onSuccess`, `successContainer`, `onSuccessContainer` and the four `warning`
roles (`PvotDefaultExtendedColors`, passed to `PvotAppTheme` as `extendedColors`). Success is an
answer button or a saved state; warning a caution that is not an error, such as a call on hold.
Errors keep `colorScheme.error` (`#FF6B6E`). These hues stay the same under every accent and under
dynamic color. Every pair meets 4.5:1.

| Role | Value |
|---|---|
| success | `#5FD48A` |
| successContainer | `#1C3A28` |
| warning | `#F5C451` |
| warningContainer | `#3D3218` |

**Selection is opaque.** Anything selected or on (a segment, a tab's pill, a row, a toggled icon
button, a day) sits on `primaryContainer` with `onPrimaryContainer` content: the accent mixed into a
dark surface, so it holds its colour over a photo or bright content under glass. Tracks and fills
that can sit over unknown content are opaque surface steps (`surfaceContainerHigh`/`Highest`), never
a see-through white.

Component colors come from each component's `*Defaults` object and are never read from the theme
directly; see [Components](#6-components).

## 3. Typography

`PvotTypography` sets every style in **Plus Jakarta Sans**, bundled as one variable font
(`pvot_plus_jakarta_sans`, SIL Open Font License) and exposed as `PvotFontFamily`. Display and
headline styles are bold with tight tracking (down to -0.03em), titles and labels semi-bold, body
regular with a little tracking. Use tabular figures (`fontFeatureSettings = "tnum"`) for numbers
that change.

## 4. Shape & spacing

Corners come in four radii only: **12, 14, 16 and 18dp** (`PvotCorners.Small`, `Medium`, `Large`,
`ExtraLarge`). Nothing is rounder than 18dp except a true circle or capsule; a larger radius makes
a surface look inflated and cartoonish. The one exception is `PvotNavBar`, which keeps its
capsule bar and capsule items (`PvotNavBarSizes`).

| `PvotShapes` | Value | Used by |
|---|---|---|
| `Small` | 12dp corners | `PvotSkeleton`, chips, swatches |
| `Selection` | 14dp corners | picker selection row, rows inside a card |
| `Card` | 16dp corners | `PvotCard`, `PvotGlassCard` |
| `Overlay` | 18dp corners | `PvotDialog`, sheets, menus, floating panels |
| `Pill` | circle | avatars, thumbs, round and capsule controls |

| `PvotSpacing` | Value | Used for |
|---|---|---|
| `XS` | 4dp | gaps between closely related elements |
| `S` | 8dp | gaps inside a component, e.g. icon to label |
| `M` | 12dp | gaps between list items |
| `L` | 16dp | padding around a screen's content |

## 5. Motion

| `PvotDurations` | ms | Used for |
|---|---|---|
| `Short` | 200 | quick state changes, e.g. a nav item scaling on selection |
| `Medium` | 240 | a nav item growing into or out of its pill |
| `Long` | 260 | a list item revealing into place |
| `ThemeChange` | 420 | every color role easing to a new accent |
| `GlowBreath` | 14000 | one slow breath of the glow behind the glass |

`PvotMotion` holds the rest:

| Value | |
|---|---|
| `Settle` | Expo-out easing, `CubicBezierEasing(0.16, 1, 0.3, 1)` |
| `RevealDurationMillis` | 260 (`PvotDurations.Long`) |
| `StaggerStepMillis` | 20, delay added per item |
| `MaxStaggeredItems` | 3, past this the delay stops growing |
| `RevealRise` | 12dp |
| `PressedScale` | 0.97 |
| `PressSpring` / `pressSpring()` | damping 0.55, `StiffnessMediumLow`: settles with some life |
| `TouchHoldMillis` | 150: a touch resting this long on a control belongs to it, not the list |
| `slideSpring()` | damping 0.92, stiffness 1024: a selection sliding to the item picked |
| `followSpring()` | damping 0.94, stiffness 2500: a selection keeping up with the finger |
| `liftSpring()` | damping 0.92, stiffness 676: a thumb lifting into a lens and settling back |

**Press feedback:** `Modifier.pvotPressScale(interactionSource)` scales an element to
`PressedScale` on `PressSpring` while pressed. `PvotCard` applies it when it has an `onClick`.
Glass controls use `Modifier.pvotGlassPress(cornerRadius)` instead: the longer side grows by
`PvotGlassDefaults.PressGrow` (so a round button and a wide pill swell alike), the element
stretches a little toward a drag and follows it by up to `PressFollow`, a soft light shows at the
point of touch, and on release it springs back past its size on `ReleaseSpring`.
`pvotGlassSurface` applies it when it has an `onClick`.

**Lift to lens:** a thumb or selection held under the finger lifts into a lens over its track
(`liftSpring`), follows the finger (`followSpring`), and settles where it is let go
(`slideSpring`). `PvotSegmentedControl`, `PvotSlider` and `PvotSwitch` do this (`PvotNavBar` lifts its
pill into a plain lighter lens with a rim instead, on `quickSpring`, `restSpring` and `glideSpring`); the
lens is `pvotGlass` over the control's own content marked as a `pvotGlassBackdrop`, in
`PvotGlassDefaults.lensStyle(lift)`. A quick swipe up or down that starts on such a control still
scrolls the list; a press that rests `TouchHoldMillis`, or a drag already under way along the
control, keeps the touch.

**Entrances:** `Modifier.pvotReveal(index)` fades and rises an item into place, delayed by
`index × StaggerStepMillis` up to `MaxStaggeredItems`, so long lists never wait.

```kotlin
PvotScreen {
    itemsIndexed(entries) { index, entry ->
        FeedCard(entry, Modifier.pvotReveal(index))
    }
}
```

**Glass:** `Modifier.pvotGlass(backdrop)` draws an element as clear glass, like a drop of water:
what lies behind it shows through frosted, and a rim along the edge bends it in from just
outside, with a slight red and blue split, a mirrored copy of what lies outside the edge and a
soft light in place of a border. `Modifier.pvotGlassRim()` adds a fine rim of light that turns
as the phone tilts and settles back once it is held still.

Only content marked with `Modifier.pvotGlassBackdrop` shows through, and it should include an opaque
background (put `.background(...)` after `.pvotGlassBackdrop(...)` in the chain), or the glass lets the
sharp content behind it show through, so mark the content behind
the glass and draw the glass over it, not inside it:

```kotlin
val backdrop = rememberPvotGlassBackdrop()
Box {
    LazyColumn(Modifier.pvotGlassBackdrop(backdrop)) { /* … */ }
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .height(46.dp)
            .fillMaxWidth()
            .pvotGlass(backdrop)
            .pvotGlassRim()
    )
}
```

| Android | What the glass shows |
|---|---|
| 12+ | the frost and the smoked glass |
| 11 and older | the tint alone (solid) |

**How much glass:** `LocalPvotGlassIntensity` (0 to 1, default 1) is read by every glass in the tree,
including `PvotNavBar`, `PvotTopBar`, `PvotGlassCard` and `PvotGlassIconButton`. It has three stops:

| Stop | Value | Look |
|---|---|---|
| `SolidIntensity` | 0 | An opaque surface, no blur, costs nothing |
| `FrostedIntensity` | 0.1 | A light frost: a 12dp blur under a surface-colored tint |
| `GlassIntensity` | 1 | Smoked glass: a soft `GlassBlur` (16dp) under the ground's own color at `GlassTintAlpha` (0.55), the color behind lifted by `GlassSaturation` (1.35), and a hairline rim |

No stop refracts. Bending the whole edge of a bar or card reads as a gimmick on Android, so surfaces
are smoked glass, as the best apps draw their bars; the lens is kept only for a thumb or selection
lifted under the finger. A glass with its own tint (`Regular` or `Thick`, carrying text) keeps that
tint at every stop. For a style of your own, `PvotGlassDefaults.style(intensity, base)` returns
`base` at that intensity, and `pvotGlassRim(alpha = intensity)` fades the rim.

Let the user choose, and let the device cap it: persist a `Float`, offer Solid / Frosted / Glass
(or a slider up to `PvotGlassDefaults.maxIntensity()`), and wrap the root in
`ProvidePvotGlassIntensity(preference)`. It provides `PvotGlassIntensity.effective(preference)`:
solid while battery saver is on or the device cannot blur, observed live, else the preference held
to the device. Apps should keep glass to a few floating surfaces (bars, sheets); at 0 the catalog
turns its cards back into plain cards.

`PvotGlassStyle` holds every value of the effect, tuned for a glass 46dp across and scaled with
the glass's shorter side; `PvotGlassDefaults` holds the tint, the rim's width,
`CapsuleRadius`, and the press and shadow values of the glass components. The glass can't show
other windows or the wallpaper. The knobs that matter most, as on the catalog's Glass playground
page: **bend** (`strength`, with `band`: how far the rim pulls what lies just inside it out to the edge),
**dispersion** (`aberration`: how far red and blue split there), **frost** (`blur`), **rim**
(`glow`, with `darkGlow`), **dome** (how far the middle swells what is under it, for a lens) and
**saturation** (how much more vivid what shows through is, 1.5 by default, as iOS draws it). On a
light theme `style(intensity)` swaps the faint default tint for `LightThemeFillColor` and lifts
the rim's light by `LightThemeGlowGain`, since both vanish against a light background.
`LensStyle` and `LabelLensStyle` are the looks of a lifted thumb and of a lifted selection over
labels; `lensStyle(lift)` scales them in with the lift.

**Materials:** `PvotGlassMaterial` says how much a glass hides what is behind it. Pick it by what
sits on the glass, not by taste: text is readable only on `Regular` (a surface tint at about half
strength, a deeper blur: bars, search fields, titled cards) or `Thick` (a nearly opaque tint, the
deepest blur: sheets and dialogs with body text); `Clear` (the faint haze, today's look) is for
controls that carry an icon alone, and for controls over a photo the screen already dims.
`PvotGlassDefaults.style(intensity, material)` is `style(intensity, base)` with the material's
tint, `PvotGlassDefaults.materialFill(material, colorScheme)`; the tint stays at every intensity.
With the tint, `onSurface` text on `Thick` keeps at least 4.5:1 and on `Regular` 3:1 over any blob
of the live background, which a unit test holds the palette to; over a photo, the photo
background's scrim is the guard.

**Budget:** glass costs with its area and with every frame of whatever moves behind it, and each
frame of the backdrop re-records every glass over it. Keep to two glass surfaces on a screen (a
bar and a sheet, a bar and a floating control), never put glass under body text or in list rows,
and keep what moves behind glass to what the user scrolls. `Modifier.pvotGlassSurface` is the recipe every glass control
is built from (press swell, shadow, hairline edge, glass, clip, rim, click); use it, or
`PvotGlassSurface`, for a control of your own rather than composing the pieces.

**Backgrounds:** the design is glass over the near-neutral ground, lit by `PvotGlowBackground`: a
soft light in the accent and its partner at the top of the screen, gone well before the middle.
The top bar and the first cards frost it into a gentle wash of colour; the rest of the screen sits
on calm ground, and the bars refract the content that scrolls under them. The glow is the only
place the background carries colour. A full-screen moving gradient behind glass was the old
catalog look and is not the design. `PvotPhotoBackground` draws
a photo blurred and dimmed, for a screen about that photo, such as a call; blur it once with
`preparePvotPhotoBackground` off the main thread and pass the result, so the backdrop never blurs
again. `PvotLiveBackground` and `PvotGradientBackground` stay for the catalog's old UI and demos;
a screen does not use them.

**Scaffold:** `PvotScreenScaffold` wires it all: the background and the content inside one
backdrop, with the opaque background first, and the top bar, bottom bar, floating action,
snackbar host and overlays over it, each getting the backdrop through `LocalPvotGlassBackdrop`
(which `PvotNavBar`, `PvotTopBar`, `PvotGlassCard`, `PvotGlassIconButton` and `PvotGlassSurface`
read by default). Its content receives the padding that clears the top bar; `PvotScreen` clears
the nav bar on its own. Inside the content the local is null, since glass inside its own backdrop
shows only its fill; glass that belongs with the content goes in the `overlay` slot.

```kotlin
PvotScreenScaffold(
    topBar = { PvotTopBar(title, compact = compact) },
    bottomBar = { PvotNavBar(selected, onSelect, tabs) },
) { padding ->
    PvotScreen(contentPadding = PvotScreenDefaults.contentPadding(top = padding.calculateTopPadding())) { … }
}
```

Glass belongs to the layer that floats over the content: the nav bar, buttons and cards over a
screen that scrolls under them. Mark the whole screen as the backdrop and pass it to
`PvotNavBar`, so the content shows through the bar, blurred and smoked, as it scrolls by:

```kotlin
val backdrop = rememberPvotGlassBackdrop()
Scaffold(bottomBar = { PvotNavBar(selectedTab, onTabClick, tabs, backdrop = backdrop) }) {
    Screen(Modifier.fillMaxSize().pvotGlassBackdrop(backdrop))
}
```

## 6. Components

| Component | Package | What it is |
|---|---|---|
| `PvotCard` | `components` | Rounded, translucent surface; pass `onClick` to make it a button with press feedback |
| `PvotGlassCard` | `components` | Card of glass over a backdrop, with a tilt-following rim; pass `onClick` to make it a button |
| `PvotGlassIconButton` | `components` | Round glass button for an icon floating over a backdrop |
| `PvotGlassSurface`, `Modifier.pvotGlassSurface` | `components` | The recipe every glass control is built from: press swell, shadow, hairline edge, glass, clip, rim and click; for a glass control of your own |
| `PvotScreenScaffold` | `components` | The frame of a glass screen: background and content inside one backdrop, bars, floating action, snackbars and overlays over it, each glass over that backdrop by default |
| `PvotGlowBackground` | `components.background` | The screen background: the accent and its partner as a soft light at the top, fading to the ground before the middle, breathing once every 14s; `PvotScreenScaffold` draws it by default; still when animations are off |
| `PvotLiveBackground` | `components.background` | A slow drift of soft color: the catalog's old UI and demos, not a screen background; still when animations are off |
| `PvotGradientBackground` | `components.background` | The still version of it, for the same demos |
| `PvotPhotoBackground` | `components.background` | A photo blurred once with `preparePvotPhotoBackground` and dimmed, as the background of a screen about it |
| `PvotScreen` | `components` | `LazyColumn` with screen padding that clears the floating nav bar |
| `PvotSkeleton` | `components` | Shimmering placeholder shown while content loads |
| `PvotDialog` | `components` | Centered dialog that eases in and out over its own scrim; icon, title (optional), message, optional content and stacked `PvotDialogAction` buttons. Driven by `visible` |
| `PvotDialogContent` | `components` | The card of a `PvotDialog` alone, without window, scrim or animation, for a dialog whose window comes from elsewhere, such as an `android.app.Dialog` that keeps platform window flags |
| `PvotBottomSheet` | `components` | Modal sheet with a slim handle, optional title and scrolling content; `PvotSheetItem` rows. Driven by `visible` |
| `PvotChoiceSheet` | `components` | A `PvotBottomSheet` for picking one of a list of values, such as a setting's: the current one checked and scrolled into view |
| `PvotSubScreen` | `components` | A screen below the tabs, such as settings: `PvotTopBar` with back and a large title that folds on scroll, over a `PvotScreen` list that clears the system navigation bar |
| `PvotTextField` | `components.textfield` | Soft filled field: floating label, focus ring, validation shake, animated supporting text, counter, icons, multiline |
| `PvotSlider` | `components.slider` | Minimal slider: slim track, round thumb that lifts into a lens under the finger, tap to jump, optional snapping steps |
| `PvotRangeSlider` | `components.slider` | Two-thumb version of `PvotSlider` for choosing a span |
| `PvotClockPicker` | `components.picker` | Wheel picker for a `LocalTime` (hours, minutes) |
| `PvotTimePickerDialog` | `components.picker` | A `PvotClockPicker` in a `PvotDialog` with OK and Cancel |
| `PvotDurationPicker` | `components.picker` | Wheel picker for a `Duration` under 24h (hours, minutes, seconds) |
| `PvotNavBar` | `navigation` | Floating glass capsule of icons, as wide as its tabs (68dp each); the selected tab sits on a soft accent pill (`highlightColor`) that glides between tabs on critically damped springs, and its icon cross-fades to the filled twin (`PvotTabItem.expandedIconRes`) in the accent as the pill passes. **Hold and scrub:** rest 260ms or start sliding and the pill lifts into a lighter, rim-lit lens that follows the finger with a tick per tab; let go to select. **Compact:** `rememberPvotCompactNavState(resetKey)` turns it compact after 24dp of scrolling toward the end (back after 24dp up, at the top, or on a new tab); it eases 64 to 52dp tall, tabs 68 to 52dp, icons to 90%, inside the full bar's slot so content never shifts. Takes a list of `PvotTabItem`, or a slot of `PvotNavBarItem` for the older pill items |
| `PvotNavBarItem` | `navigation` | One item for the slot overload of `PvotNavBar` |
| `PvotTopBar` | `navigation` | Back button, title and actions; the large title folds into the bar when `compact`, driven by `rememberPvotTopBarCompact(listState)`; over a `backdrop` the compact bar is glass. `PvotTopBarAction` for its icon buttons |
| `PvotButton` | `components.button` | Pill button in four `PvotButtonStyle`s: `Filled`, `Tonal`, `Text`, `Destructive`; optional icon |
| `PvotFab` | `components.button` | Floating action button; with `text` it is a pill whose label folds away when `expanded` is false |
| `PvotListRow` | `components.list` | Leading slot (avatar, `PvotLetterTile`, icon), title, supporting text, trailing slot; optional `onClick`, `onLongClick` and `selected`. A slot overload takes rich title and supporting text |
| `PvotLetterTile` | `components.list` | Round tile with a name's first letter, colored by a stable key; a person icon when there is no letter |
| `PvotAvatar` | `components.list` | A person's photo from any `Painter`, or their `PvotLetterTile`; sizes from a list row to the call screen, an optional state-color ring and a badge slot. Decorative unless described |
| `PvotAvatarStack` | `components.list` | People as overlapping `PvotAvatar`s, then "+n"; ringed in the color behind it and read out as one label |
| `PvotDateHeader` | `components.calendar` | A date as a screen's hero: the day large, month and year over the weekday, an optional second line such as another calendar's date |
| `PvotDayStrip` | `components.calendar` | Days as tall pills to pick from: selected filled, today outlined, a dot on busy days, swipe for the next days |
| `PvotEventCard` | `components.calendar` | An event on a `PvotCard`: accent bar in the event's color, title, time, guests as a `PvotAvatarStack`, an action slot such as Join |
| `PvotShutterButton` | `components.camera` | A shutter on glass: disc for `Photo`/`Video`, stop square for `Recording`; optional hold (slide right to lock) and slide-left gestures |
| `PvotZoomSelector` | `components.camera` | Lens or zoom stops as glass circles, the selected one larger with the live zoom; hold or drag to adjust, with `PvotZoomDial` for the value on a log ruler |
| `PvotModeSelector` | `components.camera` | Capture modes as labels with a glass pill that slides to the selected one |
| `PvotControlPanel` | `components.camera` | A glass grid of `PvotControlTile`s (icon in a circle, label, badge, lit when active) |
| `PvotAdjustmentSheet` | `components.camera` | A glass sheet for one setting with a title and close button, holding a `PvotRuler` or `PvotChoiceRow` |
| `PvotGlassChip` | `components.camera` | A small glass label or button over a preview: format, recording timer, status |
| `PvotSwipeRow` | `components.list` | Slides sideways to reveal a start and an end `PvotSwipeAction`; removing actions slide the row off for Undo, others spring back. With `endButtons` it stands open on round buttons instead, one row at a time. Offered to TalkBack as actions |
| `PvotFastScroller` | `components.list` | Over the end edge of a long list or grid of `PvotFastScrollSection`s: a thumb while scrolling, and a drag along the edge jumps by section with a label bubble and a haptic tick. Hidden when the list fits and from TalkBack |
| `PvotSwitch` | `components` | A pill track and a round thumb; tap to toggle, or hold the thumb, which lifts into a lens, and slide it |
| `PvotMenu` | `components` | A round button whose menu grows out of it; tap an item, or press the button and slide onto one to pick it; `PvotMenuItem`, `PvotMenuSeparator` |
| `PvotSwitchRow` | `components.list` | Settings row with a `PvotSwitch`; the whole row toggles |
| `PvotPreferenceRow` | `components.list` | Settings row with a summary, the current value and a chevron |
| `PvotCallButton` | `components.call` | Call control: round button with its label under it as one target; with `checked` a toggle that morphs to a primary rounded square, reads as a switch and ticks a haptic; a `badge` dot for more choices |
| `PvotCallActionButton` | `components.call` | Answer, decline or end: solid success or error color, never glass; a circle, or a pill with `EndWidth` |
| `PvotKeypad` | `components.keypad` | Twelve round keys reporting down and up (tones while held), with keyboard haptics, long presses and TalkBack labels such as "2, ABC" |
| `PvotKeypadDisplay` | `components.keypad` | The number above a keypad with a backspace that clears when held; a slot for an app's own text field |
| `PvotCapsule` | `components` | A pill grouping a row of floating controls; glass over a backdrop, solid otherwise. The container of the dock and of a call's controls |
| `PvotTabRow` | `components` | Text tabs with an underline that slides to the selected tab, sharing the width or scrolling; for switching what a list shows |
| `PvotIconButton` | `components.button` | A round icon button, tonal, filled or plain, at 36, 48 or 56dp; a toggle with `checked` reads as a switch and ticks its haptic |
| `PvotListGroup` | `components.list` | Rows on one card with inset hairlines between them, under a title; rows in a group use `PvotRowIconStyle.Plain` and `PvotRowChevron.Arrow` |
| `PvotLinearProgress` | `components.progress` | A thin rounded progress bar, read at draw time; with `onSeek` it takes taps and drags and TalkBack can set it |
| `PvotProgressRing` | `components.progress` | A round progress ring with content in its middle, such as a stopwatch's time; read at draw time, and a change of `color` animates |
| `PvotTwoPane` | `adaptive` | Two panes side by side, meeting at the hinge of a book-folded device; show it when `rememberPvotWindowLayout().twoPane` |
| `PvotTabletopSplit` | `adaptive` | Content above the hinge of a half-folded device and controls below; show it when `.tabletop` |
| `PvotCenteredContent` | `adaptive` | A single column capped at `PvotAdaptiveDefaults.ContentMaxWidth` and centred, so it doesn't stretch across a tablet |
| `PvotProportionBar` | `components.progress` | A bar of shares whose parts are tonal steps of one hue (`PvotProportionBarDefaults.tonalColors`), with legend dots in the same colors |
| `PvotSlideToAct` | `components` | A puck slid up or down to act, flung or past a distance, springing back otherwise; haptics at the threshold, the target's color past halfway, each target a TalkBack action. `PvotSlideToActDefaults.decide` is the pure decision |
| `PvotSegmentedControl` | `components` | Exclusive choices with a pill that slides to the selected one; held, it lifts into a lens and follows the finger |
| `PvotSnackbarHost`, `PvotSnackbar` | `components` | Snackbars of a `SnackbarHostState`, with an action such as Undo and an optional close button |
| `PvotLoadingContent` | `core-ui` | Indeterminate progress indicator for `UiState.Loading` |
| `PvotErrorContent` | `core-ui` | Title, message and retry button for `UiState.Error` |
| `PvotEmptyContent` | `core-ui` | Message shown when there is nothing to list, with an optional icon and action |
| `PvotSectionHeader` | `core-ui` | Title above a group of items |

**Colors and sizes.** Each component takes a `colors` (and the nav bar a `sizes`) parameter whose
default comes from its `*Defaults` object:

| | Default | Overriding |
|---|---|---|
| Nav bar colors | `PvotNavBarDefaults.themeColors()`: derived from the color scheme | `PvotNavBarDefaults.colors(...)`, `PvotNavBarDefaults.colors(colorScheme)` |
| Nav bar sizes | `LocalPvotNavBarSizes.current` | `PvotNavBarSizes(...)`; provide `LocalPvotNavBarSizes` so `PvotScreen` clears the same height |
| Text field colors | `PvotTextFieldDefaults.themeColors()`, derived from the color scheme | `PvotTextFieldDefaults.colors(colorScheme, ...)` |
| Slider colors | `PvotSliderDefaults.themeColors()`, derived from the color scheme | `PvotSliderDefaults.colors(colorScheme, ...)` |
| Picker colors | `PvotPickerDefaults.themeColors()`, derived from the color scheme | `PvotPickerDefaults.colors(...)`, `PvotPickerDefaults.colors(colorScheme)` |
| Card | `PvotCardDefaults.shape`, `.colors()`, `.elevation()` | parameters of `PvotCard` |
| Glass card | `PvotGlassCardDefaults.CornerRadius`, `.ContentPadding`, `PvotGlassDefaults.Style` | parameters of `PvotGlassCard` |
| Glass materials | `PvotGlassDefaults.ClearStyle`, `.RegularStyle`, `.ThickStyle`; `.materialStyle(material)` (tinted, for a glass component's `style`); `.style(intensity, material)` | a `PvotGlassStyle` of your own as `base` |
| Lenses | `PvotGlassDefaults.LensStyle`, `.LabelLensStyle`, `.lensStyle(lift, base)` | `base` |
| Glass press | `PvotGlassDefaults.PressGrow`, `.PressStretch`, `.PressFollow`, `.PressHighlightColor`, `.PressSpring`, `.ReleaseSpring` | parameters of `Modifier.pvotGlassPress` |
| Switch colors | `PvotSwitchDefaults.themeColors()` | `PvotSwitchDefaults.colors(colorScheme, ...)` |
| Menu colors | `PvotMenuDefaults.themeColors()` | `PvotMenuDefaults.colors(colorScheme, ...)` |
| Backgrounds | `PvotBackgroundDefaults.colors()`, `.motion()`, `.PhotoScrimAlpha`, `.PhotoBlurRadius` | parameters of each background |
| Scaffold | `PvotScreenScaffoldDefaults.FloatingActionMargin` | slots of `PvotScreenScaffold` |
| Skeleton | `PvotSkeletonDefaults.Shape`, `.baseColor`, `.highlightColor` | parameters of `PvotSkeleton` |
| Screen | `PvotScreenDefaults.contentPadding()`, `.VerticalArrangement` | parameters of `PvotScreen` |
| Button colors | `PvotButtonDefaults.themeColors(style)` | `PvotButtonDefaults.colors(colorScheme, style)`, or a `PvotButtonColors` |
| FAB colors | `PvotFabDefaults.themeColors()` | `PvotFabDefaults.colors(colorScheme, ...)` |
| Top bar colors | `PvotTopBarDefaults.themeColors()`, or `.glassColors()` over a backdrop; `.windowInsets` (status bar); `.Material` | `PvotTopBarDefaults.colors(colorScheme, ...)` |
| Row colors (list, switch, preference) | `PvotListRowDefaults.themeColors()` | `PvotListRowDefaults.colors(colorScheme, ...)`; switch: `PvotSettingsRowDefaults.switchColors()` |
| Avatar | `PvotAvatarDefaults.Small` to `.Hero`, `.RingWidth` | parameters of `PvotAvatar` |
| Day strip | `PvotDayStripDefaults.themeColors()`, `.DayHeight` | `PvotDayStripDefaults.colors(colorScheme)` or a `PvotDayStripColors` |
| Event card | `PvotEventCardDefaults.containerColor()`, `.AccentWidth` | `containerColor` of `PvotEventCard` |
| Camera controls | `PvotCameraGlassDefaults.Style`, `.PanelStyle`; `PvotShutterButtonDefaults.colors()`, `PvotZoomSelectorDefaults.colors()`, `PvotModeSelectorDefaults.colors()`, `PvotControlPanelDefaults.tileColors()`, `PvotAdjustmentSheetDefaults.colors()` | a `style`, or the component's `*Colors` |
| Call buttons | `PvotCallButtonDefaults.colors()` (tonal), `.glassColors()`; `PvotCallActionButtonDefaults.colors(action)` | a `PvotCallButtonColors` or `PvotCallActionButtonColors` |
| Keypad | `PvotKeypadDefaults.keys()`, `.KeySize`; `PvotKeypadDisplayDefaults` | `keys(digits, zeroLongPressLabel, oneLongPressLabel)` or a list of `PvotKeypadKey` |
| Tab row | `PvotTabRowDefaults.TabHeight`, `.IndicatorHeight`, `.colors()` | colors, `scrollable` |
| Icon button | `PvotIconButtonDefaults.Size`, `.LargeSize`, `.SmallSize`, `.tonalColors()`, `.filledColors()`, `.plainColors()` | size, colors |
| List group | `PvotListGroupDefaults.DividerInset`, `.colors()` | `dividerInset`, colors |
| Progress | `PvotLinearProgressDefaults.Height`, `.colors()`; `PvotProportionBarDefaults.Height`, `.tonalColors(base, track)`; `PvotProgressRingDefaults.StrokeFraction`, `.color()` | colors |
| Adaptive | `PvotAdaptiveDefaults.MediumWidth`, `.ExpandedWidth`, `.MediumHeight`, `.ExpandedHeight`, `.ContentMaxWidth`, `.PaneGap`, `.FirstPaneWeight` | `firstWeight`, `gap`, `maxWidth` |
| Keypad keys | `PvotKeypadDefaults.flatColors()`, `.filledColors()` | colors |
| Slide to act | `PvotSlideToActDefaults.UpDistance`, `.DownDistance`, `.FlingVelocity`, `.PuckSize` | a `PvotSlideTarget` per end |
| Letter tile | `PvotLetterTileDefaults.themePalette()`, the container roles | `PvotLetterTileDefaults.palette(colorScheme)` or a list of `PvotLetterTileColors` |
| Swipe actions | `PvotSwipeRowDefaults.action(...)` (primary), `.destructiveAction(...)` (error, removes the row) | their color parameters, or `PvotSwipeAction(...)` |
| Segmented control colors | `PvotSegmentedControlDefaults.themeColors()` | `PvotSegmentedControlDefaults.colors(colorScheme, ...)` |
| Snackbar colors | `PvotSnackbarDefaults.themeColors()`, the inverse roles | `PvotSnackbarDefaults.colors(colorScheme, ...)` |

**Loading states.** Model a screen's content as `UiState<T>` and show the matching component:

```kotlin
when (val state = uiState) {
    UiState.Loading -> PvotLoadingContent()
    is UiState.Error -> PvotErrorContent(title, state.message, onRetry = { retryKey++ })
    is UiState.Success -> Content(state.data)
}
```

`UiState.Error` keeps the `cause`, so callers can tell a network error from a parse error without
matching on the message.

## 7. Rules for library code

**API**
- Explicit API mode is on: every public declaration states `public` and its type.
- Every public declaration has KDoc that says what it is for.
- The public API is recorded in `design-system/api/design-system.api` and `core-ui/api/core-ui.api`.
  `./gradlew build` and CI fail when it changes without `./gradlew apiDump`; commit the `.api`
  diff with the change.
- Semantic versioning. Before 1.0.0, a minor version may break the API; list every break in the
  changelog.
- Library resources start with `pvot_` (lint enforces it).

**Design**
- Use the tokens: `MaterialTheme.colorScheme`, `PvotShapes`, `PvotSpacing`, `PvotMotion`,
  `PvotDurations`, `PvotGlassStyle`. A value used by one component only belongs in that component's `*Defaults`.
- Component colors and sizes go through a `*Colors`/`*Sizes` class and a `*Defaults` object, and
  the component takes them as parameters. The theme never holds component configuration.
- Respect the package layers; `theme` imports nothing from the library.

**Build**
- Module setup lives in `build-logic`: `pvot.android.library`, `pvot.android.application`,
  `pvot.android.compose`, `pvot.android.api`. Modules declare only their namespace, publishing
  and dependencies.
- A new AndroidX dependency in a library also goes into its `Android.bp`.

## 8. Adding a component

1. The composable, in the package of its layer, with KDoc and a `*Defaults` object for its values.
2. A catalog page: add a page composable under `catalog/.../hub/` and list it in `CatalogEntries.kt`.
3. A row in the components table above.
4. An entry in `CHANGELOG.md` under the unreleased version.
5. `./gradlew apiDump`, then `./gradlew build`.
6. Look at it on a phone: `./gradlew :catalog:installDebug`.

## 9. XML and View-based apps

`design-system-views` (`com.prauga.pvot:design-system-views`) carries the same tokens as the
Compose library into XML resources, on top of Material Components for Android. It has no Compose
dependency, so an app with XML layouts adopts the look first and moves to Compose screen by screen.

```toml
pvot-design-system-views = { group = "com.prauga.pvot", name = "design-system-views", version.ref = "pvot" }
```

**Theme.** Parent the app's theme on `PvotTheme`, which follows the system's dark mode, or pick
`PvotTheme.Light` / `PvotTheme.Dark` when the app chooses itself; dialog activities use
`PvotTheme.Dialog` and its `.Light.Dialog` / `.Dark.Dialog` forms. Every Material Components widget
then takes the palette, shapes and type with no layout change. The themes are Material 3, so
`?attr/colorPrimary`, `?attr/colorSurface`, `?android:textColorPrimary` and the other role
attributes resolve to the Pvot palette; `android:textColorTertiary` is set too, since Material 3
leaves it alone. System bars are transparent with light or dark icons, as `PvotBaseActivity`
does for Compose; call `enableEdgeToEdge()` in the activity.

```xml
<style name="AppTheme" parent="PvotTheme" />
```

For dynamic color parity with `PvotAppTheme(dynamicColor = true)`, call
`DynamicColors.applyToActivitiesIfAvailable(application)` or wrap a context with
`DynamicColors.wrapContextIfAvailable`; the overlay sits on top of `PvotTheme`.

**Tokens in XML.** Generated from the Kotlin tokens, so the two never drift:

| Kotlin | XML |
|---|---|
| `PvotPrimaryLight`, `PvotOnSurfaceDark`, ... | `@color/pvot_primary_light`, `@color/pvot_on_surface_dark`, ... (55 colors) |
| `PvotShapes.Small` / `Card` / `Selection` | `@dimen/pvot_corner_small` / `pvot_corner_card` / `pvot_corner_selection`; `PvotShapeAppearance.Small` / `.Card` / `.Selection` / `.Overlay` (18dp) / `.Pill` |
| `PvotSpacing.XS` ... `L` | `@dimen/pvot_spacing_xs` ... `pvot_spacing_l`; `pvot_spacing_section` (28dp), `pvot_touch_target` (48dp) |
| `PvotDurations.Short` / `Medium` / `Long` | `@integer/pvot_duration_short` / `_medium` / `_long` |
| `PvotMotion.Settle` | `@interpolator/pvot_settle` |
| `PvotTypography.bodyLarge` | `PvotTextAppearance.BodyLarge`, set as `textAppearanceBodyLarge` |
| `PvotCardDefaults` | `PvotWidget.CardView`, set as `materialCardViewStyle` (16dp, surface variant at half alpha, no stroke or shadow) |
| `PvotFabDefaults` | `PvotWidget.FloatingActionButton` / `.ExtendedFloatingActionButton`, set as `floatingActionButtonStyle` / `extendedFloatingActionButtonStyle` (pill, primary, 6dp shadow) |
| `PvotDialogDefaults`, `PvotDialogAction` | `PvotThemeOverlay.Dialog.Alert` / `.MaterialAlertDialog`, set as `alertDialogTheme` / `materialAlertDialogTheme`, and on `PvotTheme.Dialog` itself: surface variant, 18dp corners, 48dp pill actions (positive filled primary, negative and neutral `onSurface` at 8%) |
| (no Compose menu yet) | `pvot_popup_background`, set as `popupMenuBackground` for popup and overflow menus (surface variant, 12dp corners) |

The theme also maps the Material 3 shape scale to the Pvot corners (extra small and small 12dp,
medium 16dp, large 14dp, extra large 18dp), sets `toolbarStyle` to the surface toolbar and turns
off app bar lift-on-scroll, so nothing casts a shadow.

**Keeping the tokens in step.** `design-system-views/src/main/res/values/pvot_tokens.xml` is
written by `./gradlew tokensDump` from `theme/Color.kt`, `Shape.kt`, `Spacing.kt` and
`motion/PvotDurations.kt`; `tokensCheck` runs in `check` and in CI and fails when the file is
stale. After changing a token in Kotlin, run `tokensDump` and commit the result; never edit the
file by hand. The hand-written files (`pvot_themes.xml`, `pvot_styles.xml`, `pvot_dimens.xml`,
the color state lists and the interpolator) hold what has no Kotlin counterpart.

**What it does not do.** Pvot components (`PvotNavBar`, `PvotCard`, pickers, sliders, glass) exist
only in Compose; host them in a `ComposeView` under `PvotAppTheme` when a View screen needs one.
Style names start with `Pvot` because lint's `ResourceName` check accepts the camel-case form of the
`pvot_` prefix for styles.
