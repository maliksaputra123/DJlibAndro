"""S3 / AMD-009: Payload-hash bertanda versi ('p1:<64-hex>') tanpa ffmpeg, ffprobe, dan opsional fpcalc.

Format terdefinisi: .mp3, .wav, .flac, .aiff/.aif, .m4a.
Format tanpa definisi (atau kontainer tidak valid): raise UnsupportedAudioFormatError (DILARANG fallback ke hash seluruh file).
"""

import hashlib
import json
import os
import shutil
import struct
import subprocess
from pathlib import Path
from typing import Optional

PAYLOAD_HASH_VERSION = "p1"
SUPPORTED_PAYLOAD_EXTENSIONS = {".mp3", ".wav", ".flac", ".aiff", ".aif", ".m4a"}
AUDIO_EXTENSIONS = SUPPORTED_PAYLOAD_EXTENSIONS | {".ogg", ".opus", ".aac", ".wma"}


class UnsupportedAudioFormatError(ValueError):
    """Format audio tidak memiliki definisi payload-hash S3 atau kontainer tidak valid."""


def _hash_range(fp, start: int, end: int) -> str:
    h = hashlib.sha256()
    fp.seek(start)
    remaining = max(0, end - start)
    while remaining > 0:
        chunk = fp.read(min(1024 * 1024, remaining))
        if not chunk:
            break
        h.update(chunk)
        remaining -= len(chunk)
    return f"{PAYLOAD_HASH_VERSION}:{h.hexdigest()}"


def _mp3_payload_bounds(fp, size: int) -> tuple[int, int]:
    start = 0
    end = size
    # Skip one or more leading ID3v2 headers
    while start + 10 <= end:
        fp.seek(start)
        hdr = fp.read(10)
        if len(hdr) < 10 or hdr[:3] != b"ID3":
            break
        tag_size = (
            ((hdr[6] & 0x7F) << 21)
            | ((hdr[7] & 0x7F) << 14)
            | ((hdr[8] & 0x7F) << 7)
            | (hdr[9] & 0x7F)
        )
        footer = 10 if (hdr[5] & 0x10) else 0
        nxt = start + 10 + tag_size + footer
        if nxt > end:
            raise UnsupportedAudioFormatError("Header ID3v2 MP3 melebihi ukuran file")
        start = nxt

    # Strip trailing ID3v1 (128 bytes) and/or APEv2 footer in any order
    changed = True
    while changed:
        changed = False
        if end - start >= 128:
            fp.seek(end - 128)
            if fp.read(3) == b"TAG":
                end -= 128
                changed = True
        if end - start >= 32:
            fp.seek(end - 32)
            ape = fp.read(32)
            if ape[:8] == b"APETAGEX":
                ape_size = struct.unpack("<I", ape[12:16])[0]
                ape_flags = struct.unpack("<I", ape[20:24])[0]
                has_header = 32 if (ape_flags & (1 << 31)) else 0
                total_ape = ape_size + has_header
                if total_ape > 0 and end - total_ape >= start:
                    end -= total_ape
                    changed = True

    if end <= start:
        raise UnsupportedAudioFormatError("Payload audio MP3 kosong")
    return start, end


def _flac_payload_bounds(fp, size: int) -> tuple[int, int]:
    fp.seek(0)
    if fp.read(4) != b"fLaC":
        raise UnsupportedAudioFormatError("Header magic fLaC tidak valid")
    pos = 4
    while pos + 4 <= size:
        fp.seek(pos)
        bh = fp.read(4)
        if len(bh) < 4:
            break
        is_last = bool(bh[0] & 0x80)
        blen = (bh[1] << 16) | (bh[2] << 8) | bh[3]
        pos += 4 + blen
        if is_last:
            if pos >= size:
                raise UnsupportedAudioFormatError("Payload audio FLAC kosong")
            return pos, size
    raise UnsupportedAudioFormatError("Blok metadata terakhir FLAC tidak ditemukan")


def _wav_payload_bounds(fp, size: int) -> tuple[int, int]:
    fp.seek(0)
    riff = fp.read(12)
    if len(riff) < 12 or riff[:4] != b"RIFF" or riff[8:12] != b"WAVE":
        raise UnsupportedAudioFormatError("Header RIFF/WAVE tidak valid")
    pos = 12
    while pos + 8 <= size:
        fp.seek(pos)
        ch = fp.read(8)
        if len(ch) < 8:
            break
        cid = ch[:4]
        clen = struct.unpack("<I", ch[4:8])[0]
        data_start = pos + 8
        if cid == b"data":
            data_end = min(data_start + clen, size)
            if data_end <= data_start:
                raise UnsupportedAudioFormatError("Chunk data WAV kosong")
            return data_start, data_end
        pos = data_start + clen + (clen % 2)
    raise UnsupportedAudioFormatError("Chunk 'data' WAV tidak ditemukan")


def _aiff_payload_bounds(fp, size: int) -> tuple[int, int]:
    fp.seek(0)
    hdr = fp.read(12)
    if len(hdr) < 12 or hdr[:4] != b"FORM" or hdr[8:12] not in (b"AIFF", b"AIFC"):
        raise UnsupportedAudioFormatError("Header FORM/AIFF tidak valid")
    pos = 12
    while pos + 8 <= size:
        fp.seek(pos)
        ch = fp.read(8)
        if len(ch) < 8:
            break
        cid = ch[:4]
        clen = struct.unpack(">I", ch[4:8])[0]
        chunk_start = pos + 8
        if cid == b"SSND":
            if clen <= 8:
                raise UnsupportedAudioFormatError("Chunk SSND AIFF terlalu pendek")
            data_start = chunk_start + 8  # skip offset (4B) + blockSize (4B)
            data_end = min(chunk_start + clen, size)
            if data_end <= data_start:
                raise UnsupportedAudioFormatError("Payload audio SSND AIFF kosong")
            return data_start, data_end
        pos = chunk_start + clen + (clen % 2)
    raise UnsupportedAudioFormatError("Chunk 'SSND' AIFF tidak ditemukan")


def _m4a_payload_bounds(fp, size: int) -> tuple[int, int]:
    pos = 0
    while pos + 8 <= size:
        fp.seek(pos)
        ah = fp.read(8)
        if len(ah) < 8:
            break
        alen = struct.unpack(">I", ah[:4])[0]
        atype = ah[4:8]
        hdr_len = 8
        if alen == 1 and pos + 16 <= size:
            alen = struct.unpack(">Q", fp.read(8))[0]
            hdr_len = 16
        elif alen == 0:
            alen = size - pos
        if alen < hdr_len:
            raise UnsupportedAudioFormatError("Ukuran atom M4A tidak valid")
        if atype == b"mdat":
            data_start = pos + hdr_len
            data_end = min(pos + alen, size)
            if data_end <= data_start:
                raise UnsupportedAudioFormatError("Atom mdat M4A kosong")
            return data_start, data_end
        pos += alen
    raise UnsupportedAudioFormatError("Atom 'mdat' M4A tidak ditemukan")


def compute_audio_hash(file_path: str | Path) -> str:
    """Hitung payload-hash bertanda versi 'p1:<64-hex>' (AMD-009). DILARANG fallback ke hash seluruh file."""
    p = Path(file_path)
    ext = p.suffix.lower()
    if ext not in SUPPORTED_PAYLOAD_EXTENSIONS:
        raise UnsupportedAudioFormatError(
            f"Format '{ext or '(tanpa ekstensi)'}' belum memiliki definisi payload-hash S3 (didukung: {sorted(SUPPORTED_PAYLOAD_EXTENSIONS)})"
        )
    size = p.stat().st_size
    with p.open("rb") as fp:
        if ext == ".mp3":
            s, e = _mp3_payload_bounds(fp, size)
        elif ext == ".flac":
            s, e = _flac_payload_bounds(fp, size)
        elif ext == ".wav":
            s, e = _wav_payload_bounds(fp, size)
        elif ext in (".aiff", ".aif"):
            s, e = _aiff_payload_bounds(fp, size)
        elif ext == ".m4a":
            s, e = _m4a_payload_bounds(fp, size)
        else:
            raise UnsupportedAudioFormatError(f"Format tidak didukung: {ext}")
        return _hash_range(fp, s, e)


def compute_file_sha256(file_path: str | Path) -> str:
    """Hitung SHA-256 seluruh file (khusus verifikasi backup & nama karantina file rusak)."""
    h = hashlib.sha256()
    with open(file_path, "rb") as fp:
        for chunk in iter(lambda: fp.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def find_ffprobe() -> Optional[str]:
    found = shutil.which("ffprobe")
    if found:
        return found
    candidate = Path.home() / "AppData" / "Local" / "Microsoft" / "WindowsApps" / "ffprobe.exe"
    return str(candidate) if candidate.is_file() else None


def probe_audio(file_path: str | Path, ffprobe_path: Optional[str] = None) -> dict:
    """Validasi audio dan ambil tag dasar via ffprobe."""
    ffp = ffprobe_path or find_ffprobe()
    if not ffp:
        return {"ok": False, "error": "ffprobe tidak ditemukan"}
    cmd = [
        ffp, "-v", "error",
        "-select_streams", "a:0",
        "-show_entries", "stream=codec_name,bit_rate,sample_rate:format=duration:format_tags=artist,title,ARTIST,TITLE,genre,GENRE",
        "-of", "json",
        str(file_path),
    ]
    r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=20)
    if r.returncode != 0:
        return {"ok": False, "error": r.stderr.strip() or f"ffprobe exit {r.returncode}"}
    try:
        data = json.loads(r.stdout)
    except json.JSONDecodeError as exc:
        return {"ok": False, "error": f"JSON ffprobe rusak: {exc}"}
    streams = data.get("streams") or []
    if not streams:
        return {"ok": False, "error": "Tidak ada stream audio valid"}
    fmt = data.get("format") or {}
    raw_tags = {k.lower(): v for k, v in (fmt.get("tags") or {}).items()}
    return {
        "ok": True,
        "codec": streams[0].get("codec_name", ""),
        "bit_rate": streams[0].get("bit_rate", ""),
        "sample_rate": streams[0].get("sample_rate", ""),
        "duration": fmt.get("duration", ""),
        "artist": raw_tags.get("artist", "").strip(),
        "title": raw_tags.get("title", "").strip(),
        "genre": raw_tags.get("genre", "").strip(),
    }


def compute_chromaprint(file_path: str | Path, fpcalc_path: Optional[str] = None) -> Optional[str]:
    """Hitung fingerprint Chromaprint bila fpcalc tersedia."""
    fp = fpcalc_path or shutil.which("fpcalc")
    if not fp or not os.path.isfile(fp):
        return None
    r = subprocess.run([fp, "-json", str(file_path)], capture_output=True, text=True, timeout=30)
    if r.returncode != 0:
        return None
    try:
        return json.loads(r.stdout).get("fingerprint")
    except Exception:
        return None
