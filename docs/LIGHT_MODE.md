<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# Light mode (not built)

Pvot is dark only. This page records what a light arrangement would need, so that if one is ever
wanted the decisions below do not have to be made again. Nothing here ships today.

## What exists today

- `pvotColorScheme(accent)` builds a dark `ColorScheme` from a `PvotAccent`. A light version would
  be a second function, `pvotLightColorScheme(accent)`, chosen by a `darkTheme` parameter on
  `PvotAppTheme` (removed in the dark-only release; add it back defaulting to `true` so no app
  changes look by surprise).
- The glass already has light-theme hooks that never fire on a dark scheme:
  `PvotGlassDefaults.LightThemeFillColor` (white at 60 percent) and `LightThemeGlowGain` (1.6), chosen
  when `colorScheme.background.luminance() > 0.5`. Keep them; they are the light glass.
- `design-system-views` still has `PvotTheme.Light` and `PvotTheme.Light.Dialog` styles, but the
  generated tokens fill only the dark ones, so the light styles fall back to Material's own light
  colors. `PvotTheme` itself now points at `PvotTheme.Dark` in every configuration.

## How to derive the light palette

Keep the structure of the dark one: a near-neutral ground with a faint tint of the accent, and colour
only in a few places.

| Role | Dark | Light |
|---|---|---|
| background / surface | `#0D0D0E` + 3.5% accent | `#FAFAF8` + 2% accent |
| surfaceContainerLow ... Highest | `#131315` ... `#27272A` + 4.5% | `#F4F4F2` ... `#E2E2E0` + 3% |
| onSurface | `#F4F4F2` | `#1B1B1D` + 6% accent |
| onSurfaceVariant | `#ABABB0` | `#5E5E66` + 8% accent |
| outline / outlineVariant | `#76767C` / `#38383B` | `#8A8A90` / `#D6D6D4` |
| primary | accent `main` | `main` darkened in OKLCH until it reaches 4.5:1 on the background (lightness about 45 to 55%) |
| onPrimary | `onMain` (dark) | white |
| primaryContainer | 24% `main` over surface | 18% `main` over white |
| onPrimaryContainer | `soft` | `main` at lightness about 30% |
| secondary | `partner` | `partner` darkened the same way as primary |

Rules:

- **Darken, do not reuse.** The ten accents are tuned for a dark ground (lightness 65 to 85%). On a
  light ground most fail 3:1. Derive a light `main` per accent by lowering OKLCH lightness while
  keeping hue and most chroma, then check it with the same pairs `PvotAccentTest` checks.
- **Pastel text darkens.** Any `soft` tone used as text must fall to lightness 45% or below.
- **Glow.** `PvotGlowBackground` should drop its alphas to about half (`PrimaryAlpha` 0.18,
  `SecondaryAlpha` 0.12): a saturated light on white reads as a stain, not a glow.
- **Glass.** Use the existing light fill and glow gain; check text on glass against the brightest
  content that can scroll under it.
- **Extended roles.** Success and warning need their own light set (the pre-redesign values were
  success `#137A3F`, warning `#8A5A00`, with containers `#B9F0C8` and `#FFDEA6`).
- **Views.** Add `Light` literals next to the `Dark` ones in `theme/Color.kt`; `tokensDump` picks up
  both and fills `PvotTheme.Base.Light`, then point `PvotTheme` back at `PvotTheme.Light` with a
  `values-night` override.

## Checklist before shipping it

- [ ] `pvotLightColorScheme` for every preset, with `PvotAccentTest` run against both arrangements.
- [ ] `darkTheme` restored on `PvotAppTheme`, defaulting to `true`.
- [ ] Glow alphas and glass checked on a device in both arrangements.
- [ ] Catalog Color page shows both arrangements.
- [ ] XML tokens and `PvotTheme.Light` regenerated.
