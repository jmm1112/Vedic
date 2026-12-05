# External Reference Projects — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)

This document records external repositories that informed Vedic's UI, navigation, and scripture data architecture. Local reference paths are optional machine-specific resources and are **never** build dependencies.

---

## 1. Navigation & UI References

| Project | Location / URL | Inspected? | License | Adopted Techniques & Boundaries |
| --- | --- | --- | --- | --- |
| **JM Tube (Local)** | `C:\Users\Jagamohan\StudioProjects\jm-tube` | Yes (directory verified present on 2026-12-05) | Check local `License.md` | Referenced conceptually for floating pill navigation ergonomics and modern media/app shell aesthetics. No code copied verbatim. |
| **JM Tube (GitHub)** | `https://github.com/jmm1112/JMTube` | Referenced | Check repo license | Same author reference for floating navigation bar UX. |
| **Meetube** | `https://github.com/yashoncode/meetube` | Referenced | Check repo license | Conceptual reference for modern Android Compose navigation/UI polish; no code copied. |
| **AndroidLiquidGlass** | `https://github.com/Kyant0/AndroidLiquidGlass` (commit `e09a0cb`) | Yes (Phase 1) | `Apache-2.0` | Used via Maven artifact `io.github.kyant0:backdrop:2.0.1` + `shapes:1.2.1` for `Liquid Glass` optics. |
| **Haze** | `https://github.com/chrisbanes/haze` (commit `9781a96`) | Yes (Phase 1) | `Apache-2.0` | Used via Maven artifact `dev.chrisbanes.haze:haze-*:2.1.0` for `Frosted Glass` blur. |

---

## 2. Scripture Data References

Detailed commit hashes and per-source clearance rules are in [`DATA_SOURCES.md`](../DATA_SOURCES.md) and [`CONTENT_LICENSES.md`](../CONTENT_LICENSES.md).

| Project | URL | Inspected? | License | Adopted Techniques & Content Status |
| --- | --- | --- | --- | --- |
| **DharmicData** | `https://github.com/bhavykhatri/DharmicData` (commit `5622969`) | Yes (Phase 1 & 10) | `ODbL-1.0` | Used Griffith Samaveda PD (`1,794` verses), Ramcharitmanas (`2,247`), and Mahabharata BORI CE (`5,406`) after per-edition license checks. **Excluded** `vedicheritage.gov.in` Rigveda/Yajurveda/Atharvaveda scrapes. |
| **Tatva** | `https://github.com/JDhruv14/tatva` (commit `d35a83d`) | Yes (Phase 1) | `Apache-2.0` | Adopted 4-level hierarchy model (`books -> sections -> chapters -> shlokas`) and canonical URN routing ideas; no bundled verse DB in repo. |
| **BhagavadGitaApp** | `https://github.com/WirelessAlien/BhagavadGitaApp` (commit `e8022b3`) | Yes (Phase 1) | `GPL-3.0` | **DO NOT COPY CODE** (`GPL-3.0` copyleft). Inspected only to confirm its JSON structure mirrors `gita/gita` (`Unlicense`). Zero code or assets copied. |
