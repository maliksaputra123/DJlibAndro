"""S5/S6/AMD-008: Reconciler dan cache katalog SQLite lokal (di luar folder sinkron)."""

import contextlib
import json
import os
import sqlite3
from pathlib import Path
from typing import Any, Optional

from .events import EventStore, KNOWN_EVENT_TYPES
from .hlc import parse_hlc
from .marker import load_library_marker, resolve_rel_path
from .scope import load_scope


def default_catalog_db_path(library_id: str) -> Path:
    local_app = os.environ.get("LOCALAPPDATA") or str(Path.home() / "AppData" / "Local")
    return Path(local_app) / "djhub" / library_id / "catalog.db"


def _ensure_outside_library(library_root: Path, db_path: Path) -> None:
    try:
        db_path.resolve().relative_to(library_root.resolve())
        raise ValueError(
            f"DILARANG menaruh SQLite catalog.db di dalam folder library yang disinkron: {db_path}"
        )
    except ValueError as exc:
        if "DILARANG" in str(exc):
            raise


class CatalogDB:
    """Cache katalog SQLite lokal yang selalu dapat dibangun ulang (S6)."""

    def __init__(self, library_root: str | Path, db_path: Optional[str | Path] = None) -> None:
        self.library_root = Path(library_root).resolve()
        marker = load_library_marker(self.library_root)
        self.library_id = marker["library_id"]
        self.db_path = Path(db_path).resolve() if db_path else default_catalog_db_path(self.library_id)
        _ensure_outside_library(self.library_root, self.db_path)
        self.db_path.parent.mkdir(parents=True, exist_ok=True)
        self._init_schema()

    @contextlib.contextmanager
    def _connect(self):
        conn = sqlite3.connect(str(self.db_path))
        conn.row_factory = sqlite3.Row
        try:
            with conn:
                yield conn
        finally:
            conn.close()

    def _init_schema(self) -> None:
        with self._connect() as conn:
            conn.executescript(
                """
                CREATE TABLE IF NOT EXISTS tracks (
                    id TEXT PRIMARY KEY,
                    path TEXT NOT NULL,
                    audio_hash TEXT NOT NULL,
                    source_type TEXT NOT NULL,
                    source_url TEXT,
                    status TEXT NOT NULL DEFAULT 'active',
                    tags_json TEXT NOT NULL DEFAULT '{}'
                );
                CREATE TABLE IF NOT EXISTS crates (
                    crate_id TEXT PRIMARY KEY,
                    name TEXT NOT NULL
                );
                CREATE TABLE IF NOT EXISTS crate_tracks (
                    crate_id TEXT NOT NULL,
                    track_id TEXT NOT NULL,
                    PRIMARY KEY (crate_id, track_id)
                );
                CREATE TABLE IF NOT EXISTS duplicates (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    ids_json TEXT NOT NULL,
                    reason TEXT NOT NULL
                );
                CREATE TABLE IF NOT EXISTS source_links (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    track_id TEXT,
                    soundcloud_url TEXT NOT NULL,
                    link_status TEXT NOT NULL
                );
                """
            )

    def reset(self) -> None:
        with self._connect() as conn:
            conn.executescript(
                """
                DELETE FROM tracks;
                DELETE FROM crates;
                DELETE FROM crate_tracks;
                DELETE FROM duplicates;
                DELETE FROM source_links;
                """
            )

    def snapshot(self) -> dict[str, Any]:
        with self._connect() as conn:
            tracks = {
                r["id"]: {
                    "path": r["path"],
                    "audio_hash": r["audio_hash"],
                    "source_type": r["source_type"],
                    "source_url": r["source_url"],
                    "status": r["status"],
                    "tags": json.loads(r["tags_json"]),
                }
                for r in conn.execute("SELECT * FROM tracks ORDER BY id")
            }
            crates = {}
            for r in conn.execute("SELECT * FROM crates ORDER BY crate_id"):
                members = [
                    m["track_id"]
                    for m in conn.execute(
                        "SELECT track_id FROM crate_tracks WHERE crate_id = ? ORDER BY track_id",
                        (r["crate_id"],),
                    )
                ]
                crates[r["crate_id"]] = {"name": r["name"], "tracks": members}
            dups = [
                {"ids": json.loads(r["ids_json"]), "reason": r["reason"]}
                for r in conn.execute("SELECT ids_json, reason FROM duplicates ORDER BY id")
            ]
        return {"tracks": tracks, "crates": crates, "duplicates": dups}


def reconcile_events(events: list[dict[str, Any]]) -> dict[str, Any]:
    """Fungsi murni gabung event S5 (identik untuk uji kesesuaian Python & Kotlin)."""
    tracks: dict[str, dict[str, Any]] = {}
    tag_ts: dict[tuple[str, str], tuple[int, int, str]] = {}
    move_ts: dict[str, tuple[int, int, str]] = {}
    crate_names: dict[str, tuple[tuple[int, int, str], str]] = {}
    crate_ops: dict[str, dict[str, tuple[tuple[int, int, int], str]]] = {}
    duplicates: list[dict[str, Any]] = []
    seen_dup_keys: set[tuple[str, ...]] = set()
    source_links: list[dict[str, Any]] = []

    for ev in events:
        etype = ev.get("type", "")
        if etype not in KNOWN_EVENT_TYPES:
            # Forward compatibility (§10): abaikan tipe event tidak dikenal
            continue
        p = ev.get("payload") or {}
        ord_key = parse_hlc(ev["ts"])

        if etype == "track.added":
            tid = p["id"]
            if tid not in tracks:
                src = p.get("source") or {}
                tracks[tid] = {
                    "path": p["path"],
                    "audio_hash": p["audio_hash"],
                    "source_type": src.get("type", "manual"),
                    "source_url": src.get("url"),
                    "status": "active",
                    "tags": dict(p.get("tags") or {}),
                }
        elif etype == "track.tagged":
            tid, fld, val = p["id"], p["field"], p["value"]
            if tid not in tracks:
                tracks[tid] = {
                    "path": "",
                    "audio_hash": "",
                    "source_type": "manual",
                    "source_url": None,
                    "status": "active",
                    "tags": {},
                }
            k = (tid, fld)
            if k not in tag_ts or ord_key > tag_ts[k]:
                tag_ts[k] = ord_key
                tracks[tid]["tags"][fld] = val
        elif etype == "track.moved":
            tid, to_path = p["id"], p["to"]
            if tid in tracks and (tid not in move_ts or ord_key > move_ts[tid]):
                move_ts[tid] = ord_key
                tracks[tid]["path"] = to_path
        elif etype == "track.removed":
            tid = p["id"]
            if tid in tracks:
                tracks[tid]["status"] = "removed"
                if p.get("quarantine_path"):
                    tracks[tid]["path"] = p["quarantine_path"]
        elif etype == "source.linked":
            source_links.append(
                {
                    "track_id": p.get("id"),
                    "soundcloud_url": p["soundcloud_url"],
                    "link_status": p["link_status"],
                }
            )
        elif etype == "crate.set":
            cid, name = p["crate_id"], p["name"]
            if cid not in crate_names or ord_key > crate_names[cid][0]:
                crate_names[cid] = (ord_key, name)
        elif etype in ("crate.add", "crate.remove"):
            cid, tid = p["crate_id"], p["track_id"]
            ms, cnt, _ = ord_key
            # Add menang atas remove pada (ms, cnt) bersamaan
            eff = (ms, cnt, 1 if etype == "crate.add" else 0)
            cur = crate_ops.setdefault(cid, {})
            if tid not in cur or eff > cur[tid][0]:
                cur[tid] = (eff, etype)
        elif etype == "dup.suspected":
            ids_sorted = tuple(sorted(p.get("ids") or []))
            if len(ids_sorted) >= 2 and ids_sorted not in seen_dup_keys:
                seen_dup_keys.add(ids_sorted)
                duplicates.append({"ids": list(ids_sorted), "reason": p.get("reason", "")})

    crates_out: dict[str, dict[str, Any]] = {}
    all_cids = sorted(set(crate_names.keys()) | set(crate_ops.keys()))
    for cid in all_cids:
        cname = crate_names[cid][1] if cid in crate_names else cid
        members = sorted(
            [tid for tid, (_, tp) in crate_ops.get(cid, {}).items() if tp == "crate.add"]
        )
        crates_out[cid] = {"name": cname, "tracks": members}

    return {
        "tracks": tracks,
        "crates": crates_out,
        "duplicates": duplicates,
        "source_links": source_links,
    }


def reconcile_to_db(
    library_root: str | Path,
    device_id: str,
    db_path: Optional[str | Path] = None,
    rebuild: bool = True,
) -> dict[str, Any]:
    """Bangun/sinkronkan cache SQLite lokal dari semua event + cek missing di disk (AMD-008)."""
    root = Path(library_root).resolve()
    store = EventStore(root, device_id)
    events = store.read_all_events()
    state = reconcile_events(events)
    scope = load_scope(root)

    # AMD-008: file hilang dari scope -> tandai 'missing' di cache lokal SAJA, tanpa event/hapus
    missing_count = 0
    for tid, tr in state["tracks"].items():
        if tr["status"] != "active" or not tr["path"]:
            continue
        try:
            abs_p = resolve_rel_path(root, tr["path"])
        except Exception:
            tr["status"] = "missing"
            missing_count += 1
            continue
        if not abs_p.is_file() or not scope.is_in_scope(tr["path"]):
            tr["status"] = "missing"
            missing_count += 1

    db = CatalogDB(root, db_path=db_path)
    if rebuild:
        db.reset()
    with db._connect() as conn:
        for tid, tr in state["tracks"].items():
            conn.execute(
                """
                INSERT OR REPLACE INTO tracks (id, path, audio_hash, source_type, source_url, status, tags_json)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    tid,
                    tr["path"],
                    tr["audio_hash"],
                    tr["source_type"],
                    tr["source_url"],
                    tr["status"],
                    json.dumps(tr["tags"], ensure_ascii=False),
                ),
            )
        for cid, cr in state["crates"].items():
            conn.execute("INSERT OR REPLACE INTO crates (crate_id, name) VALUES (?, ?)", (cid, cr["name"]))
            for tid in cr["tracks"]:
                conn.execute(
                    "INSERT OR REPLACE INTO crate_tracks (crate_id, track_id) VALUES (?, ?)",
                    (cid, tid),
                )
        for dup in state["duplicates"]:
            conn.execute(
                "INSERT INTO duplicates (ids_json, reason) VALUES (?, ?)",
                (json.dumps(dup["ids"]), dup["reason"]),
            )
        for sl in state["source_links"]:
            conn.execute(
                "INSERT INTO source_links (track_id, soundcloud_url, link_status) VALUES (?, ?, ?)",
                (sl["track_id"], sl["soundcloud_url"], sl["link_status"]),
            )

    return {
        "events_read": len(events),
        "tracks_total": len(state["tracks"]),
        "tracks_missing": missing_count,
        "crates_total": len(state["crates"]),
        "duplicates_total": len(state["duplicates"]),
        "db_path": str(db.db_path),
    }
