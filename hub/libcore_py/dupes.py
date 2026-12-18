"""Gelombang 2: deteksi lagu dobel beda encode lewat sidik audio Chromaprint (fpcalc -raw).

Hanya LAPORAN: tidak pernah memindah, mengganti nama, atau menghapus file.
Cache sidik disimpan sebagai JSON di folder lokal PC (bukan di folder sinkron).
"""
from __future__ import annotations

import json
import os
import shutil
import subprocess
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from typing import Callable, Iterable, Optional

from .audit import _audio_files_in_scope
from .services import local_state_dir

DEFAULT_THRESHOLD = 0.85   # kemiripan bit rata-rata; lagu sama beda encode biasanya > 0.9
MAX_DURATION_GAP = 3.0     # detik; edit/extended dengan durasi jauh beda tidak dianggap dobel
FP_LENGTH = 120            # detik audio yang disidik
MAX_OFFSET = 8             # geser maksimum (frame) saat menyejajarkan sidik
COMPARE_FRAMES = 400       # +-50 dtk audio pertama cukup untuk membandingkan
CACHE_NAME = "fingerprints.json"

LOSSLESS = {".flac", ".wav", ".aiff", ".aif", ".alac"}


def find_fpcalc(root: Path | None = None) -> Optional[str]:
    """Cari fpcalc: _TOOLS\\bin di library, lalu PATH."""
    if root is not None:
        cand = Path(root) / "_TOOLS" / "bin" / ("fpcalc.exe" if os.name == "nt" else "fpcalc")
        if cand.is_file():
            return str(cand)
    return shutil.which("fpcalc")


def raw_fingerprint(path: Path, fpcalc: str, length: int = FP_LENGTH) -> Optional[dict]:
    """Kembalikan {'duration': float, 'fp': [int,...]} atau None bila gagal."""
    try:
        r = subprocess.run(
            [fpcalc, "-raw", "-json", "-length", str(length), str(path)],
            capture_output=True, text=True, timeout=60,
            creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0),
        )
    except (OSError, subprocess.TimeoutExpired):
        return None
    if r.returncode != 0:
        return None
    try:
        data = json.loads(r.stdout)
        fp = [int(x) & 0xFFFFFFFF for x in data.get("fingerprint") or []]
        return {"duration": float(data.get("duration") or 0.0), "fp": fp} if fp else None
    except (ValueError, TypeError):
        return None


def similarity(a: list[int], b: list[int], max_offset: int = MAX_OFFSET, frames: int = COMPARE_FRAMES) -> float:
    """Kemiripan 0..1 = 1 - (bit beda / bit total), ambil geser terbaik dalam +-max_offset frame."""
    if not a or not b:
        return 0.0
    best = 0.0
    for off in range(-max_offset, max_offset + 1):
        if off >= 0:
            x, y = a[off:], b
        else:
            x, y = a, b[-off:]
        n = min(len(x), len(y), frames)
        if n < 20:
            continue
        diff = sum((x[i] ^ y[i]).bit_count() for i in range(n))
        score = 1.0 - diff / (32.0 * n)
        if score > best:
            best = score
    return best


def _quality_key(item: dict) -> tuple:
    lossless = 1 if item["ext"] in LOSSLESS else 0
    return (lossless, item.get("bitrate_kbps") or 0, item["size"])


def _load_cache(cache_path: Path) -> dict:
    try:
        return json.loads(cache_path.read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return {}


def _save_cache(cache_path: Path, cache: dict) -> None:
    try:
        cache_path.parent.mkdir(parents=True, exist_ok=True)
        tmp = cache_path.with_suffix(".tmp")
        tmp.write_text(json.dumps(cache), encoding="utf-8")
        os.replace(tmp, cache_path)
    except OSError:
        pass


def find_duplicates(
    root: str | Path,
    *,
    threshold: float = DEFAULT_THRESHOLD,
    fpcalc: Optional[str] = None,
    files: Optional[Iterable[Path]] = None,
    cache_path: Optional[Path] = None,
    workers: int = 4,
    progress: Optional[Callable[[int, int], None]] = None,
) -> dict:
    """Pindai library dan kelompokkan lagu yang kemungkinan sama (beda encode/nama). Hanya baca."""
    root = Path(root)
    fpcalc = fpcalc or find_fpcalc(root)
    if not fpcalc:
        return {"ok": False, "error": "fpcalc not found", "groups": [], "scanned": 0}

    paths = list(files) if files is not None else _audio_files_in_scope(root)
    cache_path = cache_path or (local_state_dir() / CACHE_NAME)
    cache = _load_cache(cache_path)

    items: list[dict] = []
    todo: list[tuple[dict, Path]] = []
    for p in paths:
        try:
            st = p.stat()
        except OSError:
            continue
        try:
            rel = p.relative_to(root).as_posix()
        except ValueError:
            rel = str(p)
        key = f"{rel}|{st.st_size}|{int(st.st_mtime)}"
        item = {"path": rel, "abs": str(p), "ext": p.suffix.lower(), "size": st.st_size, "key": key}
        items.append(item)
        if key not in cache:
            todo.append((item, p))

    done = 0
    total = len(todo)

    def work(pair):
        return pair[0]["key"], raw_fingerprint(pair[1], fpcalc)

    if todo:
        with ThreadPoolExecutor(max_workers=max(1, workers)) as ex:
            for key, res in ex.map(work, todo):
                cache[key] = res
                done += 1
                if progress:
                    progress(done, total)
        live = {it["key"] for it in items}
        cache = {k: v for k, v in cache.items() if k in live}
        _save_cache(cache_path, cache)

    usable = []
    failed = 0
    for it in items:
        rec = cache.get(it["key"])
        if not rec:
            failed += 1
            continue
        it["duration"] = round(rec["duration"], 1)
        if rec["duration"] > 0:
            it["bitrate_kbps"] = int(it["size"] * 8 / rec["duration"] / 1000)
        usable.append((it, rec["fp"]))

    usable.sort(key=lambda t: t[0]["duration"])
    parent = list(range(len(usable)))

    def find(i):
        while parent[i] != i:
            parent[i] = parent[parent[i]]
            i = parent[i]
        return i

    best_score: dict[tuple[int, int], float] = {}
    for i in range(len(usable)):
        di = usable[i][0]["duration"]
        for j in range(i + 1, len(usable)):
            if usable[j][0]["duration"] - di > MAX_DURATION_GAP:
                break
            s = similarity(usable[i][1], usable[j][1])
            if s >= threshold:
                best_score[(i, j)] = s
                parent[find(i)] = find(j)

    groups_map: dict[int, list[int]] = {}
    for i in range(len(usable)):
        groups_map.setdefault(find(i), []).append(i)

    groups = []
    for members in groups_map.values():
        if len(members) < 2:
            continue
        files_out = [dict(usable[m][0]) for m in members]
        for f in files_out:
            f.pop("key", None)
        files_out.sort(key=_quality_key, reverse=True)
        scores = [s for (a, b), s in best_score.items() if a in members and b in members]
        groups.append({
            "similarity": round(min(scores), 3) if scores else None,
            "keep_suggestion": files_out[0]["path"],
            "files": files_out,
        })
    groups.sort(key=lambda g: g["files"][0]["path"].lower())

    return {
        "ok": True,
        "scanned": len(items),
        "fingerprinted_now": total,
        "unreadable": failed,
        "threshold": threshold,
        "groups": groups,
        "note": "Report only. Nothing was moved or deleted.",
    }
