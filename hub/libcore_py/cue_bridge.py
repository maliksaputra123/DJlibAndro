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


def _open_tags(path: Path):
    """Tag ID3 untuk MP3 atau chunk ID3 di WAV/AIFF (tempat Serato menyimpan cue)."""
    from mutagen.id3 import ID3, ID3NoHeaderError

    ext = path.suffix.lower()
    if ext == ".mp3":
        try:
            return ID3(path), lambda t: t.save(path, v2_version=4)
        except ID3NoHeaderError:
            return ID3(), lambda t: t.save(path, v2_version=4)
    if ext in (".wav", ".aif", ".aiff"):
        from mutagen import File

        f = File(path)
        if f.tags is None:
            f.add_tags()
        return f.tags, lambda t: f.save()
    raise ValueError(f"format {ext} belum didukung")


def read_markers2(path: str | Path) -> Optional[bytes]:
    try:
        tags, _ = _open_tags(Path(path))
    except Exception:
        return None
    frames = tags.getall("GEOB:Serato Markers2")
    return frames[0].data if frames else None


def write_cues(path: str | Path, cues: list[dict[str, Any]]) -> bytes:
    """Tambah/ganti hanya frame GEOB 'Serato Markers2'. Tulis ke salinan sementara, cek audio, ganti atomik."""
    from mutagen.id3 import GEOB

    p = Path(path)
    data = serato_markers2(cues)
    before = compute_audio_hash(p)
    tmp = p.with_name(f".{p.stem}.cuetmp{p.suffix}")
    shutil.copy2(p, tmp)
    try:
        tags, save = _open_tags(tmp)
        tags.delall("GEOB:Serato Markers2")
        tags.add(GEOB(encoding=0, mime="application/octet-stream", desc="Serato Markers2", data=data))
        save(tags)
        if compute_audio_hash(tmp) != before:
            raise RuntimeError("Isi audio berubah saat menulis tag; dibatalkan")
        os.replace(tmp, p)
    finally:
        if tmp.exists():
            tmp.unlink()
    return data


write_cues_mp3 = write_cues  # nama lama


# ------------------------------------------------------------------ baca database djay (hanya baca, dari salinan)

class _Tsaf:
    """Pembaca minimal format serialisasi TSAF djay (YapDatabase blob). Hanya yang dibutuhkan untuk cue."""

    def __init__(self, b: bytes):
        self.b, self.i, self.strs = b, 20, []

    def _al(self, n: int) -> None:
        self.i += (-self.i) % n

    def _num(self, fmt: str, n: int):
        self._al(n)
        v = struct.unpack(fmt, self.b[self.i:self.i + n])[0]
        self.i += n
        return v

    def _cstr(self) -> str:
        j = self.b.index(b"\x00", self.i)
        v = self.b[self.i:j].decode("utf-8", "replace")
        self.i = j + 1
        self.strs.append(v)
        return v

    def val(self):
        t = self.b[self.i]
        self.i += 1
        if t == 0x08:
            return self._cstr()
        if t == 0x21:  # URL: teks + basis (nil)
            v = self.val()
            self.val()
            return v
        if t == 0x05:
            k = self.b[self.i]
            self.i += 1
            return self.strs[k] if k < len(self.strs) else None
        if t == 0x02:  # rujukan objek; tidak dibutuhkan
            self.i += 1
            return None
        if t == 0x00:
            return None
        if 0x2C <= t <= 0x3F:
            return t - 0x2C
        if t == 0x0F:
            v = self.b[self.i]
            self.i += 1
            return v
        if t == 0x10:
            return self._num("<h", 2)
        if t == 0x11:
            return self._num("<i", 4)
        if t == 0x12:
            return self._num("<q", 8)
        if t == 0x13:
            return self._num("<f", 4)
        if t == 0x14:
            return self._num("<d", 8)
        if t == 0x15:
            n = self._num("<I", 4)
            v = self.b[self.i:self.i + n]
            self.i += n
            return v
        if t in (0x0A, 0x0B):
            return [self.val() for _ in range(self._num("<I", 4))]
        if t == 0x2B:
            o = {"_class": self.val()}
            while self.b[self.i] != 0:
                v = self.val()
                o[self.val()] = v
            self.i += 1
            return o
        raise ValueError(f"TSAF tipe {t:#x} di {self.i - 1}")


def djay_db_path() -> Path:
    return Path.home() / "Music" / "djay" / "djay Media Library" / "MediaLibrary.db"


def read_djay_cues(db: str | Path | None = None) -> list[dict[str, Any]]:
    """Hot cue tiap lagu lokal di library djay. Database disalin dulu ke folder sementara; aslinya tidak dibuka."""
    import sqlite3
    import tempfile
    from urllib.parse import unquote, urlparse

    src = Path(db) if db else djay_db_path()
    if not src.is_file():
        return []
    with tempfile.TemporaryDirectory() as td:
        for suf in ("", "-wal", "-shm"):
            f = Path(str(src) + suf)
            if f.is_file():
                shutil.copy2(f, Path(td) / (src.name + suf))
        con = sqlite3.connect(Path(td) / src.name)
        try:
            rows = {}
            for col in ("mediaItemUserData", "localMediaItemLocations"):
                for key, data in con.execute("select key, data from database2 where collection=?", (col,)):
                    try:
                        rows.setdefault(key, {})[col] = _Tsaf(data).val()
                    except Exception:
                        continue
        finally:
            con.close()
    out = []
    for key, r in rows.items():
        loc, ud = r.get("localMediaItemLocations") or {}, r.get("mediaItemUserData") or {}
        files = []
        for uri in loc.get("sourceURIs") or []:
            if isinstance(uri, str) and uri.startswith("file:"):
                path = unquote(urlparse(uri).path if "%5C" not in uri else uri[len("file:///"):])
                files.append(path.lstrip("/") if len(path) > 2 and path[2] == ":" else path)
        cues = []
        for c in ud.get("cuePoints") or []:
            if isinstance(c, dict) and isinstance(c.get("time"), float) and isinstance(c.get("number"), int):
                if 1 <= c["number"] <= 8:
                    name = c.get("comment") if isinstance(c.get("comment"), str) else ""
                    cues.append({"index": c["number"] - 1, "ms": max(0, round(c["time"] * 1000)), "name": name})
        if files and cues:
            out.append({"uuid": key, "files": files, "cues": sorted(cues, key=lambda c: c["index"])})
    return out


def sync_djay_cues(
    root: str | Path,
    dry_run: bool = True,
    db: str | Path | None = None,
    state_dir: str | Path | None = None,
) -> dict[str, Any]:
    """Pasang cue djay ke file lagu di library (MP3/WAV/AIFF) sebagai tag Serato Markers2.
    Tag milik pihak lain (Serato/rekordbox lama) tidak pernah ditimpa; tag yang dulu ditulis Hub diperbarui
    bila cue di djay berubah. Catatan tag Hub: `%LOCALAPPDATA%\\djhub\\djay-cues.json`."""
    import hashlib
    import json

    from .services import local_state_dir

    root = Path(root).resolve()
    state_file = Path(state_dir or local_state_dir()) / "djay-cues.json"
    try:
        state = json.loads(state_file.read_text(encoding="utf-8"))
    except (OSError, ValueError):
        state = {}
    sha = lambda b: hashlib.sha256(b).hexdigest()
    actions = []
    for item in read_djay_cues(db):
        for f in item["files"]:
            p = Path(f)
            try:
                rel = p.resolve().relative_to(root).as_posix()
            except (ValueError, OSError):
                continue  # di luar library (mis. flashdisk lama)
            row: dict[str, Any] = {"file": rel, "cues": len(item["cues"])}
            if not p.is_file():
                row["action"] = "missing"
            elif p.suffix.lower() not in (".mp3", ".wav", ".aif", ".aiff"):
                row["action"] = "skip_format"  # ponytail: FLAC/M4A pakai wadah tag lain; tambah bila dibutuhkan
            else:
                want = serato_markers2(item["cues"])
                have = read_markers2(p)
                if have == want:
                    row["action"] = "up_to_date"
                    state.setdefault(rel, sha(have))  # isinya sama dengan versi Hub: boleh diperbarui nanti
                elif have is not None and state.get(rel) != sha(have):
                    row["action"] = "skip_foreign_cues"
                elif dry_run:
                    row["action"] = "would_write"
                else:
                    try:
                        state[rel] = sha(write_cues(p, item["cues"]))
                        row["action"] = "written"
                    except Exception as e:  # file sedang dipakai, dll.: coba lagi siklus berikutnya
                        row["action"] = "error"
                        row["error"] = str(e)[:200]
            actions.append(row)
    if not dry_run and any(a["action"] in ("written", "up_to_date") for a in actions):
        state_file.parent.mkdir(parents=True, exist_ok=True)
        tmp = state_file.with_name(state_file.name + ".tmp")
        tmp.write_text(json.dumps(state, indent=1, ensure_ascii=False), encoding="utf-8")
        os.replace(tmp, state_file)
    count = lambda k: sum(1 for a in actions if a["action"] == k)
    return {"ok": True, "dry_run": dry_run, "tracks": len(actions), "written": count("written"),
            "would_write": count("would_write"), "up_to_date": count("up_to_date"),
            "skip_foreign_cues": count("skip_foreign_cues"), "errors": count("error"), "actions": actions}


def djay_db_stamp(db: str | Path | None = None) -> tuple:
    """Penanda perubahan database djay (mtime+ukuran db dan wal) untuk watcher."""
    src = Path(db) if db else djay_db_path()
    out = []
    for suf in ("", "-wal"):
        try:
            st = Path(str(src) + suf).stat()
            out.append((st.st_mtime_ns, st.st_size))
        except OSError:
            out.append(None)
    return tuple(out)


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
                    write_cues(tp, src["cues"])
                    row["action"] = "written"
        actions.append(row)
    return {"ok": True, "dry_run": dry_run, "usb_tracks_with_cues": len(usb), "matched_usb": len(by_hash),
            "actions": actions}
