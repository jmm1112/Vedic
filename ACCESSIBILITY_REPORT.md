# Accessibility Report — Vedic

**Current Status:** Phase 13 Automated & Live Accessibility Verification Passing (Robolectric 200% `fontScale`, `432`-combination WCAG AA/AAA matrix contrast verification, `8/8` Roborazzi visual matrix, and API 37 `uiautomator` + visual audit).

## 1. Automated & Live Verification Evidence

- **200% Font-Scaling & Semantics (`AccessibilityAndScalingTest`, 2/2 passed):**
  - `settingsAndSanskritReaderPreserveInteractiveSemanticsAt200PercentFontScale`: verifies `"Settings"`, `"Back"` click action semantics, and `"Design & Navigation"` visibility in the categorized Settings dashboard at `fontScale = 2.0f`.
  - `devanagariAndOdiaVerseTextRendersWithoutClippingAt200PercentScale`: verifies multi-line Devanagari (`धर्मक्षेत्रे...`) and Odia script text visibility alongside interactive controls at `fontScale = 2.0f`.
- **Contrast & Theme Regression (`DesignSystemContrastTest` + `DesignSystemMatrixContrastTest` + `:app:verifyRoborazziDebug`):**
  - Exhaustively verified `432` combinations (`3` Design Engines × `12` `ThemePreset`s × `4` effective Dark/Light/AMOLED modes) plus arbitrary custom seeds maintain WCAG AA `>= 4.5:1` contrast (including `VedicGlassSurfacePalette` composited surface tokens fixing Frosted/Liquid Glass dark-mode legibility); all `8/8` Roborazzi theme matrix baselines pass (`m3e_saffron_light`, `m3e_emerald_dark`, `m3e_amoled_sacred_gold`, `m3e_saffron_modern_pill`, `liquid_glass_royal_indigo_dark`, `liquid_glass_amoled_modern`, `frosted_glass_lotus_light`, `frosted_glass_dark_modern`).
- **Live Emulator Hierarchy & Screenshot Audit (`Medium_Phone_API_37.0`, API 37):**
  - Inspected `uiautomator` trees + screenshots (`Home`, `Settings` dashboard & search, `Design & Navigation`, `App Icon`, `Appearance`, `Reader`, `Library`, `Notes`, `AI`) confirming accessible `>= 48dp` targets (`Settings` gear `[944,85][1070,211]`), accessible `content-desc` labels (`Settings`, `Close search`, `Back`, `Mark verse complete`, `Share Verse`, `Previous verse`, `Next verse`, `Artwork licence & attribution`), full unwrapped palette titles (`"Himalayan White"`), equal 5-tab classic `NavigationBar` spacing, and zero control overlap or contrast failure.

## 2. Accessibility Requirements & Design Commitments

1. **Contrast Across All Palettes & Glass Modes:**
   - Every color role uses paired tokens (`primary` / `onPrimary`, `*Container` / `on*Container`) verified against WCAG AA (`>= 4.5:1` normal text, `>= 3.0:1` large text & icons).
   - Liquid Glass & Frosted Glass bars apply adaptive tinted scrims over light/dark backgrounds and honor **Reduced Transparency** by switching cleanly to opaque tonal surfaces.
2. **Touch Targets & Navigation:**
   - All interactive controls enforce `>= 48dp x 48dp` via `minimumInteractiveComponentSize()`.
   - Floating toolbars (`HorizontalFloatingToolbar`) declare before scrolling content so TalkBack / keyboard focus lands cleanly; collapsed items set `focusProperties { canFocus = expanded }`.
   - Keyboard & D-pad focus indicators visible on tablet/desktop/foldable layouts.
3. **Typography & Indic Screen Reading:**
   - All text scales cleanly with system `fontScale` up to `200%` without overlapping buttons or clipped Odia/Devanagari matras (`lineHeight >= 1.55x`).
   - All interactive icons provide localized `contentDescription`; decorative artwork and icons pass `contentDescription = null`.
   - Connected toggle button groups set explicit `Role.RadioButton` / `Role.Checkbox` semantics.
4. **Motion & Sensory Comfort:**
   - Respect Android `ANIMATOR_DURATION_SCALE` and in-app `Reduced Motion` setting across M3E springs, Liquid Glass lens transitions, and contextual parallax/particle artwork.
   - Eye-comfort & Sepia reading themes reduce glare during extended study.
