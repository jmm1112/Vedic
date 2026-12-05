# Feature: Audio Recitation, Contextual Artwork & Glance Widgets

- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:audio`, `:core:artwork`, `:feature:widgets`

## Key Files & Classes
- `core/audio/.../VedicAudioController.kt`, `VedicMediaSessionService.kt`
- `core/artwork/.../ArtworkCatalog.kt`, `SacredArtworkBanner.kt`
- `feature/widgets/.../VedicGlanceWidgets.kt`, `DailyVerseReminderWorker.kt`, `WidgetCoordinator.kt`, `WidgetNavigationExtras.kt`

## Functionality
- **Media3 Audio & TTS (`:core:audio`):** `VedicMediaSessionService` (`Media3 ExoPlayer`) + Android `TextToSpeech` fallback with speed, repeat, and sleep-timer controls in Reader. UI strictly badges `AUTHENTIC_CHANT` vs `SYNTHETIC_TTS` (`AudioSourceClassification`).
- **Contextual Artwork (`:core:artwork`):** 6 attribution-tracked open-access artworks (Met `CC0` / Wikimedia `PD` & `CC BY-SA 4.0`) + procedural Konark mandala Canvas that automatically pauses under `AnimationIntensity.REDUCED` or background lifecycle.
- **Glance Widgets & Reminders (`:feature:widgets`):** Daily Verse and Reading Streak Jetpack Glance widgets + WorkManager `DailyVerseReminderWorker` that deep-links directly into `ReaderRoute` via `MainActivity`.

## Testing
- Verified by `ArtworkCatalogTest`, `AudioPolicyContractTest`, and `WidgetContractTest`.
