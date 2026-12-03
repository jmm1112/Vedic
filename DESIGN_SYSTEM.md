# Design System Specification — Vedic

**Identity:** Serene, editorial ancient-wisdom clarity paired with modern native tactile craft. Avoid cluttered legacy religious borders, loud gradients, and low-contrast overlays.

## 1. Visual Inspiration Synthesis (Aligned with Reference Concept)

- **Reader Surfaces:** Warm archival parchment / editorial serif + crisp Indic scripts (`Noto Serif Devanagari`, `Noto Serif Oriya`, `Noto Sans Devanagari`, `Noto Sans Oriya`), framed sacred verse card (`16dp-24dp` corners), inline action row (`Listen`, `Highlight`, `Note`, `Ask AI`), expandable `Word by Word`, clear language headers (`English`, `ଓଡ଼ିଆ ଅନୁବାଦ`, `हिन्दी अनुवाद`), and grounded `Simple Explanation` + `Real-Life Example` inset cards.
- **Vedic AI Research UI:** Clean conversation flow with distinct user prompt pill, structured cited answer card with clickable `SOURCES` verse cards, and bottom floating pill composer.
- **Vedic Notes PKM UI:** Ambient dark/tonal card depth, AI TL;DR callout banner, interactive tag chips, horizontal `Linked` & `Related` verse/note cards, and floating action pill dock.
- **Liquid Glass & Home Dashboard:** Hero scripture/daily banner, 4-metric compact stats strip, `Today's Verse` spotlight, floating translucent capsule navigation pill (`Home · Library · Search · Notes · AI`), and luminous hairline borders on dark obsidian/plum/indigo surfaces.

## 2. Three Interchangeable Design Styles

| Dimension | Material 3 Expressive (`M3E`) | Liquid Glass (`backdrop`) | Frosted Glass (`haze`) |
| --- | --- | --- | --- |
| Primary Library | `material3:1.5.0` | `io.github.kyant0:backdrop:2.0.1` | `dev.chrisbanes.haze:2.1.0` |
| Navigation Bar | `ShortNavigationBar` / `WideNavigationRail` | Floating capsule `LiquidBottomTabs` | Blurred `Haze` docked/floating bar |
| Surface Stack | Tonal `surfaceContainerLowest..Highest` | Refractive lens + vibrancy + specular border | Multi-layer blur + 1dp subtle hairline border |
| Motion Physics | `MotionScheme.expressive()` / `.standard()` | Damped elastic drag + specular highlight response | Smooth spring fade + subtle elevation shift |
| Fallback Rule | Universal baseline across API 26+ | Auto-fallback to Haze blur (API 31-32) or tinted translucent M3E (<API 31 / low-RAM / Reduced Transparency) | Auto-fallback to translucent tonal card (<API 31 / Reduced Transparency) |

## 3. Color Palettes (12 Presets + Dynamic + Custom)

Every palette defines full light, dark, and AMOLED (`#000000` background, `#0B0B0D` / `#121216` elevated containers, `#1F1F26` hairline dividers) tonal schemes generated via HCT contrast verification (WCAG AA >= 4.5:1 body, >= 3:1 large/UI):
1. **Saffron** (`#C85A17` / warm manuscript parchment `#FBF7F0`) — Default signature theme
2. **Sacred Gold** (`#B07D19`)
3. **Maroon** (`#7B1E2B`)
4. **Lotus Pink** (`#B23A6F`)
5. **Emerald Green** (`#1B6B4F`)
6. **Krishna Blue** (`#1D5C96`)
7. **Himalayan White** (`#475569` slate accent on crisp snow `#FAFAFA`)
8. **Sandalwood** (`#8A5A36` / warm cream `#F7F1E5`)
9. **Royal Indigo** (`#3F3D8F`)
10. **Monochrome** (`#262626` neutral grayscale)
11. **Material You Dynamic** (API 31+ `dynamicLightColorScheme` / `dynamicDarkColorScheme`, fallback to Saffron)
12. **Custom Accent** (User seed color transformed via Material Color Utilities HCT algorithm)

**Reading Surface Presets (Independent of App Theme):** Paper White, Warm Parchment, Sepia Manuscript, Soft Slate Dark, True AMOLED Ink.

## 4. Typography & Indic Script Matrix

- **Latin UI & Body:** Variable Sans (`Roboto Flex` / system Sans) for UI chrome; Editorial Serif (`Newsreader` / `Noto Serif`) for long-form translations and reader titles.
- **Devanagari (Sanskrit / Hindi / Marathi / Awadhi):** Bundled OFL 1.1 variable fonts `NotoSansDevanagari[wdth,wght].ttf` and `NotoSerifDevanagari[wdth,wght].ttf`. Explicitly validated for Vedic accents (`U+0951` Udatta, `U+0952` Anudatta, Vedic extensions `U+1CD0–U+1CFF`), avagraha (`ऽ`), visarga, and conjunct ligatures.
- **Odia (First-Class Language):** Bundled OFL 1.1 variable fonts `NotoSansOriya[wdth,wght].ttf` and `NotoSerifOriya[wght].ttf`. Validated for `Matras`, `Phala` conjuncts, `Chandrabindu`, and zero-clipping line-height (`lineHeight >= fontSize * 1.55` for Indic scripts!).
- **Type Scale:** 15 base M3 styles + 15 `*Emphasized` M3E styles + Reader-specific `sanskritVerseStyle` (configurable 18sp–38sp) and `translationBodyStyle` (configurable 14sp–28sp).

## 5. Shape, Spacing & Motion Tokens

- **8-Size M3E Shape Scale:** `extraSmall` (4dp), `small` (8dp), `medium` (12dp), `large` (16dp), `largeIncreased` (20dp), `extraLarge` (28dp), `extraLargeIncreased` (32dp), `extraExtraLarge` (36dp) + `MaterialShapes` morphing badges.
- **Spacing Grid:** `4dp` base unit (`4, 8, 12, 16, 20, 24, 32, 48dp`); minimum `48dp x 48dp` interactive touch targets enforced via `minimumInteractiveComponentSize()`.
- **Motion:** Controlled by `MotionScheme.expressive()` (or `standard()`) + user `AnimationIntensity` setting (`FULL`, `SUBTLE`, `REDUCED`) honoring Android `ANIMATOR_DURATION_SCALE` / reduced motion.

## 6. Selectable Adaptive Application Icons

Implemented via `<activity-alias>` entries targeting `MainActivity`, keeping one enabled launcher alias at a time via `PackageManager.setComponentEnabledSetting(..., DONT_KILL_APP)` and documenting OEM launcher refresh delays transparently:
1. Minimal Vedic Symbol (Default) · 2. Sacred Manuscript · 3. Lotus Geometry · 4. Om Motif · 5. Premium Gold · 6. Saffron · 7. Maroon · 8. AMOLED · 9. Monochrome · 10. Material You Themed (`<monochrome>` adaptive layer).
