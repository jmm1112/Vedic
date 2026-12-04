"""Deterministic repository secret, GPL-contamination, license, and MASVS manifest scanner."""

from __future__ import annotations

import pathlib
import re
import sys

REPO_ROOT = pathlib.Path(__file__).resolve().parents[1]

SECRET_PATTERNS = [
    ("OpenAI Key", re.compile(r"\bsk-[A-Za-z0-9]{20,}\b")),
    ("Anthropic Key", re.compile(r"\bsk-ant-[A-Za-z0-9\-_]{20,}\b")),
    ("Google API Key", re.compile(r"\bAIza[0-9A-Za-z\-_]{35}\b")),
    ("AWS Access Key", re.compile(r"\bAKIA[0-9A-Z]{16}\b")),
    ("Private Key PEM", re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----")),
]

FORBIDDEN_CODE_PATTERNS = [
    ("Deprecated security-crypto", re.compile(r"androidx\.security:security-crypto|EncryptedSharedPreferences\b")),
    ("Legacy Kotlin Android plugin", re.compile(r"org\.jetbrains\.kotlin\.android|disallowKotlinSourceSets\s*=\s*false")),
    ("Legacy Kapt processor", re.compile(r"kotlin-kapt|\bkapt\(")),
    ("GPL WirelessAlien copy", re.compile(r"com\.wirelessalien")),
]

SCAN_SUFFIXES = {".kt", ".kts", ".java", ".xml", ".json", ".toml", ".py", ".yml", ".yaml", ".properties", ".pro"}
CODE_SUFFIXES = {".kt", ".kts", ".java", ".toml"}
SKIP_DIRS = {".git", ".gradle", ".kotlin", ".venv", ".pytest_cache", "build", "node_modules", "snapshots"}


def _strip_comments(text: str) -> str:
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    text = re.sub(r"//.*", "", text)
    return text


def scan_repo() -> int:
    findings: list[str] = []
    files_scanned = 0
    for path in REPO_ROOT.rglob("*"):
        if not path.is_file():
            continue
        if any(part in SKIP_DIRS for part in path.parts):
            continue
        if path.suffix.lower() not in SCAN_SUFFIXES:
            continue
        if path.resolve() == pathlib.Path(__file__).resolve():
            continue
        files_scanned += 1
        try:
            text = path.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue

        rel = path.relative_to(REPO_ROOT).as_posix()
        for label, pat in SECRET_PATTERNS:
            for m in pat.finditer(text):
                snippet = m.group(0)
                if snippet.startswith("sk-test") or snippet.startswith("sk-ant-test") or "example" in rel.lower():
                    continue
                findings.append(f"[SECRET:{label}] {rel}: matched prefix {snippet[:10]}...")

        if path.suffix.lower() in CODE_SUFFIXES:
            code_only = _strip_comments(text)
            for label, pat in FORBIDDEN_CODE_PATTERNS:
                if pat.search(code_only):
                    findings.append(f"[POLICY:{label}] {rel}")

    manifest = (REPO_ROOT / "app" / "src" / "main" / "AndroidManifest.xml").read_text(encoding="utf-8")
    if 'android:allowBackup="false"' not in manifest:
        findings.append("[MASVS:Storage] AndroidManifest.xml missing android:allowBackup=\"false\"")
    if 'android:usesCleartextTraffic="true"' in manifest:
        findings.append("[MASVS:Network] AndroidManifest.xml allows global cleartext traffic")

    print(f"Scanned {files_scanned} source/config files cleanly.", flush=True)
    if findings:
        for item in findings:
            print(item, file=sys.stderr)
        return 1
    print("SECURITY SCAN PASSED: 0 secret leaks, 0 forbidden dependencies/GPL artifacts, MASVS manifest checks pass.", flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(scan_repo())
