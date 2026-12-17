"""S4: Penamaan file baku (Artis - Judul (Mix).ext, maks 150 char, anti-timpa [6-hash])."""

import re
import unicodedata
from typing import Iterable

FORBIDDEN_RE = re.compile(r'[<>:"/\\|?*\x00-\x1f]')


def _clean_segment(text: str) -> str:
    s = unicodedata.normalize("NFC", text or "")
    s = FORBIDDEN_RE.sub(" ", s)
    s = re.sub(r"\s+", " ", s).strip(" .")
    return s


def format_filename_s4(
    artist: str,
    title: str,
    mix: str,
    ext: str,
    audio_hash: str,
    existing_names: Iterable[str] = (),
) -> str:
    """Bangun nama file sesuai Library Spec v1 S4 tanpa pernah menimpa file yang ada."""
    existing_set = {n.lower() for n in existing_names}
    a = _clean_segment(artist) or "Unknown Artist"
    t = _clean_segment(title) or "Untitled"
    m = _clean_segment(mix)
    ext_norm = ext if ext.startswith(".") else f".{ext}" if ext else ""

    base = f"{a} - {t} ({m})" if m else f"{a} - {t}"
    candidate = f"{base}{ext_norm}"
    if len(candidate) > 150:
        candidate = base[: 150 - len(ext_norm)].rstrip(" .") + ext_norm

    if candidate.lower() in existing_set:
        hash_hex = audio_hash.split(":", 1)[1] if ":" in audio_hash else audio_hash
        suffix = f" [{hash_hex[:6]}]"
        max_base = 150 - len(ext_norm) - len(suffix)
        candidate = base[:max_base].rstrip(" .") + suffix + ext_norm
        counter = 2
        while candidate.lower() in existing_set:
            suffix_n = f" [{hash_hex[:6]}-{counter}]"
            max_b2 = 150 - len(ext_norm) - len(suffix_n)
            candidate = base[:max_b2].rstrip(" .") + suffix_n + ext_norm
            counter += 1
    return candidate
