# Navigation Architecture — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)  
**Key Files:**
- `core/navigation/src/main/kotlin/com/vedic/app/core/navigation/VedicRoutes.kt`
- `core/navigation/src/main/kotlin/com/vedic/app/core/navigation/VedicNavigator.kt`
- `app/src/main/kotlin/com/vedic/app/ui/VedicAppShell.kt`
- `app/src/main/kotlin/com/vedic/app/MainActivity.kt`

---

## 1. Navigation 3 Per-Tab Back Stacks

Vedic uses **Jetpack Navigation 3** (`androidx.navigation3:navigation3-runtime` & `navigation3-ui`, `1.2.1`) with `rememberSaveableStateHolderNavEntryDecorator` and `rememberViewModelStoreNavEntryDecorator`.

`VedicNavigator` (`@ActivityRetainedScoped`) maintains **5 independent `SnapshotStateList<NavKey>` back stacks**, one per top-level tab:
1. `VedicTopLevelRoute.Home`
2. `VedicTopLevelRoute.Library`
3. `VedicTopLevelRoute.Search`
4. `VedicTopLevelRoute.Notes`
5. `VedicTopLevelRoute.Ai`

### Back & Tab Selection Semantics
- `selectTab(route)`: switches `currentTopLevelRoute`; reselecting the already-active tab pops its stack back to the tab root.
- `navigateTo(destination)`: pushes `destination` onto `activeBackStack` (deduplicating consecutive identical destinations).
- `goBack()`: pops `activeBackStack` if `size > 1`; if at a non-Home tab root, switches back to `VedicTopLevelRoute.Home` ("exit through Home"); returns `false` only at the `Home` root so the system finishes the Activity.
- `openAiWithPassage(passageUrn)`: stores `pendingAiPassageUrn` and switches to `VedicTopLevelRoute.Ai` for contextual scripture-grounded AI prompts.

---

## 2. Route Catalog (`VedicRoutes.kt`)

All routes are `@Serializable` `NavKey` objects/data classes:
- **Top-Level Tabs:** `VedicTopLevelRoute.Home`, `Library`, `Search`, `Notes`, `Ai`
- **Reader & Content:** `ScriptureDetailsRoute(scriptureId)`, `ReaderRoute(scriptureId, passageUrn = null)`
- **Notes & Learning:** `NoteEditorRoute(noteId = null, initialPassageUrn = null)`, `LearningRoute`
- **Settings (Dashboard + 13 Sub-Screens + OSS):**
  `SettingsRoute`, `SettingsAppearanceRoute`, `SettingsDesignNavigationRoute`, `SettingsReadingPreferencesRoute`, `SettingsLanguageScriptRoute`, `SettingsAiRoute`, `SettingsAppIconRoute`, `SettingsNotificationsWidgetsRoute`, `SettingsDownloadsStorageRoute`, `SettingsPrivacySecurityRoute`, `SettingsBackupRestoreRoute`, `SettingsAccessibilityRoute`, `SettingsAboutRoute`, `SettingsLicencesProvenanceRoute`, `OssLicensesRoute`.

---

## 3. Adaptive Navigation Chrome (`VedicAppShell.kt` & `VedicNavigationChrome.kt`)

- Top-level navigation chrome is shown **only** when `activeBackStack.size == 1 && activeBackStack.firstOrNull() is VedicTopLevelRoute`.
- **Compact Width:** Renders `VedicFloatingGlassBottomBar` (switches between `Classic` docked 5-tab M3 `NavigationBar` and `Modern` Liquid Glide floating pill based on `NavigationBarStyle`, independent of `DesignStyle`).
- **Expanded Width (`maxWidth >= 600.dp`):** Renders `VedicFloatingGlassSideRail`.
- **Scroll-to-Hide:** `rememberVedicNavigationScrollState()` connects via `Modifier.nestedScroll(...)` so `Modern` floating pill bars hide smoothly on downward scroll and reveal on upward scroll.

---

## 4. Deep Links (`MainActivity.kt`)

`MainActivity.handleDeepLinkIntent(intent)` reads widget/notification extras (`WidgetNavigationExtras`) and pushes `ReaderRoute(scriptureId, passageUrn)` onto the navigator on cold start.
