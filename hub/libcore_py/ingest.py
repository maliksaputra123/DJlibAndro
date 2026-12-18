"""F3 / AMD-008: Adopsi library baca-saja (idempoten) & pemroses _MASUK (dry-run default)."""

import os
import shutil
import time
import uuid
from pathlib import Path
from typing import Any, Optional

from .audio_hash import AUDIO_EXTENSIONS, compute_audio_hash, compute_chromaprint, compute_file_sha256, probe_audio
from .events import EventStore
from .marker import load_library_marker, to_rel_path
from .naming import format_filename_s4
from .reconciler import reconcile_events
from .scope import load_scope


def _atomic_copy_no_overwrite(src: Path, dst: Path) -> Path:
    """Salin file secara atomik (.tmp -> rename); DILARANG menimpa file yang sudah ada (S7)."""
    if dst.exists():
        raise FileExistsError(f"DILARANG menimpa file yang sudah ada: {dst}")
    dst.parent.mkdir(parents=True, exist_ok=True)
    tmp = dst.with_name(f".{dst.name}.{uuid.uuid4().hex[:8]}.tmp")
    try:
        shutil.copy2(src, tmp)
        os.replace(tmp, dst)
    except Exception:
        if tmp.exists():
            tmp.unlink(missing_ok=True)
        raise
    return dst


def _is_locked_by_other_process(path: Path) -> bool:
    """Windows: True bila file masih dibuka program lain (mis. Explorer/browser masih menyalin).

    Dicek dengan membuka file tanpa berbagi akses (share mode 0); gagal = masih dipakai.
    Di OS lain selalu False (hanya andalkan cek ukuran stabil).
    """
    if os.name != "nt":
        return False
    import ctypes
    from ctypes import wintypes

    kernel32 = ctypes.WinDLL("kernel32", use_last_error=True)
    kernel32.CreateFileW.restype = wintypes.HANDLE
    kernel32.CreateFileW.argtypes = [
        wintypes.LPCWSTR, wintypes.DWORD, wintypes.DWORD, wintypes.LPVOID,
        wintypes.DWORD, wintypes.DWORD, wintypes.HANDLE,
    ]
    GENERIC_READ = 0x80000000
    OPEN_EXISTING = 3
    INVALID_HANDLE_VALUE = wintypes.HANDLE(-1).value
    h = kernel32.CreateFileW(str(path), GENERIC_READ, 0, None, OPEN_EXISTING, 0, None)
    if h == INVALID_HANDLE_VALUE or h is None:
        return True
    kernel32.CloseHandle(h)
    return False


def _split_ready_files(paths: list[Path], settle_seconds: float) -> tuple[list[Path], list[Path]]:
    """Pisahkan file yang sudah selesai disalin dari yang belum (watcher _MASUK).

    Siap = ukuran > 0, ukuran & mtime tidak berubah selama `settle_seconds`,
    dan tidak sedang dibuka program lain. Yang belum siap dilewati dan dicoba lagi
    di siklus berikutnya (tidak pernah dipindah setengah jadi).
    """
    def _sig(p: Path):
        try:
            st = p.stat()
            return (st.st_size, st.st_mtime_ns)
        except OSError:
            return None

    before = {p: _sig(p) for p in paths}
    if paths and settle_seconds > 0:
        time.sleep(settle_seconds)
    ready: list[Path] = []
    pending: list[Path] = []
    for p in paths:
        sig = _sig(p)
        if sig is None or sig != before[p] or sig[0] == 0 or _is_locked_by_other_process(p):
            pending.append(p)
        else:
            ready.append(p)
    return ready, pending


def _parse_artist_title_from_filename(stem: str) -> tuple[str, str]:
    if " - " in stem:
        a, t = stem.split(" - ", 1)
        return a.strip(), t.strip()
    return "Unknown Artist", stem.strip() or "Untitled"


def adopt_library(
    library_root: str | Path,
    device_id: str,
    dry_run: bool = True,
    fpcalc_path: Optional[str] = None,
) -> dict[str, Any]:
    """Adopsi audio di cakupan scope.json secara baca-saja (idempoten, AMD-008).

    - Tidak pernah mengganti nama, memindah, atau mengubah file Malik.
    - Hash sama di path baru (file lama tak ada lagi) -> track.moved.
    - Hash sama tapi file lama masih ada -> track.added + dup.suspected.
    - Sudah tercatat pada (path, hash) sama -> lewati (idempoten).
    """
    root = Path(library_root).resolve()
    load_library_marker(root)
    scope = load_scope(root)
    store = EventStore(root, device_id)
    state = reconcile_events(store.read_all_events())

    tracks_by_path: dict[str, tuple[str, dict]] = {}
    tracks_by_hash: dict[str, list[tuple[str, dict]]] = {}
    for tid, tr in state["tracks"].items():
        if tr["status"] == "active" and tr["path"]:
            tracks_by_path[tr["path"]] = (tid, tr)
            tracks_by_hash.setdefault(tr["audio_hash"], []).append((tid, tr))

    # Pindai disk di cakupan scope.json (termasuk subfolder bersarang)
    disk_files: list[tuple[str, Path]] = []
    for inc in scope.include:
        inc_dir = root / inc
        if not inc_dir.is_dir():
            continue
        for cur, dirs, files in os.walk(inc_dir):
            dirs.sort()
            for fn in sorted(files):
                p = Path(cur) / fn
                if p.suffix.lower() not in AUDIO_EXTENSIONS:
                    continue
                rel = to_rel_path(root, p)
                if scope.is_in_scope(rel):
                    disk_files.append((rel, p))

    disk_paths_set = {rel for rel, _ in disk_files}
    added = 0
    moved = 0
    skipped = 0
    dups_flagged = 0
    planned_events: list[dict[str, Any]] = []
    fp_index: dict[str, str] = {}

    for rel, abs_p in disk_files:
        ahash = compute_audio_hash(abs_p)
        if rel in tracks_by_path and tracks_by_path[rel][1]["audio_hash"] == ahash:
            skipped += 1
            continue

        # Cek apakah hash sudah ada di katalog
        existing_same_hash = tracks_by_hash.get(ahash, [])
        moved_from = None
        for old_tid, old_tr in existing_same_hash:
            if old_tr["path"] not in disk_paths_set:
                moved_from = (old_tid, old_tr["path"])
                break

        if moved_from is not None:
            old_tid, old_path = moved_from
            ev = store.append("track.moved", {"id": old_tid, "from": old_path, "to": rel}, dry_run=dry_run)
            planned_events.append(ev)
            # Update in-memory maps for idempotency within same run
            tracks_by_path.pop(old_path, None)
            old_tr_ref = dict(tracks_by_hash[ahash][0][1], path=rel)
            tracks_by_path[rel] = (old_tid, old_tr_ref)
            moved += 1
            continue

        # File baru (atau salinan duplikat di path berbeda)
        tid = str(uuid.uuid4())
        info = probe_audio(abs_p)
        tags: dict[str, str] = {}
        if info.get("ok"):
            if info.get("artist"):
                tags["artist"] = info["artist"]
            if info.get("title"):
                tags["title"] = info["title"]
            if info.get("genre"):
                tags["GENRE"] = info["genre"]
        ev_add = store.append(
            "track.added",
            {
                "id": tid,
                "path": rel,
                "audio_hash": ahash,
                "source": {"type": "manual"},
                "tags": tags,
            },
            dry_run=dry_run,
        )
        planned_events.append(ev_add)
        added += 1

        if existing_same_hash:
            dup_ids = [existing_same_hash[0][0], tid]
            ev_dup = store.append(
                "dup.suspected",
                {"ids": dup_ids, "reason": "exact_audio_hash_match"},
                dry_run=dry_run,
            )
            planned_events.append(ev_dup)
            dups_flagged += 1
        elif fpcalc_path:
            fp = compute_chromaprint(abs_p, fpcalc_path=fpcalc_path)
            if fp:
                if fp in fp_index:
                    ev_dup = store.append(
                        "dup.suspected",
                        {"ids": [fp_index[fp], tid], "reason": "chromaprint_match"},
                        dry_run=dry_run,
                    )
                    planned_events.append(ev_dup)
                    dups_flagged += 1
                else:
                    fp_index[fp] = tid

        rec = {"path": rel, "audio_hash": ahash, "status": "active", "tags": tags}
        tracks_by_path[rel] = (tid, rec)
        tracks_by_hash.setdefault(ahash, []).append((tid, rec))

    return {
        "dry_run": dry_run,
        "scanned": len(disk_files),
        "added": added,
        "moved": moved,
        "skipped_idempotent": skipped,
        "duplicates_flagged": dups_flagged,
        "events_count": len(planned_events),
    }


def _remove_empty_masuk_dirs(root: Path, min_age_seconds: float = 60.0) -> int:
    """Hapus subfolder KOSONG di _MASUK/<sumber>/ (sisa unduhan Soulseek). Tidak pernah menyentuh file.

    os.rmdir hanya berhasil pada folder kosong, jadi folder yang masih berisi apa pun
    (termasuk file yang sedang disalin) selalu tetap ada. Folder sumber itu sendiri tidak dihapus.
    """
    removed = 0
    for source_type in ("soulseek", "browser", "manual"):
        src_dir = root / "_MASUK" / source_type
        if not src_dir.is_dir():
            continue
        for cur, dirs, files in os.walk(src_dir, topdown=False):
            p = Path(cur)
            if p == src_dir or files:
                continue
            try:
                # Folder yang baru dibuat (slskd sedang memindah unduhan) dibiarkan dulu.
                if time.time() - p.stat().st_mtime < min_age_seconds:
                    continue
                os.rmdir(p)
                removed += 1
            except OSError:
                pass
    return removed


def process_masuk(
    library_root: str | Path,
    device_id: str,
    dry_run: bool = True,
    ffprobe_path: Optional[str] = None,
    settle_seconds: float = 2.0,
) -> dict[str, Any]:
    """Proses file baru di _MASUK/{soulseek,browser,manual} -> place_dir (FILE LAGU/_BARU).

    - Default dry_run=True (hanya pratinjau).
    - File rusak -> dipindah atomik ke _KARANTINA/rusak (tidak pernah dihapus).
    - Nama bentrok -> tambah [6-hash] (S4, tidak pernah menimpa).
    - Duplikat hash -> tetap ditempatkan aman + ditandai dup.suspected (tidak dihapus).
    - File yang masih disalin (ukuran berubah / masih dibuka program lain) dilewati
      sebagai `skip_incomplete` dan dicoba lagi di siklus berikutnya.
    """
    root = Path(library_root).resolve()
    load_library_marker(root)
    scope = load_scope(root)
    store = EventStore(root, device_id)
    state = reconcile_events(store.read_all_events())

    known_by_hash: dict[str, str] = {}
    for tid, tr in state["tracks"].items():
        if tr["status"] == "active" and tr["audio_hash"]:
            known_by_hash.setdefault(tr["audio_hash"], tid)

    place_dir = root / Path(*scope.place_dir.split("/"))
    quarantine_rusak = root / "_KARANTINA" / "rusak"
    existing_in_place = [p.name for p in place_dir.iterdir() if p.is_file()] if place_dir.is_dir() else []

    placed = 0
    quarantined = 0
    dups_flagged = 0
    actions: list[dict[str, str]] = []

    candidates: list[tuple[str, Path]] = []
    for source_type in ("soulseek", "browser", "manual"):
        src_dir = root / "_MASUK" / source_type
        if not src_dir.is_dir():
            continue
        for cur, dirs, files in os.walk(src_dir):
            dirs.sort()
            for fn in sorted(files):
                src_p = Path(cur) / fn
                if src_p.suffix.lower() in AUDIO_EXTENSIONS:
                    candidates.append((source_type, src_p))

    ready, pending = _split_ready_files([p for _, p in candidates], settle_seconds)
    ready_set = set(ready)
    for p in pending:
        actions.append({"action": "skip_incomplete", "src": str(p)})

    for source_type, src_p in candidates:
        if src_p not in ready_set:
            continue
        info = probe_audio(src_p, ffprobe_path=ffprobe_path)
        if not info.get("ok"):
            q_name = format_filename_s4(
                "Corrupt", src_p.stem, "", src_p.suffix.lower(),
                compute_file_sha256(src_p),
                [p.name for p in quarantine_rusak.iterdir()] if quarantine_rusak.is_dir() else [],
            )
            q_dst = quarantine_rusak / q_name
            actions.append({"action": "quarantine_rusak", "src": str(src_p), "dst": str(q_dst), "reason": info.get("error", "")})
            if not dry_run:
                _atomic_copy_no_overwrite(src_p, q_dst)
                src_p.unlink()
            quarantined += 1
            continue

        ahash = compute_audio_hash(src_p)
        artist = info.get("artist", "")
        title = info.get("title", "")
        if not artist or not title:
            fa, ft = _parse_artist_title_from_filename(src_p.stem)
            artist = artist or fa
            title = title or ft

        new_name = format_filename_s4(artist, title, "", src_p.suffix.lower(), ahash, existing_in_place)
        existing_in_place.append(new_name)
        dst_p = place_dir / new_name
        rel_dst = f"{scope.place_dir}/{new_name}"
        actions.append({"action": "place", "src": str(src_p), "dst": rel_dst, "source": source_type})

        tid = str(uuid.uuid4())
        if not dry_run:
            _atomic_copy_no_overwrite(src_p, dst_p)
            src_p.unlink()
        tags = {"artist": artist, "title": title}
        if info.get("genre"):
            tags["GENRE"] = info["genre"]
        store.append(
            "track.added",
            {
                "id": tid,
                "path": rel_dst,
                "audio_hash": ahash,
                "source": {"type": source_type},
                "tags": tags,
            },
            dry_run=dry_run,
        )
        if ahash in known_by_hash:
            store.append(
                "dup.suspected",
                {"ids": [known_by_hash[ahash], tid], "reason": "exact_audio_hash_match"},
                dry_run=dry_run,
            )
            dups_flagged += 1
        else:
            known_by_hash[ahash] = tid
        placed += 1

    removed_dirs = 0 if dry_run else _remove_empty_masuk_dirs(root)

    return {
        "dry_run": dry_run,
        "placed": placed,
        "empty_dirs_removed": removed_dirs,
        "quarantined_rusak": quarantined,
        "duplicates_flagged": dups_flagged,
        "skipped_incomplete": len(pending),
        "actions": actions,
    }
