"""Cek "siap club" per crate (R1 saran C2): hanya baca, tidak mengubah file apa pun.

Memeriksa lagu tiap crate terhadap batas pemutar CDJ/XDJ sebelum ekspor ke USB:
format file, FLAC/ALAC di CDJ lama, sample rate & bit depth, panjang nama, file hilang,
dan (opsional) ukuran total vs ruang kosong & sistem berkas flashdisk.
"""

from __future__ import annotations

import json
import shutil
import subprocess
from pathlib import Path
from typing import Any, Callable, Optional

from .audio_hash import AUDIO_EXTENSIONS, find_ffprobe
from .audit import _audio_files_in_scope
from .events import EventStore
from .marker import resolve_rel_path
from .reconciler import reconcile_events

# Format yang dibaca pemutar (manual AlphaTheta). Kunci = ekstensi berkas.
_BASE = {".mp3", ".m4a", ".aac", ".wav", ".aif", ".aiff"}
TARGETS: dict[str, dict[str, Any]] = {
    # CDJ-3000 / CDJ-3000X / XDJ-AZ / Opus Quad: MP3, AAC, WAV, AIFF, FLAC, ALAC, s.d. 96 kHz.
    "cdj3000": {"label": "CDJ-3000 / 3000X", "ext": _BASE | {".flac"}, "alac": True, "max_rate": 96000},
    # CDJ-2000NXS2 / XDJ-1000MK2: FLAC & ALAC didukung, s.d. 96 kHz.
    "nxs2": {"label": "CDJ-2000NXS2", "ext": _BASE | {".flac"}, "alac": True, "max_rate": 96000},
    # CDJ-2000NXS, CDJ-900NXS, CDJ-2000 dan lebih lama: tanpa FLAC/ALAC, s.d. 48 kHz.
    "old": {"label": "CDJ-2000NXS or older", "ext": _BASE, "alac": False, "max_rate": 48000},
}
OK_BITS = {16, 24}
MAX_FILENAME = 200  # nama berkas; FAT32/exFAT batas 255, sisakan ruang untuk folder Contents/Artis/Album
SUPPORTED_FS = {"FAT", "FAT32", "EXFAT", "HFS+"}


def probe_stream(path: Path, ffprobe: Optional[str] = None) -> dict[str, Any]:
    """Codec, sample rate, bit depth lewat ffprobe. Gagal = {} (lagu tidak dinilai bagian ini)."""
    ffp = ffprobe or find_ffprobe()
    if not ffp:
        return {}
    cmd = [ffp, "-v", "error", "-select_streams", "a:0",
           "-show_entries", "stream=codec_name,sample_rate,bits_per_sample,bits_per_raw_sample,sample_fmt",
           "-of", "json", str(path)]
    try:
        r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=20)
        st = (json.loads(r.stdout).get("streams") or [{}])[0]
    except (OSError, ValueError, subprocess.SubprocessError, IndexError):
        return {}
    bits = 0
    for k in ("bits_per_raw_sample", "bits_per_sample"):
        try:
            bits = int(st.get(k) or 0)
        except ValueError:
            bits = 0
        if bits:
            break
    try:
        rate = int(st.get("sample_rate") or 0)
    except ValueError:
        rate = 0
    return {"codec": st.get("codec_name", ""), "sample_rate": rate, "bits": bits,
            "float": str(st.get("sample_fmt", "")).startswith(("flt", "dbl"))}


def volume_filesystem(path: Path) -> str:
    """Nama sistem berkas volume (Windows). '' bila tidak bisa dibaca."""
    try:
        import ctypes

        anchor = Path(path).resolve().anchor
        buf = ctypes.create_unicode_buffer(64)
        ok = ctypes.windll.kernel32.GetVolumeInformationW(anchor, None, 0, None, None, None, buf, 64)
        return buf.value.upper() if ok else ""
    except (AttributeError, OSError):
        return ""


def check_track(path: Path, target: dict[str, Any], probe: Callable[[Path], dict[str, Any]]) -> list[dict[str, str]]:
    """Masalah satu lagu. level: 'bad' = tidak akan terbaca di CDJ, 'warn' = berisiko."""
    issues: list[dict[str, str]] = []
    ext = path.suffix.lower()
    if ext not in target["ext"]:
        issues.append({"level": "bad", "code": "format",
                       "text": f"{(ext or '?').lstrip('.').upper()} files do not play on {target['label']}"})
        return issues
    if len(path.name) > MAX_FILENAME:
        issues.append({"level": "warn", "code": "name_long", "text": f"File name is {len(path.name)} characters (max {MAX_FILENAME})"})
    info = probe(path)
    if not info:
        return issues
    if ext in (".m4a", ".aac") and info.get("codec") == "alac" and not target["alac"]:
        issues.append({"level": "bad", "code": "alac", "text": f"ALAC does not play on {target['label']}"})
    rate = info.get("sample_rate") or 0
    if rate and rate > target["max_rate"]:
        issues.append({"level": "bad", "code": "sample_rate",
                       "text": f"Sample rate {rate} Hz is above {target['max_rate']} Hz"})
    bits = info.get("bits") or 0
    pcm = ext in (".wav", ".aif", ".aiff", ".flac")  # MP3/AAC didekode ke float: wajar, abaikan
    if pcm and (info.get("float") or (bits and bits not in OK_BITS)):
        issues.append({"level": "bad", "code": "bit_depth",
                       "text": f"{bits or '?'}-bit{' float' if info.get('float') else ''} audio; CDJs need 16 or 24 bit"})
    return issues


def club_check(
    library_root: str | Path,
    device_id: str = "pc_utama",
    target: str = "cdj3000",
    crate: Optional[str] = None,
    usb: Optional[str | Path] = None,
    probe: Optional[Callable[[Path], dict[str, Any]]] = None,
    fs_probe: Callable[[Path], str] = volume_filesystem,
    all_songs: bool = False,
    folder: Optional[str | Path] = None,
) -> dict[str, Any]:
    """Laporan siap-club per crate. Hanya baca. Teks masalah berbahasa Inggris (tampil di UI DJ Crate)."""
    if target not in TARGETS:
        raise ValueError(f"Target tidak dikenal: {target} (pilih {', '.join(TARGETS)})")
    tgt = TARGETS[target]
    root = Path(library_root).resolve()
    state = reconcile_events(EventStore(root, device_id).read_all_events())
    tracks = state["tracks"]
    if probe is None:
        ffp = find_ffprobe()
        probe = (lambda p: probe_stream(p, ffp)) if ffp else (lambda p: {})

    crates = dict(state["crates"])
    if all_songs or folder:
        # Berbasis berkas di disk (library belum di-adopt pun bisa dicek).
        files = _audio_files_in_scope(root) if all_songs else sorted(
            p for p in Path(folder).rglob("*") if p.is_file() and p.suffix.lower() in AUDIO_EXTENSIONS)
        tracks = {}
        for f in files:
            try:
                rel = f.resolve().relative_to(root).as_posix()
            except ValueError:
                rel = str(f)
            tracks[rel] = {"path": rel, "abs": str(f), "status": "active"}
        crates = {"_files": {"name": "All songs" if all_songs else Path(folder).name or str(folder),
                             "tracks": sorted(tracks)}}
    want = crate.strip().lower() if crate else None
    crates_out: list[dict[str, Any]] = []
    cache: dict[str, list[dict[str, str]]] = {}
    total_bytes = 0
    seen_paths: set[str] = set()
    for cid, cr in sorted(crates.items(), key=lambda kv: (kv[1].get("name") or kv[0]).lower()):
        name = cr.get("name") or cid
        if want and want not in (name.lower(), cid.lower()):
            continue
        songs: list[dict[str, Any]] = []
        size = 0
        for tid in cr.get("tracks", []):
            tr = tracks.get(tid)
            if not tr or tr.get("status") != "active" or not tr.get("path"):
                continue
            p = Path(tr["abs"]) if tr.get("abs") else resolve_rel_path(root, tr["path"])
            if not p.is_file():
                songs.append({"path": tr["path"], "issues": [{"level": "bad", "code": "missing", "text": "File is missing from the drive"}]})
                continue
            if tr["path"] not in cache:
                cache[tr["path"]] = check_track(p, tgt, probe)
            b = p.stat().st_size
            size += b
            if tr["path"] not in seen_paths:
                seen_paths.add(tr["path"])
                total_bytes += b
            if cache[tr["path"]]:
                songs.append({"path": tr["path"], "issues": cache[tr["path"]]})
        bad = sum(1 for s in songs if any(i["level"] == "bad" for i in s["issues"]))
        warn = sum(1 for s in songs if s["issues"]) - bad
        n = sum(1 for t in cr.get("tracks", []) if (tracks.get(t) or {}).get("status") == "active")
        crates_out.append({
            "crate_id": cid, "name": name, "tracks": n, "size_bytes": size,
            "bad": bad, "warn": warn, "ready": bad == 0, "problems": songs,
        })

    usb_out: Optional[dict[str, Any]] = None
    if usb:
        up = Path(usb)
        fs = fs_probe(up)
        try:
            free = shutil.disk_usage(up).free
        except OSError:
            free = None
        usb_out = {
            "path": str(up), "filesystem": fs or "?", "free_bytes": free, "needed_bytes": total_bytes,
            "fs_ok": (fs in SUPPORTED_FS) if fs else None,
            "space_ok": (free is not None and free >= total_bytes),
        }

    ready = all(c["ready"] for c in crates_out) and (
        usb_out is None or (usb_out["space_ok"] and usb_out["fs_ok"] is not False))
    return {
        "ok": True, "target": target, "target_label": tgt["label"],
        "crates_checked": len(crates_out), "ready": ready,
        "crates": crates_out, "usb": usb_out,
        "note": "Read only. No file was changed.",
    }
