"""Plugin exporters/vdj (Fase P6, F7, AMD-010, AMD-014, AMD-017).

- Menulis MyTag (GENRE -> Genre; ENERGY/VOCAL/STATUS -> Comment blok [DJHUB: ...])
  tanpa menyentuh BPM/Key/cover/chunk lain, dengan tulis atomik + verifikasi payload-hash p1.
- Ekspor crate ke .m3u8 dan .vdjfolder berpath relatif.
- Ekspor M3U "Siapkan Stems" & status dasbor "stems siap X/Y" (AMD-010).
"""

from __future__ import annotations

import os
import re
import shutil
import struct
from pathlib import Path
from typing import Any, Optional
from xml.etree import ElementTree as ET

from ..audio_hash import compute_audio_hash
from ..events import EventStore
from ..marker import resolve_rel_path
from ..naming import FORBIDDEN_RE
from ..reconciler import reconcile_events

DJHUB_BLOCK_RE = re.compile(r"\[DJHUB:[^\]]*\]")
DEFAULT_EXPORT_DIR = "_CRATES"
DEFAULT_STEMS_DIR = "_STEMS"
PREPARE_STEMS_FILENAME = "Siapkan Stems.m3u8"


def _atomic_write_text(path: Path, text: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    tmp = path.with_name(f".{path.name}.tmp")
    tmp.write_text(text, encoding="utf-8", newline="\n")
    os.replace(tmp, path)


def _safe_crate_filename(name: str, fallback: str) -> str:
    cleaned = FORBIDDEN_RE.sub(" ", (name or "").strip())
    cleaned = re.sub(r"\s+", " ", cleaned).strip(" .")
    if not cleaned:
        cleaned = fallback
    return cleaned[:100]


def format_mytag_comment(
    existing_comment: str | None,
    energy: str | None = None,
    vocal: str | None = None,
    status: str | None = None,
) -> str:
    """Bangun/perbarui blok [DJHUB: E=... | V=... | S=...] di Comment tanpa menghapus komentar lama."""
    parts: list[str] = []
    if energy and energy.strip():
        parts.append(f"E={energy.strip()}")
    if vocal and vocal.strip():
        parts.append(f"V={vocal.strip()}")
    if status and status.strip():
        parts.append(f"S={status.strip()}")

    base = (existing_comment or "").strip()
    if not parts:
        return base

    block = f"[DJHUB: {' | '.join(parts)}]"
    if DJHUB_BLOCK_RE.search(base):
        return DJHUB_BLOCK_RE.sub(block, base, count=1).strip()
    if base:
        return f"{base} {block}"
    return block


def _merge_wav_list_info(wav_path: Path, genre: str | None, comment: str | None) -> None:
    """AMD-014/AMD-017: Tulis IGNR (genre) & ICMT (comment) di RIFF LIST/INFO tanpa merusak chunk lain."""
    raw = wav_path.read_bytes()
    if len(raw) < 12 or raw[:4] != b"RIFF" or raw[8:12] != b"WAVE":
        raise ValueError(f"Bukan file RIFF WAVE valid: {wav_path}")

    chunks: list[tuple[bytes, bytes]] = []
    pos = 12
    n = len(raw)
    while pos + 8 <= n:
        cid = raw[pos : pos + 4]
        clen = struct.unpack("<I", raw[pos + 4 : pos + 8])[0]
        end = pos + 8 + clen
        if end > n:
            raise ValueError(f"Chunk WAV terpotong pada offset {pos}: {wav_path}")
        chunks.append((cid, raw[pos + 8 : end]))
        pos = end + (clen & 1)

    updates: dict[bytes, bytes] = {}
    if genre is not None and genre.strip():
        updates[b"IGNR"] = genre.strip().encode("utf-8") + b"\x00"
    if comment is not None and comment.strip():
        updates[b"ICMT"] = comment.strip().encode("utf-8") + b"\x00"
    if not updates:
        return

    def _build_info_chunk(existing_subchunks: list[tuple[bytes, bytes]]) -> bytes:
        merged: list[tuple[bytes, bytes]] = []
        seen: set[bytes] = set()
        for sid, sdata in existing_subchunks:
            if sid in updates:
                if sid not in seen:
                    merged.append((sid, updates[sid]))
                    seen.add(sid)
            else:
                merged.append((sid, sdata))
        for sid, sdata in updates.items():
            if sid not in seen:
                merged.append((sid, sdata))
        out = bytearray(b"INFO")
        for sid, sdata in merged:
            out.extend(sid)
            out.extend(struct.pack("<I", len(sdata)))
            out.extend(sdata)
            if len(sdata) & 1:
                out.append(0)
        return bytes(out)

    info_updated = False
    new_chunks: list[tuple[bytes, bytes]] = []
    for cid, cdata in chunks:
        if cid == b"LIST" and len(cdata) >= 4 and cdata[:4] == b"INFO" and not info_updated:
            subchunks: list[tuple[bytes, bytes]] = []
            sp = 4
            cn = len(cdata)
            while sp + 8 <= cn:
                sid = cdata[sp : sp + 4]
                slen = struct.unpack("<I", cdata[sp + 4 : sp + 8])[0]
                send = sp + 8 + slen
                if send > cn:
                    break
                subchunks.append((sid, cdata[sp + 8 : send]))
                sp = send + (slen & 1)
            new_chunks.append((b"LIST", _build_info_chunk(subchunks)))
            info_updated = True
        else:
            new_chunks.append((cid, cdata))

    if not info_updated:
        new_chunks.append((b"LIST", _build_info_chunk([])))

    body = bytearray(b"WAVE")
    for cid, cdata in new_chunks:
        body.extend(cid)
        body.extend(struct.pack("<I", len(cdata)))
        body.extend(cdata)
        if len(cdata) & 1:
            body.append(0)

    out_bytes = b"RIFF" + struct.pack("<I", len(body)) + bytes(body)
    wav_path.write_bytes(out_bytes)


def _read_existing_comment(audio_path: Path, ext: str) -> str:
    import mutagen
    from mutagen.id3 import ID3NoHeaderError

    if ext in (".mp3", ".aiff", ".aif", ".wav"):
        f = mutagen.File(str(audio_path))
        if f is not None and f.tags is not None:
            for k in list(f.tags.keys()):
                if k.startswith("COMM"):
                    val = f.tags[k]
                    if hasattr(val, "text") and val.text:
                        return str(val.text[0])
        if ext == ".wav":
            # Cek RIFF LIST/INFO ICMT sebagai fallback baca komentar WAV
            raw = audio_path.read_bytes()
            pos = 12
            while pos + 8 <= len(raw):
                cid = raw[pos : pos + 4]
                clen = struct.unpack("<I", raw[pos + 4 : pos + 8])[0]
                cdata = raw[pos + 8 : pos + 8 + clen]
                if cid == b"LIST" and cdata[:4] == b"INFO":
                    sp = 4
                    while sp + 8 <= len(cdata):
                        sid = cdata[sp : sp + 4]
                        slen = struct.unpack("<I", cdata[sp + 4 : sp + 8])[0]
                        if sid == b"ICMT":
                            return cdata[sp + 8 : sp + 8 + slen].rstrip(b"\x00").decode("utf-8", errors="replace")
                        sp += 8 + slen + (slen & 1)
                pos += 8 + clen + (clen & 1)
        return ""
    if ext == ".flac":
        f = mutagen.File(str(audio_path))
        if f is not None and f.tags is not None and "comment" in f.tags:
            return str(f.tags["comment"][0])
        return ""
    if ext == ".m4a":
        f = mutagen.File(str(audio_path))
        if f is not None and f.tags is not None and "\xa9cmt" in f.tags:
            return str(f.tags["\xa9cmt"][0])
        return ""
    return ""


def write_mytag(
    audio_path: str | Path,
    genre: str | None = None,
    energy: str | None = None,
    vocal: str | None = None,
    status: str | None = None,
    dry_run: bool = True,
) -> dict[str, Any]:
    """Tulis MyTag (GENRE + Comment [DJHUB: ...]) secara atomik tanpa menyentuh BPM/Key/tag lain."""
    from mutagen.aiff import AIFF
    from mutagen.flac import FLAC
    from mutagen.id3 import COMM, TCON
    from mutagen.mp3 import MP3
    from mutagen.mp4 import MP4
    from mutagen.wave import WAVE

    src = Path(audio_path).resolve()
    ext = src.suffix.lower()
    if ext not in {".mp3", ".wav", ".flac", ".aiff", ".aif", ".m4a"}:
        return {"ok": False, "path": str(src), "error": f"Format tidak didukung: {ext}"}

    hash_before = compute_audio_hash(src)
    existing_comment = _read_existing_comment(src, ext)
    new_comment = format_mytag_comment(existing_comment, energy=energy, vocal=vocal, status=status)
    has_comment_update = bool(energy or vocal or status)
    has_genre_update = bool(genre and genre.strip())

    if not has_genre_update and not has_comment_update:
        return {"ok": True, "path": str(src), "dry_run": dry_run, "changed": False, "audio_hash": hash_before}

    if dry_run:
        return {
            "ok": True,
            "path": str(src),
            "dry_run": True,
            "changed": True,
            "genre": genre.strip() if has_genre_update else None,
            "comment": new_comment if has_comment_update else existing_comment,
            "audio_hash": hash_before,
        }

    tmp = src.with_name(f".{src.stem}.djhub_tmp{ext}")
    shutil.copy2(src, tmp)
    try:
        if ext == ".mp3":
            audio = MP3(str(tmp))
            if audio.tags is None:
                audio.add_tags()
            if has_genre_update:
                audio.tags.delall("TCON")
                audio.tags.add(TCON(encoding=3, text=[genre.strip()]))
            if has_comment_update:
                audio.tags.delall("COMM")
                audio.tags.add(COMM(encoding=3, lang="eng", desc="", text=[new_comment]))
            audio.save(v2_version=3)
        elif ext in (".aiff", ".aif"):
            audio = AIFF(str(tmp))
            if audio.tags is None:
                audio.add_tags()
            if has_genre_update:
                audio.tags.delall("TCON")
                audio.tags.add(TCON(encoding=3, text=[genre.strip()]))
            if has_comment_update:
                audio.tags.delall("COMM")
                audio.tags.add(COMM(encoding=3, lang="eng", desc="", text=[new_comment]))
            audio.save()
        elif ext == ".wav":
            audio = WAVE(str(tmp))
            if audio.tags is None:
                audio.add_tags()
            if has_genre_update:
                audio.tags.delall("TCON")
                audio.tags.add(TCON(encoding=3, text=[genre.strip()]))
            if has_comment_update:
                audio.tags.delall("COMM")
                audio.tags.add(COMM(encoding=3, lang="eng", desc="", text=[new_comment]))
            audio.save()
            # AMD-014 + AMD-017: tulis juga ke RIFF LIST/INFO (IGNR & ICMT) sambil mengawetkan chunk lain
            _merge_wav_list_info(
                tmp,
                genre=genre.strip() if has_genre_update else None,
                comment=new_comment if has_comment_update else None,
            )
        elif ext == ".flac":
            audio = FLAC(str(tmp))
            if has_genre_update:
                audio["genre"] = [genre.strip()]
            if has_comment_update:
                audio["comment"] = [new_comment]
            audio.save()
        elif ext == ".m4a":
            audio = MP4(str(tmp))
            if audio.tags is None:
                audio.add_tags()
            if has_genre_update:
                audio.tags["\xa9gen"] = [genre.strip()]
            if has_comment_update:
                audio.tags["\xa9cmt"] = [new_comment]
            audio.save()

        hash_after = compute_audio_hash(tmp)
        if hash_after != hash_before:
            raise RuntimeError(
                f"Payload-hash berubah setelah tulis tag ({hash_before} != {hash_after}); dibatalkan demi keamanan."
            )
        os.replace(tmp, src)
        return {
            "ok": True,
            "path": str(src),
            "dry_run": False,
            "changed": True,
            "genre": genre.strip() if has_genre_update else None,
            "comment": new_comment if has_comment_update else existing_comment,
            "audio_hash": hash_after,
        }
    finally:
        if tmp.exists():
            try:
                tmp.unlink()
            except OSError:
                pass


def _relative_entry_path(export_dir: Path, abs_track_path: Path) -> str:
    """Path relatif bergaya Windows backslash tanpa pemisah campur (teruji di VDJ 2026, AMD-019)."""
    rel = os.path.relpath(abs_track_path, start=export_dir)
    return rel.replace("/", "\\")


def _render_m3u8(rel_paths: list[str]) -> str:
    lines = ["#EXTM3U"]
    lines.extend(rel_paths)
    return "\n".join(lines) + "\n"


def _render_vdjfolder(entries: list[tuple[str, int]]) -> str:
    root = ET.Element("VirtualFolder", {"noDuplicates": "yes"})
    for rp, size_bytes in entries:
        ET.SubElement(root, "song", {"path": rp, "size": str(size_bytes)})
    ET.indent(root, space="  ")
    return '<?xml version="1.0" encoding="UTF-8"?>\n' + ET.tostring(root, encoding="unicode") + "\n"


def _load_active_state(library_root: Path, device_id: str = "pc_utama") -> dict[str, Any]:
    store = EventStore(library_root, device_id)
    events = store.read_all_events()
    return reconcile_events(events)


def export_crates_vdj(
    library_root: str | Path,
    device_id: str = "pc_utama",
    out_dir: Optional[str | Path] = None,
    dry_run: bool = True,
) -> dict[str, Any]:
    """Ekspor crate sesuai Opsi A (AMD-020): <out_dir>/<Nama>.vdjfolder & <out_dir>/m3u8/<Nama>.m3u8."""
    root = Path(library_root).resolve()
    export_dir = Path(out_dir).resolve() if out_dir else (root / DEFAULT_EXPORT_DIR).resolve()
    m3u_dir = export_dir / "m3u8"
    state = _load_active_state(root, device_id)
    tracks = state["tracks"]
    crates = state["crates"]

    exported: list[dict[str, Any]] = []
    used_names: set[str] = set()
    for cid, cr in crates.items():
        base = _safe_crate_filename(cr.get("name", ""), cid)
        key = base.lower()
        if key in used_names:
            base = f"{base}_{cid[:6]}"
        used_names.add(base.lower())

        m3u_entries: list[str] = []
        vdj_entries: list[tuple[str, int]] = []
        for tid in cr.get("tracks", []):
            tr = tracks.get(tid)
            if not tr or tr.get("status") != "active" or not tr.get("path"):
                continue
            abs_p = resolve_rel_path(root, tr["path"])
            if abs_p.is_file():
                vdj_entries.append((_relative_entry_path(export_dir, abs_p), abs_p.stat().st_size))
                m3u_entries.append(_relative_entry_path(m3u_dir, abs_p))

        m3u_path = m3u_dir / f"{base}.m3u8"
        vdj_path = export_dir / f"{base}.vdjfolder"
        if not dry_run:
            _atomic_write_text(vdj_path, _render_vdjfolder(vdj_entries))
            _atomic_write_text(m3u_path, _render_m3u8(m3u_entries))

        exported.append(
            {
                "crate_id": cid,
                "name": cr.get("name", cid),
                "track_count": len(vdj_entries),
                "vdjfolder": str(vdj_path),
                "m3u8": str(m3u_path),
            }
        )

    return {
        "ok": True,
        "dry_run": dry_run,
        "export_dir": str(export_dir),
        "m3u8_dir": str(m3u_dir),
        "crates_exported": len(exported),
        "crates": exported,
    }


def _collect_stem_keys(stems_dir: Path) -> tuple[set[str], int]:
    """Kumpulkan kunci pencocokan .vdjstems secara rekursif (flat maupun subfolder hash VDJ)."""
    keys: set[str] = set()
    count = 0
    if not stems_dir.is_dir():
        return keys, 0
    for p in stems_dir.rglob("*.vdjstems"):
        if not p.is_file():
            continue
        count += 1
        name_low = p.name.lower()
        # Contoh: "Track.mp3.vdjstems" -> cocok dengan "track.mp3" dan "track"
        if name_low.endswith(".vdjstems"):
            without_ext = name_low[: -len(".vdjstems")]
            keys.add(without_ext)
            stem_only = Path(without_ext).stem.lower()
            if stem_only:
                keys.add(stem_only)
    return keys, count


def scan_stems_status(
    library_root: str | Path,
    device_id: str = "pc_utama",
    stems_dir: Optional[str | Path] = None,
) -> dict[str, Any]:
    """AMD-010: Hitung metrik dasbor 'stems siap X/Y' dan daftar lagu tanpa stem."""
    root = Path(library_root).resolve()
    sdir = Path(stems_dir).resolve() if stems_dir else (root / DEFAULT_STEMS_DIR).resolve()
    state = _load_active_state(root, device_id)
    stem_keys, stem_files_found = _collect_stem_keys(sdir)

    total = 0
    ready = 0
    missing_rel_paths: list[str] = []

    for tid, tr in sorted(state["tracks"].items()):
        if tr.get("status") != "active" or not tr.get("path"):
            continue
        abs_p = resolve_rel_path(root, tr["path"])
        if not abs_p.is_file():
            continue
        total += 1
        fname_low = abs_p.name.lower()
        stem_low = abs_p.stem.lower()
        if fname_low in stem_keys or stem_low in stem_keys:
            ready += 1
        else:
            missing_rel_paths.append(tr["path"])

    return {
        "ok": True,
        "stems_dir": str(sdir),
        "stem_files_found": stem_files_found,
        "ready": ready,
        "total": total,
        "missing_count": len(missing_rel_paths),
        "label": f"stems siap {ready}/{total}",
        "missing_tracks": missing_rel_paths,
    }


def export_prepare_stems_m3u(
    library_root: str | Path,
    device_id: str = "pc_utama",
    out_dir: Optional[str | Path] = None,
    stems_dir: Optional[str | Path] = None,
    dry_run: bool = True,
) -> dict[str, Any]:
    """AMD-010: Buat M3U 'Siapkan Stems.m3u8' berpath relatif berisi lagu yang belum punya stem."""
    root = Path(library_root).resolve()
    export_dir = Path(out_dir).resolve() if out_dir else (root / DEFAULT_EXPORT_DIR).resolve()
    status = scan_stems_status(root, device_id=device_id, stems_dir=stems_dir)

    rel_entries = [
        _relative_entry_path(export_dir, resolve_rel_path(root, rp))
        for rp in status["missing_tracks"]
    ]
    m3u_path = export_dir / PREPARE_STEMS_FILENAME
    if not dry_run:
        _atomic_write_text(m3u_path, _render_m3u8(rel_entries))

    return {
        "ok": True,
        "dry_run": dry_run,
        "m3u8": str(m3u_path),
        "tracks_to_prepare": len(rel_entries),
        "stems_label": status["label"],
        "ready": status["ready"],
        "total": status["total"],
    }


def apply_mytags_from_events(
    library_root: str | Path,
    device_id: str = "pc_utama",
    dry_run: bool = True,
) -> dict[str, Any]:
    """Terapkan MyTag dari event log ke file audio yang memiliki tag (default dry-run)."""
    root = Path(library_root).resolve()
    state = _load_active_state(root, device_id)
    results: list[dict[str, Any]] = []
    updated = 0
    errors = 0
    for tid, tr in sorted(state["tracks"].items()):
        if tr.get("status") != "active" or not tr.get("path"):
            continue
        tags = tr.get("tags") or {}
        g = tags.get("GENRE")
        e = tags.get("ENERGY")
        v = tags.get("VOCAL")
        s = tags.get("STATUS")
        if not any(x and str(x).strip() for x in (g, e, v, s)):
            continue
        abs_p = resolve_rel_path(root, tr["path"])
        if not abs_p.is_file():
            continue
        res = write_mytag(abs_p, genre=g, energy=e, vocal=v, status=s, dry_run=dry_run)
        results.append(res)
        if res.get("ok"):
            if res.get("changed"):
                updated += 1
        else:
            errors += 1
    return {
        "ok": errors == 0,
        "dry_run": dry_run,
        "tracks_processed": len(results),
        "tracks_updated": updated,
        "errors": errors,
        "results": results,
    }
