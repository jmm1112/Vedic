# Browser Settings Integration — Vedic

## 1. Unified Location
All Research Browser settings live inside **`Vedic → Settings → Browser Settings`** (`SettingsCategory.BROWSER_SETTINGS` → `SettingsBrowserRoute` → `VedicBrowserSettingsScreen`).

- Tapping **Settings** in Vedic Browser's menu navigates directly to `Vedic → Settings → Browser Settings`.
- Tapping **Customize** on the Browser start page navigates directly to `Vedic → Settings → Browser Settings → Browser interface → Start page`.
- Searching Vedic's Settings dashboard for `browser`, `ad block`, `filter list`, `cookies`, `passwords`, `toolbar`, `start page`, `user agent`, `tabs`, or `darken websites` surfaces `Browser Settings`.

## 2. Preserved Browser Settings Categories
| Section | Settings Included |
| --- | --- |
| **General** | Default search engine (`Search engines` subpage + custom engines), Search suggestions, New tab opens (Start page / Custom page), Open links in other apps, Download location, Download with another app |
| **Browser interface** | Quick link to `Vedic → Settings → Appearance`, Start page customization (`Start page` subpage: title, clock, shortcuts, wallpaper, columns), Toolbar position (Top by default / Bottom), Show back button, Show new tab button, Show blocking badge, Menu half-height, Animations, Haptic feedback, Page text size (`50%–200%`), Darken websites (`darkenPages`) |
| **Privacy & security** | Protection level (Balanced / Strict / Custom), Privacy report, Ad blocking, Tracker protection, Filter lists (`Filter lists` subpage + custom HTTPS lists), Do Not Track & GPC, HTTPS-only mode, Always open incognito, Allow incognito screenshots, Offer to save passwords, Autofill passwords, Saved passwords (screen-lock gated + CSV import/export), Cookies, JavaScript, Site permissions (`Site permissions` subpage), Clear browsing data (separate Clear now and Clear when I leave controls) |
| **Tabs** | Restore tabs on launch, Switch to tabs opened by links, Tab switcher layout (Grid / List / Compact), After closing a tab show (Adjacent / Most recently used) |
| **Advanced** | User agent (Mobile / Desktop / Custom), Export/Import browser settings JSON, Web debugging, App logs viewer, Reset all browser settings |

A stored toolbar position is respected on upgrade. For an existing installation, select **Top** in **Browser interface → Toolbar position** to move the toolbar. **Reset all browser settings** also restores the Top default.

Choose **Browser interface → Start page → Wallpaper** to select, replace, or remove the start-page photo. The change appears when you return to an open start page and carries over to new start pages and app restarts. Vedic stores a resized copy in its private storage.

### Browsing data and exit cleanup

Open **Privacy & security → Clear browsing data**. Under **Clear now**, choose which data to remove and confirm. The time range applies only to browsing history.

Turn on **Clear when I leave** and choose browsing history and open tabs, cookies and site data, cached images and files, the download list, or site permissions. Clearing history on exit also removes tab previews. The download-list option removes finished entries and keeps completed files. Saved passwords are available only under **Clear now**. Existing clear-on-exit users retain history and tabs, cookies and site data, and cache as their initial selections.

## 3. Intentionally Removed Duplicate / Standalone Items
- **Removed (Centralized in Vedic Appearance / App Icon):** Theme mode, Pure black dark mode (AMOLED), Dynamic colour, Eddy 6-colour swatch picker, Browser App Icon picker.
- **Removed (Centralized in Vedic About / Licences / Updater / System):** `BetaBanner`, `About Eddy`, `Support`, `Privacy Policy`, `Terms of Service`, `Check for updates`, `Replay welcome tour`, `Make Eddy your default browser`.

## 4. Settings before opening a browser tab

`VedicBrowserSettingsScreen` uses `EddySettingsViewModel` to read the shared `SettingsStore` and `EddyDatabase`. Opening settings leaves the tab manager and WebView idle. An explicit request to clear web cache can create a temporary WebView to carry out the deletion.
