"""F8 (P7): Tautkan link SoundCloud (`source.linked` tanpa id) ke lagu di katalog.

Lagu SoundCloud diunduh lewat gerbang gratis di browser, lalu masuk library lewat
`_MASUK\\browser` (PC) atau Downloads (HP). Modul ini mencocokkan slug judul di URL
SoundCloud dengan artis/judul lagu katalog, lalu menulis `source.linked` baru yang
berisi `id` lagu. Hanya menambah event; file lagu tidak disentuh. Default dry-run.
Cocok hanya bila tepat satu lagu memenuhi syarat (tidak menebak bila ragu).
"""

from __future__ import annotations

import re
import unicodedata
from pathlib import Path
from typing import Any
from urllib.parse import urlparse

from .events import EventStore
from .marker import load_library_marker
from .reconciler import reconcile_events

VALID_LINK_STATUS = {"alive", "dead", "blocked", "unknown"}
# Kata yang sering ada di slug/nama tapi tidak membedakan lagu.
STOPWORDS = {
    "feat", "ft", "featuring", "original", "mix", "extended", "edit", "radio",
    "free", "download", "dl", "the", "and", "x", "vs", "prod", "official",
}
MIN_TOKENS = 2


def _tokens(text: str) -> set[str]:
    norm = unicodedata.normalize("NFKD", text.lower())
    norm = "".join(c for c in norm if not unicodedata.combining(c))
    return {
        t for t in re.split(r"[^a-z0-9]+", norm)
        if t and t not in STOPWORDS and not t.isdigit() and len(t) > 1
    }


def slug_tokens(soundcloud_url: str) -> tuple[set[str], set[str]]:
    """(token judul dari slug lagu, token nama pengunggah)."""
    parts = [p for p in urlparse(soundcloud_url).path.split("/") if p]
    if len(parts) < 2:
        return set(), set()
    return _tokens(parts[1].replace("-", " ")), _tokens(parts[0].replace("-", " "))


def _track_tokens(track: dict[str, Any]) -> set[str]:
    tags = track.get("tags") or {}
    name = Path(track.get("path", "")).stem
    return _tokens(" ".join([tags.get("artist", ""), tags.get("title", ""), name]))


def match_url(soundcloud_url: str, tracks: dict[str, dict[str, Any]]) -> tuple[str | None, str]:
    title_tok, user_tok = slug_tokens(soundcloud_url)
    if len(title_tok) < MIN_TOKENS:
        return None, "slug_too_short"
    cands = [
        tid for tid, tr in tracks.items()
        if tr.get("status") == "active" and title_tok <= _track_tokens(tr)
    ]
    if len(cands) > 1 and user_tok:
        narrowed = [tid for tid in cands if user_tok & _track_tokens(tracks[tid])]
        if narrowed:
            cands = narrowed
    if len(cands) == 1:
        return cands[0], "matched"
    return None, "ambiguous" if cands else "no_match"


def link_sources(library_root: str | Path, device_id: str, dry_run: bool = True) -> dict[str, Any]:
    root = Path(library_root).resolve()
    load_library_marker(root)
    store = EventStore(root, device_id)
    state = reconcile_events(store.read_all_events())

    linked_urls = {s["soundcloud_url"] for s in state["source_links"] if s.get("track_id")}
    last_status: dict[str, str] = {}
    for s in state["source_links"]:
        st = s.get("link_status")
        last_status[s["soundcloud_url"]] = st if st in VALID_LINK_STATUS else "unknown"

    results = []
    linked = 0
    for url in sorted(set(last_status) - linked_urls):
        tid, why = match_url(url, state["tracks"])
        item = {"soundcloud_url": url, "result": why}
        if tid:
            item["track_id"] = tid
            item["path"] = state["tracks"][tid]["path"]
            store.append(
                "source.linked",
                {"id": tid, "soundcloud_url": url, "link_status": last_status[url]},
                dry_run=dry_run,
            )
            linked += 1
        results.append(item)
    return {
        "dry_run": dry_run,
        "unlinked_checked": len(results),
        "linked": linked,
        "already_linked": len(linked_urls),
        "results": results,
    }
