# Navigation Architecture — Vedic

**Last Verified:** 2026-12-06 (`v0.2.0-alpha`)  
**Key Files:**
- `core/navigation/src/main/kotlin/com/vedic/app/core/navigation/VedicRoutes.kt`
- `core/navigation/src/main/kotlin/com/vedic/app/core/navigation/VedicNavigator.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicHeroAndHeaderComponents.kt`
- `app/src/main/kotlin/com/vedic/app/ui/VedicAppShell.kt`
- `app/src/main/kotlin/com/vedic/app/MainActivity.kt`

---

## 1. Navigation 3 Per-Tab Back Stacks

Vedic uses **Jetpack Navigation 3** (`androidx.navigation3:navigation3-runtime` & `navigation3-ui`) with `rememberSaveableStateHolderNavEntryDecorator` and `rememberViewModelStoreNavEntryDecorator`.

`VedicNavigator` (`@ActivityRetainedScoped`) maintains **5 independent `SnapshotStateList<NavKey>` back stacks**, one per top-level tab:
1. `VedicTopLevelRoute.Home`
2. `VedicTopLevelRoute.Library`
3. `VedicTopLevelRoute.Study`
4. `VedicTopLevelRoute.Notes`
5. `VedicTopLevelRoute.Ai`

### Back & Tab Selection Semantics
- `selectTab(route)`: switches `currentTab`; reselecting the already-active tab pops its stack back to the tab root.
- `navigateTo(destination)`: pushes `destination` onto `activeBackStack` (deduplicating consecutive identical destinations); `LearningRoute` selects `VedicTopLevelRoute.Study`.
- `goBack()`: pops `activeBackStack` if `size > 1`; if at a non-Home tab root, switches back to `VedicTopLevelRoute.Home` ("exit through Home"); returns `false` only at the `Home` root so the system finishes the Activity.
- `openAiWithContext(PendingAiLaunchContext)`: stores a rich one-shot handoff payload (`prompt`, `modeName`, `focusPassageUrn`, `noteId`, `noteTitle`, `includeNotes`) and switches to `VedicTopLevelRoute.Ai`.

---

## 2. Standardized Top-Right Header Actions

All five principal top-level destinations (`Home`, `Library`, `Study`, `Notes`, `AI`) render `VedicTopBarActions` in their top-right header with `>= 48.dp` accessible touch targets:
- **Search** (`SearchRoute`) positioned immediately left of Settings
- **Settings** (`SettingsRoute`) at the far right edge

Opening either pushes onto the active tab's back stack so pressing Back always restores the exact originating tab and state.

---

## 3. Route Catalog (`VedicRoutes.kt`)

All routes are `@Serializable` `NavKey` objects/data classes:
- **Top-Level Tabs:** `VedicTopLevelRoute.Home`, `Library`, `Study`, `Notes`, `Ai`
- **Unified Search:** `SearchRoute(initialQuery = null, initialScriptureId = null)`
- **Reader & Content:** `ScriptureDetailsRoute(scriptureId, initialSectionId = null)`, `ReaderRoute(scriptureId, passageUrn = null)`
- **Notes & Learning:** `NoteEditorRoute(noteId = null, initialPassageUrn = null)`, `LearningRoute`
- **Settings (Dashboard + 13 Sub-Screens + OSS):**
  `SettingsRoute`, `SettingsAppearanceRoute`, `SettingsDesignNavigationRoute`, `SettingsReadingPreferencesRoute`, `SettingsLanguageScriptRoute`, `SettingsAiRoute`, `SettingsAppIconRoute`, `SettingsNotificationsWidgetsRoute`, `SettingsDownloadsStorageRoute`, `SettingsPrivacySecurityRoute`, `SettingsBackupRestoreRoute` (*Backup & Data Management*), `SettingsAccessibilityRoute`, `SettingsAboutRoute`, `SettingsLicencesProvenanceRoute`, `OssLicensesRoute`.

---

## 4. Adaptive Navigation Chrome (`VedicAppShell.kt` & `VedicNavigationChrome.kt`)

- Top-level navigation chrome is shown **only** when `activeBackStack.size <= 1 && activeBackStack.lastOrNull() is VedicTopLevelRoute`.
- **Compact Width:** Renders `VedicFloatingGlassBottomBar` (`Classic` docked 5-tab M3 `NavigationBar` or `Modern` Liquid Glide floating pill, independent of `DesignStyle`).
- **Expanded Width (`maxWidth >= 600.dp`):** Renders `VedicFloatingGlassSideRail`.
- **Scroll-to-Hide:** `rememberVedicNavigationScrollState()` connects via `Modifier.nestedScroll(...)` so `Modern` floating pill bars hide smoothly on downward scroll and reveal on upward scroll.

---

## 5. Deep Links (`MainActivity.kt`)

`MainActivity.handleDeepLinkIntent(intent)` reads widget/notification extras (`WidgetNavigationExtras`) and pushes `ReaderRoute(scriptureId, passageUrn)` onto the navigator on cold start.
