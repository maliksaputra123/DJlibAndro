"""F8 (P7): Data dasbor Hub, hanya baca.

Isi: antrean masuk, karantina/duplikat, status sinkron (Syncthing), kesehatan HDD,
20 event terakhir, daftar perangkat, dan "stems siap X/Y".
Tidak ada yang ditulis ke library; API key Syncthing dibaca dari config lokal dan
tidak pernah dikembalikan atau dicetak.
"""

from __future__ import annotations

import json
import os
import shutil
import subprocess
import time
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Any, Callable, Optional

from .audit import _audio_files_in_scope
from .events import EventStore
from .exporters.vdj import scan_stems_status
from .hlc import parse_hlc
from .audio_hash import AUDIO_EXTENSIONS
from .marker import load_library_marker
from .reconciler import reconcile_events
from .soulseek_worker import find_pending_download_requests

SYNCTHING_FOLDER_ID = "dj-library-main"
SYNCTHING_URL = "http://127.0.0.1:8384"
MASUK_SOURCES = ("soulseek", "browser", "manual")


def default_syncthing_config() -> Path:
    local_app = os.environ.get("LOCALAPPDATA") or str(Path.home() / "AppData" / "Local")
    return Path(local_app) / "djhub" / "syncthing" / "config" / "config.xml"


def load_syncthing_api_key(config_path: Optional[Path] = None) -> Optional[str]:
    p = config_path or default_syncthing_config()
    try:
        node = ET.parse(p).getroot().find("gui/apikey")
    except (OSError, ET.ParseError):
        return None
    return node.text.strip() if node is not None and node.text else None


def _http_get_json(url: str, api_key: str) -> Any:
    req = urllib.request.Request(url, headers={"X-API-Key": api_key})
    with urllib.request.urlopen(req, timeout=4) as resp:
        return json.loads(resp.read().decode("utf-8"))


def _ms_to_iso(ms: int) -> str:
    return time.strftime("%Y-%m-%dT%H:%M:%S", time.localtime(ms / 1000))


def _event_summary(ev: dict[str, Any]) -> str:
    p = ev.get("payload") or {}
    t = ev.get("type", "")
    if t == "track.added":
        return p.get("path", "")
    if t == "track.tagged":
        return f"{p.get('field', '')} = {p.get('value', '')}"
    if t == "track.removed":
        return p.get("quarantine_path", "") or p.get("id", "")
    if t == "track.moved":
        return f"{p.get('from', '')} -> {p.get('to', '')}"
    if t == "source.linked":
        return p.get("soundcloud_url", "")
    if t == "download.requested":
        return p.get("query", "")
    if t == "download.done":
        return p.get("path", "")
    if t == "download.failed":
        return p.get("err", "")
    if t == "crate.set":
        return p.get("name", "")
    if t == "dup.suspected":
        return p.get("reason", "")
    return ""


def queue_section(root: Path, events: list[dict[str, Any]]) -> dict[str, Any]:
    by_source: dict[str, list[str]] = {}
    for src in MASUK_SOURCES:
        d = root / "_MASUK" / src
        files: list[str] = []
        if d.is_dir():
            for cur, dirs, fns in os.walk(d):
                dirs.sort()
                for fn in sorted(fns):
                    if Path(fn).suffix.lower() in AUDIO_EXTENSIONS:
                        files.append(str((Path(cur) / fn).relative_to(root)).replace("\\", "/"))
        by_source[src] = files
    pending = find_pending_download_requests(events)
    return {
        "masuk_files": sum(len(v) for v in by_source.values()),
        "by_source": {k: len(v) for k, v in by_source.items()},
        "files": [f for v in by_source.values() for f in v][:50],
        "soulseek_pending": len(pending),
        "soulseek_pending_queries": [p.get("query", "") for p in pending][:20],
    }


def quarantine_section(root: Path, state: dict[str, Any]) -> dict[str, Any]:
    folders: dict[str, int] = {}
    kroot = root / "_KARANTINA"
    if kroot.is_dir():
        for sub in sorted(p for p in kroot.iterdir() if p.is_dir()):
            folders[sub.name] = sum(len(fns) for _, _, fns in os.walk(sub))
    tracks = state["tracks"]
    dups = []
    for d in state["duplicates"]:
        dups.append(
            {
                "reason": d.get("reason", ""),
                "paths": [tracks[i]["path"] for i in d["ids"] if i in tracks],
            }
        )
    return {"karantina": folders, "karantina_total": sum(folders.values()), "duplicates": dups}


def sync_section(
    api_key: Optional[str],
    http_get: Callable[[str, str], Any] = _http_get_json,
    base_url: str = SYNCTHING_URL,
    folder_id: str = SYNCTHING_FOLDER_ID,
) -> dict[str, Any]:
    if not api_key:
        return {"ok": False, "message": "Syncthing config not found on this PC"}
    try:
        status = http_get(f"{base_url}/rest/db/status?folder={folder_id}", api_key)
        fstats = http_get(f"{base_url}/rest/stats/folder", api_key)
        dstats = http_get(f"{base_url}/rest/stats/device", api_key)
        conns = http_get(f"{base_url}/rest/system/connections", api_key)
        devcfg = http_get(f"{base_url}/rest/config/devices", api_key)
        myid = http_get(f"{base_url}/rest/system/status", api_key).get("myID")
    except Exception:
        return {"ok": False, "message": "Syncthing is not running or not reachable"}
    peers = []
    for d in devcfg:
        did = d.get("deviceID")
        if did == myid:
            continue
        peers.append(
            {
                "name": d.get("name") or (did or "")[:7],
                "connected": bool((conns.get("connections") or {}).get(did, {}).get("connected")),
                "last_seen": (dstats.get(did) or {}).get("lastSeen", ""),
            }
        )
    need = int(status.get("needFiles", 0) or 0)
    return {
        "ok": True,
        "state": status.get("state", ""),
        "need_files": need,
        "in_sync": need == 0 and status.get("state") == "idle",
        "global_files": status.get("globalFiles", 0),
        "last_scan": (fstats.get(folder_id) or {}).get("lastScan", ""),
        "last_file": ((fstats.get(folder_id) or {}).get("lastFile") or {}).get("filename", ""),
        "peers": peers,
    }


def _volume_health(root: Path) -> dict[str, Any]:
    drive = root.drive.rstrip(":")
    if os.name != "nt" or len(drive) != 1:
        return {}
    cmd = (
        f"Get-Volume -DriveLetter {drive} | Select-Object HealthStatus,OperationalStatus,FileSystemType "
        "| ConvertTo-Json -Compress"
    )
    try:
        out = subprocess.run(
            ["powershell", "-NoProfile", "-NonInteractive", "-Command", cmd],
            capture_output=True, text=True, timeout=15,
            creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0),
        )
        data = json.loads(out.stdout or "{}")
    except Exception:
        return {}
    health = data.get("HealthStatus")
    # Windows PowerShell 5.1 kadang mengembalikan enum sebagai angka (0 = Healthy).
    if isinstance(health, int):
        health = {0: "Healthy", 1: "Warning", 2: "Unhealthy"}.get(health, str(health))
    op = data.get("OperationalStatus")
    if isinstance(op, list):
        op = ", ".join(str(x) for x in op)
    return {"health": health or "", "operational": str(op or ""), "filesystem": data.get("FileSystemType", "")}


def disk_section(root: Path, volume_probe: Callable[[Path], dict[str, Any]] = _volume_health) -> dict[str, Any]:
    try:
        usage = shutil.disk_usage(root)
    except OSError:
        return {"ok": False, "message": "Library drive not reachable"}
    free_pct = round(usage.free * 100 / usage.total, 1) if usage.total else 0.0
    info = {
        "ok": True,
        "drive": root.drive or str(root),
        "total_gb": round(usage.total / 1e9, 1),
        "free_gb": round(usage.free / 1e9, 1),
        "free_pct": free_pct,
        "marker_ok": (root / ".djlib" / "library.json").is_file(),
    }
    info.update(volume_probe(root))
    if info.get("operational") not in (None, "", "OK"):
        info["advice"] = (
            "Windows flags this drive as needing a file system repair (often after an unsafe unplug). "
            "Songs are still readable; run a repair only after a verified backup."
        )
    warn = free_pct < 10 or not info["marker_ok"] or info.get("health") not in (None, "", "Healthy")
    info["warning"] = bool(warn)
    return info


def devices_section(root: Path, events: list[dict[str, Any]]) -> list[dict[str, Any]]:
    registered: dict[str, dict[str, Any]] = {}
    dj = root / "_HUB" / "devices.json"
    if dj.is_file():
        try:
            for d in json.loads(dj.read_text(encoding="utf-8")).get("devices", []):
                registered[d["device_id"]] = d
        except (ValueError, KeyError):
            pass
    last_ev: dict[str, tuple[int, int]] = {}
    counts: dict[str, int] = {}
    for ev in events:
        dev = ev.get("dev", "")
        counts[dev] = counts.get(dev, 0) + 1
        ms, cnt, _ = parse_hlc(ev["ts"])
        if dev not in last_ev or (ms, cnt) > last_ev[dev]:
            last_ev[dev] = (ms, cnt)
    out = []
    for dev in sorted(set(registered) | set(counts)):
        reg = registered.get(dev, {})
        out.append(
            {
                "device_id": dev,
                "name": reg.get("name", dev),
                "platform": reg.get("platform", ""),
                "registered": dev in registered,
                "events": counts.get(dev, 0),
                "last_event": _ms_to_iso(last_ev[dev][0]) if dev in last_ev else "",
            }
        )
    return out


def recent_events_section(events: list[dict[str, Any]], limit: int = 20) -> list[dict[str, Any]]:
    out = []
    for ev in reversed(events[-limit:]):
        ms, _, _ = parse_hlc(ev["ts"])
        out.append(
            {
                "time": _ms_to_iso(ms),
                "dev": ev.get("dev", ""),
                "type": ev.get("type", ""),
                "summary": _event_summary(ev),
            }
        )
    return out


def build_dashboard(
    library_root: str | Path,
    device_id: str = "pc_utama",
    syncthing_api_key: Optional[str] = None,
    sync_http_get: Callable[[str, str], Any] = _http_get_json,
    volume_probe: Callable[[Path], dict[str, Any]] = _volume_health,
    use_syncthing: bool = True,
) -> dict[str, Any]:
    root = Path(library_root).resolve()
    marker = load_library_marker(root)
    events = EventStore(root, device_id).read_all_events()
    state = reconcile_events(events)
    active = [t for t in state["tracks"].values() if t["status"] == "active"]
    linked = [s for s in state["source_links"] if s.get("track_id")]
    linked_urls = {s["soundcloud_url"] for s in linked}
    unlinked_urls = {s["soundcloud_url"] for s in state["source_links"]} - linked_urls
    if use_syncthing:
        key = syncthing_api_key if syncthing_api_key is not None else load_syncthing_api_key()
        sync = sync_section(key, http_get=sync_http_get)
    else:
        sync = {"ok": False, "message": "Sync check skipped"}
    stems = scan_stems_status(root, device_id)
    try:
        audio_files = len(_audio_files_in_scope(root))
    except OSError:
        audio_files = None
    return {
        "generated_at": time.strftime("%Y-%m-%dT%H:%M:%S"),
        "library": {
            "root": str(root),
            "library_id": marker.get("library_id", ""),
            "tracks_active": len(active),
            # Semua file audio dalam cakupan (termasuk folder lama yang belum diadopsi, AMD-008).
            "audio_files": audio_files,
            "soundcloud_links": len(linked_urls | unlinked_urls),
            "soundcloud_linked_to_track": len(linked_urls),
        },
        "queue": queue_section(root, events),
        "quarantine": quarantine_section(root, state),
        "sync": sync,
        "disk": disk_section(root, volume_probe=volume_probe),
        "recent_events": recent_events_section(events),
        "devices": devices_section(root, events),
        "stems": {k: stems[k] for k in ("ready", "total", "label")},
    }
