"""Backup data aplikasi DJ (R1 saran A2/D1): database VirtualDJ & library djay.

Hanya MEMBACA sumber dan menyalin ke folder bertanggal baru (tidak pernah menimpa,
tidak pernah menghapus). `license.dat` VirtualDJ (rahasia) dan cache besar tidak disalin.
"""

from __future__ import annotations

import json
import os
import shutil
from datetime import datetime
from pathlib import Path
from typing import Any, Optional

from .audio_hash import compute_file_sha256

SKIP_DIRS = {"Cache", "WebView2", "Plugins64", "Drivers", "Skins", "Languages"}
SKIP_FILES = {"license.dat"}  # rahasia lisensi: jangan pernah disalin/dicatat
SKIP_SUFFIXES = {".dll", ".exe"}


def default_sources() -> dict[str, Path]:
    local = Path(os.environ.get("LOCALAPPDATA", Path.home() / "AppData" / "Local"))
    return {
        "virtualdj": local / "VirtualDJ",
        "djay": Path.home() / "Music" / "djay",
    }


def _wanted(rel: Path) -> bool:
    if rel.parts and rel.parts[0] in SKIP_DIRS:
        return False
    return rel.name not in SKIP_FILES and rel.suffix.lower() not in SKIP_SUFFIXES


def backup_appdata(
    dest_dir: str | Path,
    sources: Optional[dict[str, Path]] = None,
    now: Optional[datetime] = None,
) -> dict[str, Any]:
    """Salin data aplikasi ke <dest>/<yyyymmdd_HHMM>/<nama>/ + verifikasi SHA-256."""
    srcs = sources if sources is not None else default_sources()
    stamp = (now or datetime.now()).strftime("%Y%m%d_%H%M")
    base = Path(dest_dir) / stamp
    n = 1
    while base.exists():  # jangan pernah menimpa snapshot lama
        n += 1
        base = Path(dest_dir) / f"{stamp}_{n}"
    out: dict[str, Any] = {"dest": str(base), "apps": {}, "ok": True}
    manifest: dict[str, dict[str, str]] = {}
    for name, src in srcs.items():
        src = Path(src)
        if not src.is_dir():
            out["apps"][name] = {"found": False, "files": 0, "verified": 0}
            continue
        files = verified = 0
        errors: list[str] = []
        for cur, dirs, fns in os.walk(src):
            rel_dir = Path(cur).relative_to(src)
            dirs[:] = [d for d in dirs if _wanted(rel_dir / d)]
            for fn in fns:
                rel = rel_dir / fn
                if not _wanted(rel):
                    continue
                sp, dp = src / rel, base / name / rel
                try:
                    dp.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copy2(sp, dp)
                    h = compute_file_sha256(sp)
                    files += 1
                    if compute_file_sha256(dp) == h:
                        verified += 1
                        manifest.setdefault(name, {})[rel.as_posix()] = h
                    else:
                        errors.append(f"HASH_DIFF:{rel.as_posix()}")  # berubah saat disalin (app terbuka)
                except OSError as exc:
                    errors.append(f"{type(exc).__name__}:{rel.as_posix()}")
        out["apps"][name] = {"found": True, "source": str(src), "files": files, "verified": verified,
                             "errors": errors[:20]}
        if errors:
            out["ok"] = False
    if manifest:
        (base / "MANIFEST.json").write_text(json.dumps(
            {"created": datetime.now().astimezone().isoformat(timespec="seconds"), "sha256": manifest},
            indent=1), encoding="utf-8")
    return out
