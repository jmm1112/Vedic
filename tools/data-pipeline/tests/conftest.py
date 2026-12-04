"""Pytest configuration ensuring the data-pipeline package resolves from repo root."""

from __future__ import annotations

import pathlib
import sys

PIPELINE_ROOT = str(pathlib.Path(__file__).resolve().parents[1])
if PIPELINE_ROOT not in sys.path:
    sys.path.insert(0, PIPELINE_ROOT)
