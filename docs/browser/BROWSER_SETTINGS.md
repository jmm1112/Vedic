# Browser Settings Integration — Vedic

## 1. Unified Location
All Research Browser settings live inside **`Vedic → Settings → Browser Settings`** (`SettingsCategory.BROWSER_SETTINGS` → `SettingsBrowserRoute` → `VedicBrowserSettingsScreen`).

- Tapping **Settings** in Eddy's browser menu navigates directly to `Vedic → Settings → Browser Settings`.
- Tapping **Customize** on Eddy's Start Page navigates directly to `Vedic → Settings → Browser Settings → Browser interface → Start page`.
- Searching Vedic's Settings dashboard for `browser`, `ad block`, `filter list`, `cookies`, `passwords`, `toolbar`, `start page`, `user agent`, `tabs`, or `darken websites` surfaces `Browser Settings`.

## 2. Preserved Browser Settings Categories
| Section | Settings Included |
| --- | --- |
| **General** | Default search engine (`Search engines` subpage + custom engines), Search suggestions, New tab opens (Start page / Custom page), Open links in other apps, Download location, Download with another app |
| **Browser interface** | Quick link to `Vedic → Settings → Appearance`, Start page customization (`Start page` subpage: title, clock, shortcuts, wallpaper, columns), Toolbar position (Top by default / Bottom), Show back button, Show new tab button, Show blocking badge, Menu half-height, Animations, Haptic feedback, Page text size (`50%–200%`), Darken websites (`darkenPages`) |
| **Privacy & security** | Protection level (Balanced / Strict / Custom), Privacy report, Ad blocking, Tracker protection, Filter lists (`Filter lists` subpage + custom HTTPS lists), Do Not Track & GPC, HTTPS-only mode, Always open incognito, Allow incognito screenshots, Offer to save passwords, Autofill passwords, Saved passwords (screen-lock gated + CSV import/export), Cookies, JavaScript, Site permissions (`Site permissions` subpage), Clear browsing data (selective + time range), Clear when I leave |
| **Tabs** | Restore tabs on launch, Switch to tabs opened by links, Tab switcher layout (Grid / List / Compact), After closing a tab show (Adjacent / Most recently used) |
| **Advanced** | User agent (Mobile / Desktop / Custom), Export/Import browser settings JSON, Web debugging, App logs viewer, Reset all browser settings |

A stored toolbar position is respected on upgrade. For an existing installation, select **Top** in **Browser interface → Toolbar position** to move the toolbar. **Reset all browser settings** also restores the Top default.

Choose **Browser interface → Start page → Wallpaper** to select, replace, or remove the start-page photo. The change appears when you return to an open start page and carries over to new start pages and app restarts. Vedic stores a resized copy in its private storage.

## 3. Intentionally Removed Duplicate / Standalone Items
- **Removed (Centralized in Vedic Appearance / App Icon):** Theme mode, Pure black dark mode (AMOLED), Dynamic colour, Eddy 6-colour swatch picker, Browser App Icon picker.
- **Removed (Centralized in Vedic About / Licences / Updater / System):** `BetaBanner`, `About Eddy`, `Support`, `Privacy Policy`, `Terms of Service`, `Check for updates`, `Replay welcome tour`, `Make Eddy your default browser`.

## 4. Zero WebView Overhead
`VedicBrowserSettingsScreen` uses `EddySettingsViewModel` (implementing `EddySettingsController`) rather than `BrowserViewModel`. Opening `Vedic → Settings → Browser Settings` reads and updates the live shared `SettingsStore` and `EddyDatabase` without instantiating any `WebView` or tab manager.
