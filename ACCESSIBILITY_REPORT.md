# Accessibility Report — Vedic

**Current Status:** Phase 1 Design Specification (Verification via TalkBack, Accessibility Scanner, and 200% font-scale screenshot tests scheduled for Phases 4, 6, 8, and 11.)

## 1. Accessibility Requirements & Design Commitments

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
