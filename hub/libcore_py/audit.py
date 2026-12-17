"""P8: Audit keutuhan library (hanya baca) untuk checklist mingguan.

Memeriksa: (1) setiap lagu aktif di event log ada di path-nya dan payload-hash-nya
sama; (2) setiap file audio dalam cakupan katalog terbaca (payload-hash bisa
dihitung); (3) bila --backup diberikan, setiap file audio ada di backup dengan
ukuran sama. Tidak menulis, memindah, atau menghapus apa pun.
"""

from __future__ import annotations

import os
import time
from pathlib import Path
from typing import Any, Optional

from .audio_hash import AUDIO_EXTENSIONS, SUPPORTED_PAYLOAD_EXTENSIONS, compute_audio_hash
from .events import EventStore
from .reconciler import reconcile_events
from .scope import load_scope


def _audio_files_in_scope(root: Path) -> list[Path]:
    scope = load_scope(root)
    out: list[Path] = []
    for top in scope.include:
        base = root / top
        if not base.is_dir():
            continue
        for cur, dirs, files in os.walk(base):
            dirs[:] = [d for d in dirs if not d.startswith(".")]
            for fn in files:
                if fn.startswith("."):
                    continue
                p = Path(cur) / fn
                if p.suffix.lower() in AUDIO_EXTENSIONS:
                    out.append(p)
    return sorted(out)


def audit_library(
    library_root: str | Path,
    backup_root: Optional[str | Path] = None,
    device_id: str = "pc_utama",
    max_list: int = 50,
) -> dict[str, Any]:
    root = Path(library_root).resolve()
    started = time.time()
    state = reconcile_events(EventStore(root, device_id).read_all_events())

    # 1. Lagu aktif di katalog.
    active = {tid: t for tid, t in state["tracks"].items() if t["status"] == "active" and t["path"]}
    cat_missing: list[str] = []
    cat_hash_diff: list[str] = []
    for t in active.values():
        p = root / t["path"]
        if not p.is_file():
            cat_missing.append(t["path"])
            continue
        if p.suffix.lower() in SUPPORTED_PAYLOAD_EXTENSIONS and t.get("audio_hash"):
            try:
                if compute_audio_hash(p) != t["audio_hash"]:
                    cat_hash_diff.append(t["path"])
            except Exception:
                cat_hash_diff.append(t["path"])

    # 2. Semua file audio dalam cakupan harus terbaca.
    files = _audio_files_in_scope(root)
    unreadable: list[str] = []
    empty: list[str] = []
    no_hash_format = 0
    for p in files:
        rel = p.relative_to(root).as_posix()
        try:
            if p.stat().st_size == 0:
                empty.append(rel)
                continue
        except OSError:
            unreadable.append(rel)
            continue
        if p.suffix.lower() not in SUPPORTED_PAYLOAD_EXTENSIONS:
            no_hash_format += 1
            continue
        try:
            compute_audio_hash(p)
        except Exception:
            unreadable.append(rel)

    # 3. Cakupan backup (ukuran sama; hash penuh dicek oleh backup-audio).
    backup: dict[str, Any] = {"checked": False}
    if backup_root:
        b = Path(backup_root).resolve()
        missing_b: list[str] = []
        size_diff_b: list[str] = []
        for p in files:
            rel = p.relative_to(root)
            bp = b / rel
            if not bp.is_file():
                missing_b.append(rel.as_posix())
            elif bp.stat().st_size != p.stat().st_size:
                size_diff_b.append(rel.as_posix())
        backup = {
            "checked": True,
            "root": str(b),
            "missing": len(missing_b),
            "size_diff": len(size_diff_b),
            "missing_files": missing_b[:max_list],
            "size_diff_files": size_diff_b[:max_list],
        }

    problems = len(cat_missing) + len(cat_hash_diff) + len(unreadable) + len(empty)
    return {
        "root": str(root),
        "seconds": round(time.time() - started, 1),
        "catalog": {
            "active_tracks": len(active),
            "missing": cat_missing[:max_list],
            "hash_changed": cat_hash_diff[:max_list],
        },
        "files": {
            "audio_in_scope": len(files),
            "unreadable": unreadable[:max_list],
            "empty": empty[:max_list],
            "format_without_hash": no_hash_format,
        },
        "backup": backup,
        "problems": problems,
        "ok": problems == 0,
    }
