"""Author & source content-license registry aligned with CONTENT_LICENSES.md."""

from __future__ import annotations

from dataclasses import dataclass


@dataclass(frozen=True)
class LicenseEntry:
    license_id: str
    spdx_id: str
    name: str
    url: str
    is_public_domain: bool
    allows_commercial: bool
    requires_attribution: bool
    requires_share_alike: bool


@dataclass(frozen=True)
class AuthorClearance:
    author_id: int
    canonical_id: str
    display_name: str
    language_code: str
    tradition: str
    era_year: int | None
    bundled_allowed: bool
    license_id: str
    clearance_reason: str


LICENSES: dict[str, LicenseEntry] = {
    "pd-ancient": LicenseEntry(
        license_id="pd-ancient",
        spdx_id="LicenseRef-PublicDomain-Classical",
        name="Public Domain (Classical Sanskrit Text)",
        url="https://vedic.app/licenses/pd-ancient",
        is_public_domain=True,
        allows_commercial=True,
        requires_attribution=False,
        requires_share_alike=False,
    ),
    "pd-mark-1.0": LicenseEntry(
        license_id="pd-mark-1.0",
        spdx_id="LicenseRef-PublicDomain-ModernExpired",
        name="Public Domain (Expired Copyright Term)",
        url="https://creativecommons.org/publicdomain/mark/1.0/",
        is_public_domain=True,
        allows_commercial=True,
        requires_attribution=True,
        requires_share_alike=False,
    ),
    "unlicense": LicenseEntry(
        license_id="unlicense",
        spdx_id="Unlicense",
        name="The Unlicense",
        url="https://unlicense.org/",
        is_public_domain=True,
        allows_commercial=True,
        requires_attribution=False,
        requires_share_alike=False,
    ),
    "odbl-1.0": LicenseEntry(
        license_id="odbl-1.0",
        spdx_id="ODbL-1.0",
        name="Open Data Commons Open Database License v1.0",
        url="https://opendatacommons.org/licenses/odbl/1-0/",
        is_public_domain=False,
        allows_commercial=True,
        requires_attribution=True,
        requires_share_alike=True,
    ),
    "cc-by-sa-4.0": LicenseEntry(
        license_id="cc-by-sa-4.0",
        spdx_id="CC-BY-SA-4.0",
        name="Creative Commons Attribution-ShareAlike 4.0 International",
        url="https://creativecommons.org/licenses/by-sa/4.0/",
        is_public_domain=False,
        allows_commercial=True,
        requires_attribution=True,
        requires_share_alike=True,
    ),
    "held-out-restricted": LicenseEntry(
        license_id="held-out-restricted",
        spdx_id="LicenseRef-HeldOut-PublisherClearanceRequired",
        name="Held Out Pending Publisher Clearance",
        url="https://vedic.app/licenses/held-out",
        is_public_domain=False,
        allows_commercial=False,
        requires_attribution=True,
        requires_share_alike=False,
    ),
}

# Explicit author-level clearance table per CONTENT_LICENSES.md for gita/gita & DharmicData.
# Classical Sanskrit acharyas (pre-19th c.), Shri Purohit Swami (pub 1935, d. 1941),
# and Swami Sivananda (d. July 1963 -> >60y post-mortem under Indian Copyright Act) are included;
# institutional modern translations remain held out unless explicit grants exist.
GITA_AUTHOR_CLEARANCE: dict[int, AuthorClearance] = {
    1: AuthorClearance(1, "ramsukhdas", "Swami Ramsukhdas", "hi", "Sanatana", 2005, False, "held-out-restricted", "Modern Gita Press work (d. 2005); requires publisher permission"),
    2: AuthorClearance(2, "chinmayananda", "Swami Chinmayananda", "hi", "Advaita Vedanta", 1993, False, "held-out-restricted", "Modern Chinmaya Mission Trust work (d. 1993); requires clearance"),
    3: AuthorClearance(3, "anandagiri", "Sri Anandagiri", "sa", "Advaita Vedanta", 1300, True, "pd-ancient", "Classical Sanskrit bhashya-tika"),
    4: AuthorClearance(4, "dhanapati", "Sri Dhanapati Suri", "sa", "Advaita Vedanta", 1800, True, "pd-ancient", "Classical Sanskrit Bhashyotkarshadipika"),
    5: AuthorClearance(5, "madhvacharya", "Sri Madhvacharya", "sa", "Dvaita Vedanta", 1317, True, "pd-ancient", "Classical Sanskrit Gita-Bhashya"),
    6: AuthorClearance(6, "neelakantha", "Sri Neelakantha", "sa", "Advaita Vedanta", 1700, True, "pd-ancient", "Classical Sanskrit Bhavadipa"),
    7: AuthorClearance(7, "ramanujacharya", "Sri Ramanujacharya", "sa", "Vishishtadvaita", 1137, True, "pd-ancient", "Classical Sanskrit Gita-Bhashya"),
    8: AuthorClearance(8, "sridhara", "Sri Sridhara Swami", "sa", "Advaita / Bhakti", 1400, True, "pd-ancient", "Classical Sanskrit Subodhini"),
    9: AuthorClearance(9, "venkatanatha", "Sri Vedanta Desika (Venkatanatha)", "sa", "Vishishtadvaita", 1369, True, "pd-ancient", "Classical Sanskrit Tatparyachandrika"),
    10: AuthorClearance(10, "abhinavagupta", "Sri Abhinavagupta", "sa", "Kashmir Shaivism", 1015, True, "pd-ancient", "Classical Sanskrit Gitarthasangraha"),
    11: AuthorClearance(11, "jayatirtha", "Sri Jayatirtha", "sa", "Dvaita Vedanta", 1388, True, "pd-ancient", "Classical Sanskrit Prameyadipika"),
    12: AuthorClearance(12, "madhusudana", "Sri Madhusudana Saraswati", "sa", "Advaita Vedanta", 1640, True, "pd-ancient", "Classical Sanskrit Gudhartha Dipika"),
    13: AuthorClearance(13, "purushottamji", "Sri Purushottamji", "sa", "Shuddhadvaita", 1725, True, "pd-ancient", "Classical Sanskrit Amritatarangini"),
    14: AuthorClearance(14, "shankaracharya", "Adi Shankaracharya", "sa", "Advaita Vedanta", 820, True, "pd-ancient", "Classical Sanskrit Gita-Bhashya"),
    15: AuthorClearance(15, "vallabhacharya", "Sri Vallabhacharya", "sa", "Shuddhadvaita", 1531, True, "pd-ancient", "Classical Sanskrit Tattvadipika"),
    16: AuthorClearance(16, "sivananda", "Swami Sivananda", "en", "Integral / Advaita Vedanta", 1942, True, "pd-mark-1.0", "Author d. July 1963; public domain under Indian Copyright Act (>60y post-mortem); verify non-Indian territories for store release"),
    17: AuthorClearance(17, "tejomayananda", "Swami Tejomayananda", "hi", "Advaita Vedanta", 2000, False, "held-out-restricted", "Living modern author; requires Chinmaya Mission clearance"),
    18: AuthorClearance(18, "adidevananda", "Swami Adidevananda", "en", "Vishishtadvaita / Vedanta", 1983, False, "held-out-restricted", "Modern Sri Ramakrishna Math publication; requires clearance"),
    19: AuthorClearance(19, "gambirananda", "Swami Gambirananda", "en", "Advaita Vedanta", 1984, False, "held-out-restricted", "Modern Advaita Ashrama publication (1984 / d. 1988); requires clearance"),
    20: AuthorClearance(20, "sankaranarayan", "Dr. S. Sankaranarayan", "en", "Kashmir Shaivism", 1985, False, "held-out-restricted", "Modern copyrighted scholarly translation; requires clearance"),
    21: AuthorClearance(21, "purohit-swami", "Shri Purohit Swami", "en", "Vedanta", 1935, True, "pd-mark-1.0", "Published 1935, author d. 1941; verified public domain"),
}
