"""Jembatan cue djay -> VirtualDJ (R2b).

djay Pro menulis hot cue bernama ke USB OneLibrary (`PIONEER/USBANLZ/**/ANLZ0000.EXT`, tag PCO2).
VirtualDJ tidak mengambil cue itu dari OneLibrary, tetapi membaca cue dari tag berkas
"Serato Markers2" (opsi VDJ `getCuesFromTags`, bawaan "for new files").

Modul ini:
1. membaca cue dari berkas analisis USB (hanya baca),
2. mencocokkan lagu USB ke lagu library lewat payload-hash p1 (S3), bukan nama,
3. menulis tag GEOB "Serato Markers2" ke berkas TUJUAN yang diminta (default dry-run).
   Hanya tag ID3 yang ditambah; isi audio dijaga dan dicek ulang (payload-hash sama).
Tidak pernah menulis database VirtualDJ, djay, atau USB.
"""

from __future__ import annotations

import base64
import os
import shutil
import struct
from pathlib import Path
from typing import Any, Optional

from .audio_hash import compute_audio_hash

# Warna hot cue Serato bawaan (A..H) agar tampil rapi di VirtualDJ.
CUE_COLORS = [b"\xcc\x00\x00", b"\xcc\x44\x00", b"\x00\x00\xcc", b"\xcc\xcc\x00",
              b"\x00\xcc\x00", b"\xcc\x00\xcc", b"\x00\xcc\xcc", b"\x88\x00\xcc"]


# ------------------------------------------------------------------ baca USB (ANLZ)

def _tags(data: bytes):
    i = struct.unpack(">I", data[4:8])[0]
    while i + 12 <= len(data):
        tag = data[i:i + 4]
        hl, tl = struct.unpack(">II", data[i + 4:i + 12])
        if tl <= 0:
            break
        yield tag, i, hl, tl
        i += tl


def read_anlz_ext(path: str | Path) -> dict[str, Any]:
    """Path lagu di USB (PPTH) + hot cue bernama (PCO2) dari satu ANLZ0000.EXT."""
    d = Path(path).read_bytes()
    usb_path = ""
    cues: list[dict[str, Any]] = []
    for tag, i, hl, tl in _tags(d):
        if tag == b"PPTH":
            n = struct.unpack(">I", d[i + 12:i + 16])[0]
            usb_path = d[i + 16:i + 16 + n].decode("utf-16-be", "replace").rstrip("\x00")
        elif tag == b"PCO2" and struct.unpack(">I", d[i + 12:i + 16])[0] == 1:  # 1 = hot cue
            j = i + hl
            while j < i + tl and d[j:j + 4] == b"PCP2":
                _, el = struct.unpack(">II", d[j + 4:j + 12])
                hot = struct.unpack(">I", d[j + 12:j + 16])[0]
                ms = struct.unpack(">I", d[j + 20:j + 24])[0]
                cl = struct.unpack(">I", d[j + 40:j + 44])[0]
                name = d[j + 44:j + 44 + cl].decode("utf-16-be", "replace").rstrip("\x00") if cl else ""
                if hot:
                    cues.append({"index": hot - 1, "ms": ms, "name": name})
                j += el
    cues.sort(key=lambda c: c["index"])
    return {"usb_path": usb_path, "cues": cues}


def scan_usb_cues(usb_root: str | Path) -> list[dict[str, Any]]:
    """Semua lagu di USB yang punya hot cue, dengan path berkas lagunya di USB."""
    root = Path(usb_root)
    out = []
    for ext in sorted((root / "PIONEER" / "USBANLZ").glob("*/*/ANLZ0000.EXT")):
        info = read_anlz_ext(ext)
        if not info["cues"] or not info["usb_path"]:
            continue
        song = root / info["usb_path"].lstrip("/\\")
        out.append({"usb_file": str(song), "exists": song.is_file(), "cues": info["cues"], "anlz": str(ext)})
    return out


# ------------------------------------------------------------------ tulis Serato Markers2

def serato_markers2(cues: list[dict[str, Any]]) -> bytes:
    """Isi GEOB 'Serato Markers2' (format terdokumentasi Holzhaus/serato-tags)."""
    payload = b"\x01\x01"
    for c in cues:
        idx = int(c["index"])
        if not 0 <= idx <= 7:
            continue
        body = (b"\x00" + bytes([idx]) + struct.pack(">I", int(c["ms"])) + b"\x00"
                + CUE_COLORS[idx] + b"\x00\x00" + c.get("name", "").encode("utf-8") + b"\x00")
        payload += b"CUE\x00" + struct.pack(">I", len(body)) + body
    payload += b"\x00"
    b64 = base64.b64encode(payload).rstrip(b"=")
    b64 = b"\n".join(b64[k:k + 72] for k in range(0, len(b64), 72))
    data = b"\x01\x01" + b64 + b"\x00"
    return data.ljust(470, b"\x00")


def write_cues_mp3(path: str | Path, cues: list[dict[str, Any]]) -> None:
    """Tambah/ganti hanya frame GEOB 'Serato Markers2'. Tulis ke salinan .tmp lalu ganti atomik."""
    from mutagen.id3 import GEOB, ID3, ID3NoHeaderError

    p = Path(path)
    before = compute_audio_hash(p)
    tmp = p.with_name(f".{p.stem}.cuetmp{p.suffix}")
    shutil.copy2(p, tmp)
    try:
        try:
            tags = ID3(tmp)
        except ID3NoHeaderError:
            tags = ID3()
        tags.delall("GEOB:Serato Markers2")
        tags.add(GEOB(encoding=0, mime="application/octet-stream", desc="Serato Markers2",
                      data=serato_markers2(cues)))
        tags.save(tmp, v2_version=4)
        if compute_audio_hash(tmp) != before:
            raise RuntimeError("Isi audio berubah saat menulis tag; dibatalkan")
        os.replace(tmp, p)
    finally:
        if tmp.exists():
            tmp.unlink()


def bridge_cues(
    usb_root: str | Path,
    targets: list[str | Path],
    dry_run: bool = True,
    overwrite: bool = False,
) -> dict[str, Any]:
    """Cocokkan lagu USB (cue djay) ke berkas tujuan lewat payload-hash, lalu tulis tag Serato.
    `overwrite=False`: lagu yang sudah punya tag 'Serato Markers2' dilewati."""
    from mutagen.id3 import ID3, ID3NoHeaderError

    usb = scan_usb_cues(usb_root)
    by_hash: dict[str, dict[str, Any]] = {}
    for u in usb:
        if u["exists"]:
            try:
                by_hash[compute_audio_hash(u["usb_file"])] = u
            except Exception:
                continue
    actions = []
    for t in targets:
        tp = Path(t)
        row: dict[str, Any] = {"file": str(tp)}
        if tp.suffix.lower() != ".mp3":
            row["action"] = "skip_format"  # ponytail: MP3 dulu; WAV/AIFF/FLAC butuh chunk ID3/Vorbis sendiri
        else:
            try:
                h = compute_audio_hash(tp)
            except Exception:
                h = ""
            src = by_hash.get(h)
            if not src:
                row["action"] = "no_djay_cues"
            else:
                try:
                    has = bool(ID3(tp).getall("GEOB:Serato Markers2"))
                except ID3NoHeaderError:
                    has = False
                row["cues"] = [f"{chr(65 + c['index'])} {c['ms'] / 1000:.1f}s {c['name']}" for c in src["cues"]]
                if has and not overwrite:
                    row["action"] = "skip_has_cues"
                elif dry_run:
                    row["action"] = "would_write"
                else:
                    write_cues_mp3(tp, src["cues"])
                    row["action"] = "written"
        actions.append(row)
    return {"ok": True, "dry_run": dry_run, "usb_tracks_with_cues": len(usb), "matched_usb": len(by_hash),
            "actions": actions}
