# Research Browser Security, Privacy & Play Policy Architecture — Vedic

## 1. Security Controls Preserved from Eddy Browser
- **WebView Safe Browsing:** Enabled via `<meta-data android:name="android.webkit.WebView.EnableSafeBrowsing" android:value="true" />`.
- **HTTPS-Only Mode & Mixed Content Guard:** Configurable HTTPS-only enforcement with interstitial warning before falling back to HTTP.
- **Content & Tracker Blocking:** Built-in ad/tracker filter lists (`eddy-ads.txt`, `eddy-trackers.txt`), custom HTTPS filter lists, and URL tracking-parameter stripping.
- **Encrypted Password Vault:** Credentials encrypted via Android Keystore AES-256-GCM (`PasswordManager`), gated behind device screen lock (`KeyguardManager`), protected by `FLAG_SECURE`, and copied secrets auto-cleared from the clipboard after 60 seconds (`ClipboardClearReceiver` + `IS_SENSITIVE`).
- **Incognito Isolation:** Uses AndroidX WebKit `MULTI_PROFILE` where supported by Android System WebView, never records history, clears incognito downloads on session close, and coordinates `FLAG_SECURE` with Vedic's global screen capture lock via `LocalEddySecureScreenCallback` so exiting incognito or passwords never disables Vedic's app-wide screenshot protection.
- **Risky Download Guard & Clipboard Activation Check:** Prompts before downloading executable files (`.apk`, etc.) and requires recent user interaction before fulfilling page clipboard reads.

## 2. Strict Isolation from Vedic AI
- Research Browser browsing history, open tabs, cookies, site storage, incognito sessions, and saved passwords are **strictly isolated** from Vedic's AI RAG pipeline (`:core:rag`, `:core:ai`) and are never automatically read, indexed, or transmitted to any cloud or local LLM.

## 3. Google Play Policy & Manifest Compliance
- **Browser Permissions:** The browser declares neither `REQUEST_INSTALL_PACKAGES` nor broad storage permissions (`READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`). Vedic’s F-Droid release manifest declares `REQUEST_INSTALL_PACKAGES` for the app updater. File uploads use Android's Storage Access Framework (`ACTION_OPEN_DOCUMENT`), and downloads use `MediaStore.Downloads` on API 29+ (with private `FileProvider` fallback on API 26–28).
- **Single Shared FileProvider:** Reuses Vedic's `${applicationId}.fileprovider` with `<cache-path name="capture" path="capture/" />` added to `app/src/main/res/xml/file_paths.xml`.
- **No Default-Browser Hijacking:** Standalone Eddy `ACTION_VIEW` `http`/`https` intent filters, standalone launcher aliases, and standalone browser widgets are excluded.
- **Runtime Least-Privilege Permissions:** `CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, and `POST_NOTIFICATIONS` are requested strictly on demand when triggered by explicit user action inside a website or download.
