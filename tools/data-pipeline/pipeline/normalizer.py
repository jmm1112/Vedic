"""Unicode normalization, IAST transliteration, Vedic accent checks, and placeholder detection."""

from __future__ import annotations

import hashlib
import re
import unicodedata

from indic_transliteration import sanscript
from indic_transliteration.sanscript import transliterate

_VEDIC_SVARA_AND_CANTILLATION_RE = re.compile(r"[\u0951-\u0954\u1CD0-\u1CFF]")
_DANDAS_AND_PUNCT_RE = re.compile(r"[।॥|/!?,.;:\"'()\[\]{}\-–—]+")
_MULTI_SPACE_RE = re.compile(r"\s+")
_MOJIBAKE_RE = re.compile(r"[\uFFFD]|Ã[\x80-\xBF]|à¤|à¥")
_PLACEHOLDER_RE = re.compile(
    r"(did not comment on this|no commentary available|no commentary on this)",
    re.IGNORECASE,
)


def canonical_nfc(raw: str) -> str:
    """Normalize canonical Sanskrit/Indic text to NFC while keeping accents and dandas intact."""
    cleaned = raw.lstrip("\ufeff").replace("\xa0", " ").replace("\r\n", "\n").replace("\r", "\n")
    lines = [re.sub(r"[ \t]+", " ", line).strip() for line in cleaned.split("\n")]
    # Preserve stanza line breaks while collapsing excess blank lines.
    collapsed: list[str] = []
    for line in lines:
        if line or (collapsed and collapsed[-1] != ""):
            collapsed.append(line)
    text = "\n".join(collapsed).strip()
    return unicodedata.normalize("NFC", text)


def normalize_for_search(raw: str) -> str:
    """Match IndicUnicodeNormalizer.normalizeForSearch in Kotlin exactly."""
    nfc = canonical_nfc(raw)
    without_vedic = _VEDIC_SVARA_AND_CANTILLATION_RE.sub("", nfc)
    folded_chars: list[str] = []
    for ch in without_vedic:
        code = ord(ch)
        if 0x0080 <= code <= 0x024F or 0x1E00 <= code <= 0x1EFF:
            nfd = unicodedata.normalize("NFD", ch)
            folded_chars.append("".join(c for c in nfd if unicodedata.category(c) != "Mn"))
        else:
            folded_chars.append(ch)
    without_punct = _DANDAS_AND_PUNCT_RE.sub(" ", "".join(folded_chars))
    return _MULTI_SPACE_RE.sub(" ", without_punct).strip().lower()


def sha256_utf8(text: str) -> str:
    """Return 64-char lowercase hex SHA-256 of canonical UTF-8 text."""
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def strip_verse_trailing_ref(sanskrit_text: str) -> str:
    """Strip inline trailing chapter.verse reference markers for clean IAST conversion if needed."""
    return re.sub(r"([।॥]{1,2}\s*[०-९\d]+\.[०-९\d]+\s*[।॥]{0,2})$", "", sanskrit_text).strip()


def devanagari_to_iast(text: str) -> str:
    """Generate scholarly IAST from canonical Devanagari without Vedic svaras."""
    stripped_svara = _VEDIC_SVARA_AND_CANTILLATION_RE.sub("", canonical_nfc(text))
    converted = transliterate(stripped_svara, sanscript.DEVANAGARI, sanscript.IAST)
    # Normalize dandas cleanly for Latin display
    converted = converted.replace("||", " //").replace("|", " /")
    return canonical_nfc(converted)


def devanagari_to_odia(text: str) -> str:
    """Generate authentic Unicode Odia script conversion of Sanskrit verse."""
    stripped_svara = _VEDIC_SVARA_AND_CANTILLATION_RE.sub("", canonical_nfc(text))
    converted = transliterate(stripped_svara, sanscript.DEVANAGARI, sanscript.ORIYA)
    return canonical_nfc(converted)


def detect_mojibake(text: str) -> bool:
    """Return True if replacement char U+FFFD or UTF-8-as-Latin-1 corruption appears."""
    return bool(_MOJIBAKE_RE.search(text))


def is_placeholder_commentary(text: str) -> bool:
    """Detect upstream placeholder commentary notes such as 'did not comment on this sloka'."""
    stripped = canonical_nfc(text)
    if not stripped:
        return True
    # Short boilerplate notes indicating the acharya began commenting at a later verse.
    return len(stripped) < 240 and bool(_PLACEHOLDER_RE.search(stripped))


def clean_commentary_prefix(text: str, canonical_ref: str) -> str:
    """Strip leading repetitive '।।1.1।।' marker if present while keeping inner prose intact."""
    normalized = canonical_nfc(text)
    prefix_re = re.compile(rf"^[।॥|]*\s*{re.escape(canonical_ref)}\s*[।॥|]*\s*")
    cleaned = prefix_re.sub("", normalized, count=1).strip()
    return cleaned or normalized
