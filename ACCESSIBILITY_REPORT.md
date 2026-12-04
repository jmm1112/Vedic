# Accessibility Report — Vedic

**Current Status:** Phase 11 Automated & Live Accessibility Verification Passing (Robolectric 200% `fontScale`, Roborazzi visual matrix, and API 37 `uiautomator` + visual audit).

## 1. Phase 11 Verification Evidence

- **200% Font-Scaling & Semantics (`AccessibilityAndScalingTest`, 2/2 passed):**
  - `settingsAndSanskritReaderPreserveInteractiveSemanticsAt200PercentFontScale`: verifies `Appearance & Settings`, `"Back"` click action semantics, and `"Material 3 Expressive"` visibility at `fontScale = 2.0f`.
  - `devanagariAndOdiaVerseTextRendersWithoutClippingAt200PercentScale`: verifies multi-line Devanagari (`धर्मक्षेत्रे...`) and Odia script text visibility alongside interactive controls at `fontScale = 2.0f`.
- **Contrast & Theme Regression (`DesignSystemContrastTest` + `:app:verifyRoborazziDebug`):**
  - All 12 `ThemePreset`s and arbitrary custom colors maintain WCAG AA `>= 4.5:1` contrast across Light, Dark, and pure `#000000` AMOLED modes; all 5 Roborazzi theme matrix baselines pass.
- **Live Emulator Hierarchy & Screenshot Audit (`Medium_Phone_API_37.0`, API 37):**
  - Inspected `uiautomator` tree + screenshots (`Home`, `Reader`, `Library`, `Notes`, `AI`, `Settings`) confirming accessible `content-desc` labels (`Back`, `Mark verse complete`, `Share Verse`, `Previous verse`, `Next verse`, `Artwork licence & attribution`), crisp Devanagari rendering, and zero control overlap.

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
