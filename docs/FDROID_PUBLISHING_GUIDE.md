# Beginner's Guide to Publishing Vedic on F-Droid & Orion Store

This guide walks you step by step—from **zero F-Droid experience**—through publishing **Vedic** (`com.vedic.app`) on **F-Droid** (`fdroiddata`) and **Orion Store**.

---

## Before You Start: What Is Already Prepared in This Repository

Everything F-Droid and Orion Store check for in your repository is configured:
- **Official License File:** Root [`LICENSE`](../../LICENSE) (`Apache-2.0`) + detailed [`LICENCE.md`](../../LICENCE.md) provenance audit.
- **Dedicated FOSS Build Flavor (`fdroid`):** [`app/build.gradle.kts`](../../app/build.gradle.kts) disables Google Play dependency metadata (`dependenciesInfo.includeInApk = false`), builds cleanly without `keystore.properties` (for F-Droid's own signing server), and disables unsolicited startup/background GitHub polling in `fdroid` builds ([`MainViewModel.kt`](../../app/src/main/kotlin/com/vedic/app/MainViewModel.kt)).
- **Complete Fastlane Store Metadata (`fastlane/metadata/android/en-US/`):**
  - `title.txt`, `short_description.txt` (`< 80` chars, no trailing period), `full_description.txt` (`< 4000` chars)
  - `changelogs/1.txt` (`< 500` chars matching `versionCode = 1`)
  - `images/icon.png` (`512×512` PNG)
  - `images/phoneScreenshots/` (`1_home.png` – `8_about.png`)
- **Ready F-Droid Metadata File:** [`docs/fdroid/com.vedic.app.yml`](com.vedic.app.yml).

---

## Step 1 — Make Your GitHub Repository Public & Publish Release `v0.0.1`

F-Droid's build servers clone your GitHub repo **anonymously** (without a personal token) and Orion Store downloads your APK directly from GitHub Releases.

1. Open **`https://github.com/jmm1112/Vedic/settings`** -> scroll to **Danger Zone** -> **Change repository visibility** -> **Change to public**.
2. Push these F-Droid preparation commits (`LICENSE`, `fastlane/`, `MainViewModel.kt` zero-startup-network guard, `docs/fdroid/`) to `master`, and make sure release tag `v0.0.1` points to that latest commit (F-Droid compiles from `commit: v0.0.1`!):
   ```powershell
   git add LICENSE fastlane app/src/main/kotlin/com/vedic/app/MainViewModel.kt docs README.md CHANGELOG.md RELEASE_NOTES.md
   git commit -m "Prepare Vedic v0.0.1 for F-Droid and Orion Store publication"
   git push origin master
   # Move tag v0.0.1 to the new commit before announcing publicly:
   git tag -f v0.0.1
   git push origin v0.0.1 --force
   ```
   *(If people have already downloaded an earlier `v0.0.1` tag, bump `versionCode = 2` / `versionName = "0.0.2"` instead and create a fresh `v0.0.2` tag rather than force-moving `v0.0.1`.)*
3. Open **`https://github.com/jmm1112/Vedic/releases/new?tag=v0.0.1`** (or update the existing `v0.0.1` draft/release):
   - **Release title:** `Vedic v0.0.1 — 1st Official Public Release (Build 1)`
   - **Description:** Clear any auto-generated PR message (`Ctrl+A` -> `Delete`) and paste [`RELEASE_NOTES.md`](../../RELEASE_NOTES.md).
   - **Attach binaries:** Upload the newly rebuilt `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`SHA-256: 5F68C8115E4E78693F16B1C388BA361DC4C480CE9FCE65D3CD9CCA599FF8D155`).
   - Leave **Set as a pre-release** unchecked, check **Set as the latest release**, and click **Publish release**.

---

## Step 2 — Submit to Official F-Droid (`fdroiddata`)

> **Important Beginner Note:** Unlike Play Store, you do **not** upload your `.apk` to F-Droid. F-Droid compiles your APK **from source code on GitHub** and signs it with F-Droid's official key.

1. **Create a GitLab account** at **`https://gitlab.com/users/sign_up`** (F-Droid hosts its catalog on GitLab, not GitHub).
2. Open the official F-Droid catalog repository: **`https://gitlab.com/fdroid/fdroiddata`**.
3. Click **Fork** (top right) to create your own personal copy (`https://gitlab.com/<your-gitlab-username>/fdroiddata`). Keep **Initialize** / default branch `master`.
4. Inside **your forked `fdroiddata`** on GitLab, click **`+` -> New file** in the `metadata/` directory:
   - **Filename:** `metadata/com.vedic.app.yml`
   - **Contents:** Copy the entire file from [`docs/fdroid/com.vedic.app.yml`](com.vedic.app.yml) verbatim.
   - **Commit message:** `New App: Vedic (com.vedic.app)`
   - Click **Commit changes** (target a new branch like `add-com-vedic-app`).
5. GitLab will show a blue banner **"Create merge request"** -> click it:
   - Ensure target branch is **`fdroid/fdroiddata : master`**.
   - Follow F-Droid's Merge Request checklist (confirm MIT/Apache-2.0 source, no closed binaries/proprietary libs, tested release build).
   - Click **Create merge request**.
6. Wait for GitLab CI (`checkupdates` / `lint` / `build` pipeline) on your Merge Request:
   - **What to expect from F-Droid reviewers (don't panic if bots ask!):**
     1. *Bundled data archives (`vedic_corpus.db` and `assets/packs/*.vpack`):* Explain politely in the MR comments that these are open-licensed Hindu scripture text databases (`CC BY-SA 4.0`, `ODbL-1.0`, `MIT`, `Public Domain`), generated cleanly by `tools/data-pipeline/` with full source provenance in `LICENCE.md` and `DATA_SOURCES.md`.
     2. *`com.google.ai.edge.litertlm:litertlm-android:0.18.0` (`liblitertlm_jni.so`):* Explain it is an `Apache-2.0` library from Google Maven (`https://github.com/google-ai-edge/LiteRT-LM`) used optionally when the user imports local `.litertlm` models. (If F-Droid's strict policy requests building without precompiled JNI `.so` blobs in AARs, we can easily put `litertlm` in `playstoreImplementation` cleanly and compile `fdroidImplementation` with CPU/Ollama/BYOK!)

---

## Step 3 — Submit to Orion Store

**Orion Store** distributes GitHub Release APKs directly (using your GitHub repo + APK release + icon URL):
1. Ensure your GitHub repo (`https://github.com/jmm1112/Vedic`) is **Public** and Release **`v0.0.1`** with **`vedic-fdroid-release.apk`** is published.
2. Fill the **Orion Store** submission fields with:
   - **App Name:** `Vedic`
   - **Package ID:** `com.vedic.app`
   - **Repository / GitHub URL:** `https://github.com/jmm1112/Vedic`
   - **APK Asset Name / Pattern:** `vedic-fdroid-release.apk`
   - **App Icon URL:**  
     `https://raw.githubusercontent.com/jmm1112/Vedic/master/fastlane/metadata/android/en-US/images/icon.png`
   - **Short Description:** Copy [`fastlane/metadata/android/en-US/short_description.txt`](../../fastlane/metadata/android/en-US/short_description.txt)
   - **Category:** Books & Reference / Education
   - **License:** `Apache-2.0`
