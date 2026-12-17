"""S3: Identitas audio berbasis payload hash SHA-256 (bebas tag), ffprobe, dan opsional fpcalc."""

import hashlib
import json
import os
import shutil
import struct
import subprocess
from pathlib import Path
from typing import Optional

AUDIO_EXTENSIONS = {
    ".mp3", ".flac", ".wav", ".aiff", ".aif", ".m4a", ".ogg", ".opus", ".aac", ".wma"
}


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
    return h.hexdigest()


def _mp3_payload_bounds(fp, size: int) -> tuple[int, int]:
    start = 0
    end = size
    fp.seek(0)
    hdr = fp.read(10)
    if len(hdr) == 10 and hdr[:3] == b"ID3":
        # Synchsafe 28-bit integer
        tag_size = (
            ((hdr[6] & 0x7F) << 21)
            | ((hdr[7] & 0x7F) << 14)
            | ((hdr[8] & 0x7F) << 7)
            | (hdr[9] & 0x7F)
        )
        footer = 10 if (hdr[5] & 0x10) else 0
        start = min(size, 10 + tag_size + footer)
    # Strip trailing ID3v1 (128 bytes)
    if end - start >= 128:
        fp.seek(end - 128)
        if fp.read(3) == b"TAG":
            end -= 128
    # Strip trailing APEv2 tag if present
    if end - start >= 32:
        fp.seek(end - 32)
        ape = fp.read(32)
        if ape[:8] == b"APETAGEX":
            ape_size = struct.unpack("<I", ape[12:16])[0]
            ape_flags = struct.unpack("<I", ape[20:24])[0]
            has_header = 32 if (ape_flags & (1 << 31)) else 0
            total_ape = ape_size + has_header
            if end - total_ape >= start:
                end -= total_ape
    return start, end


def _flac_payload_bounds(fp, size: int) -> tuple[int, int]:
    fp.seek(0)
    if fp.read(4) != b"fLaC":
        return 0, size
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
            return min(pos, size), size
    return 0, size


def _wav_payload_bounds(fp, size: int) -> tuple[int, int]:
    fp.seek(0)
    riff = fp.read(12)
    if len(riff) < 12 or riff[:4] != b"RIFF" or riff[8:12] != b"WAVE":
        return 0, size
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
            return data_start, min(data_start + clen, size)
        pos = data_start + clen + (clen % 2)
    return 0, size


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
            break
        if atype == b"mdat":
            return pos + hdr_len, min(pos + alen, size)
        pos += alen
    return 0, size


def compute_audio_hash(file_path: str | Path) -> str:
    """Hitung SHA-256 (64-hex) atas byte payload audio tanpa terpengaruh perubahan tag."""
    p = Path(file_path)
    size = p.stat().st_size
    ext = p.suffix.lower()
    with p.open("rb") as fp:
        if ext == ".mp3":
            s, e = _mp3_payload_bounds(fp, size)
        elif ext == ".flac":
            s, e = _flac_payload_bounds(fp, size)
        elif ext == ".wav":
            s, e = _wav_payload_bounds(fp, size)
        elif ext in (".m4a", ".mp4"):
            s, e = _m4a_payload_bounds(fp, size)
        else:
            s, e = 0, size
        if e <= s:
            s, e = 0, size
        return _hash_range(fp, s, e)


def compute_file_sha256(file_path: str | Path) -> str:
    """Hitung SHA-256 seluruh file (untuk verifikasi backup)."""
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
