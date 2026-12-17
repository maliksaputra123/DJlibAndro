"""S1: Penanda akar library (.djlib/library.json) dan normalisasi path relatif."""

import json
import os
import re
import string
from pathlib import Path
from typing import Optional

UUID_RE = re.compile(
    r"^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
)
ISO_RE = re.compile(
    r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d+)?(Z|[+-]\d{2}:\d{2})$"
)


class MarkerError(ValueError):
    """Kesalahan pada penanda .djlib/library.json atau path relatif."""


def load_library_marker(root: str | Path) -> dict:
    root_p = Path(root)
    marker = root_p / ".djlib" / "library.json"
    if not marker.is_file():
        raise MarkerError(f"Penanda library tidak ditemukan: {marker}")
    data = json.loads(marker.read_text(encoding="utf-8"))
    if not isinstance(data, dict):
        raise MarkerError("library.json harus berupa objek JSON")
    if data.get("spec") != 1:
        raise MarkerError(f"Versi spec tidak didukung: {data.get('spec')} (harus 1)")
    lib_id = data.get("library_id", "")
    if not isinstance(lib_id, str) or not UUID_RE.match(lib_id):
        raise MarkerError(f"library_id bukan UUID valid: {lib_id}")
    created = data.get("created", "")
    if not isinstance(created, str) or not ISO_RE.match(created):
        raise MarkerError(f"Format created bukan ISO-8601: {created}")
    return data


# Salinan backup (backup-audio) ikut membawa .djlib/library.json. Penanda ini
# membuat salinan backup tidak pernah dianggap library aktif saat --root kosong.
BACKUP_MARKER_NAME = "backup-copy.json"


def is_backup_copy(root: str | Path) -> bool:
    return (Path(root) / ".djlib" / BACKUP_MARKER_NAME).is_file()


def _is_live_library(root: Path) -> bool:
    return (root / ".djlib" / "library.json").is_file() and not is_backup_copy(root)


def find_library_root(start_path: str | Path) -> Optional[Path]:
    p = Path(start_path).resolve()
    if p.is_file():
        p = p.parent
    for cur in [p, *p.parents]:
        if _is_live_library(cur):
            return cur
    return None


def scan_drives_for_library() -> list[Path]:
    """Pindai akar drive Windows dan subfolder umum (kedalaman maks 2) untuk .djlib/library.json."""
    found: list[Path] = []
    for letter in string.ascii_uppercase:
        drive = Path(f"{letter}:\\")
        if not drive.exists():
            continue
        candidates = [drive]
        try:
            for c1 in drive.iterdir():
                if c1.is_dir() and not c1.name.startswith("$"):
                    candidates.append(c1)
                    try:
                        for c2 in c1.iterdir():
                            if c2.is_dir() and not c2.name.startswith("$"):
                                candidates.append(c2)
                    except OSError:
                        pass
        except OSError:
            pass
        for cand in candidates:
            if _is_live_library(cand):
                found.append(cand)
    # Library asli ada di HDD eksternal; salinan uji (mis. C:\dj-test) ada di drive
    # sistem. Utamakan drive non-sistem agar --root kosong memilih HDD.
    sys_drive = os.environ.get("SystemDrive", "C:").rstrip("\\").upper()
    found.sort(key=lambda r: r.drive.upper() == sys_drive)
    return found


def to_rel_path(root: str | Path, abs_path: str | Path) -> str:
    root_res = Path(root).resolve()
    target_res = Path(abs_path).resolve()
    try:
        rel = target_res.relative_to(root_res)
    except ValueError as exc:
        raise MarkerError(f"Path di luar akar library: {abs_path}") from exc
    rel_str = rel.as_posix()
    if not rel_str or rel_str.startswith("/") or ".." in rel.parts:
        raise MarkerError(f"Path relatif tidak valid: {rel_str}")
    return rel_str


def resolve_rel_path(root: str | Path, rel_path: str) -> Path:
    if not rel_path or rel_path.startswith("/") or "\\" in rel_path or re.match(r"^[A-Za-z]:", rel_path):
        raise MarkerError(f"Path relatif harus memakai '/' tanpa huruf drive: {rel_path}")
    parts = rel_path.split("/")
    if any(p in ("", ".", "..") for p in parts):
        raise MarkerError(f"Path relatif mengandung segmen terlarang: {rel_path}")
    root_res = Path(root).resolve()
    resolved = (root_res / Path(*parts)).resolve()
    try:
        resolved.relative_to(root_res)
    except ValueError as exc:
        raise MarkerError(f"Path keluar dari akar library: {rel_path}") from exc
    return resolved
