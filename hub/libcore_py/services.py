"""Layanan latar PC (Hub Watcher, Syncthing, slskd): cek status & nyalakan.

Semua status lokal disimpan di %LOCALAPPDATA%\\djhub (tidak pernah di library / tidak disinkron).
Menyalakan layanan memakai skrip VBS Startup yang sudah ada; skrip itu sendiri menolak
jalan dua kali, dan modul ini juga tidak menyalakan layanan yang sudah sehat.
Teks `detail`/`fix` tampil di UI DJ Crate, jadi berbahasa Inggris.
"""

from __future__ import annotations

import json
from datetime import datetime
import os
import socket
import subprocess
import time
import urllib.request
from pathlib import Path
from typing import Any, Callable, Optional

SLSKD_URL = "http://127.0.0.1:5030"
SLSKD_PORT = 5030
SYNCTHING_URL = "http://127.0.0.1:8384"
HEARTBEAT_NAME = "watcher-status.json"
# Watcher berjalan tiap 10 dtk; satu siklus bisa lama saat ada lagu besar. 120 dtk = toleransi aman.
HEARTBEAT_STALE_SECONDS = 120

SERVICES = ("watcher", "syncthing", "slskd")
LABELS = {"watcher": "Hub Watcher", "syncthing": "Syncthing (phone sync)", "slskd": "Soulseek (slskd)"}


def local_state_dir() -> Path:
    base = os.environ.get("LOCALAPPDATA") or str(Path.home() / "AppData" / "Local")
    return Path(base) / "djhub"


def start_scripts(state_dir: Optional[Path] = None) -> dict[str, Path]:
    d = state_dir or local_state_dir()
    return {
        "watcher": d / "start-hub-watcher-hidden.vbs",
        "syncthing": d / "syncthing" / "start-syncthing-hidden.vbs",
        "slskd": d / "slskd" / "start-slskd-hidden.vbs",
    }


def startup_folder() -> Path:
    base = os.environ.get("APPDATA") or str(Path.home() / "AppData" / "Roaming")
    return Path(base) / "Microsoft" / "Windows" / "Start Menu" / "Programs" / "Startup"


# ---------------------------------------------------------------- watcher heartbeat

def write_watcher_heartbeat(info: dict[str, Any], state_dir: Optional[Path] = None) -> Path:
    d = state_dir or local_state_dir()
    d.mkdir(parents=True, exist_ok=True)
    p = d / HEARTBEAT_NAME
    data = {"pid": os.getpid(), "updated_at": time.time(), **info}
    tmp = p.with_suffix(".tmp")
    tmp.write_text(json.dumps(data, ensure_ascii=False), encoding="utf-8")
    os.replace(tmp, p)
    return p


LIBRARY_HEARTBEAT_INTERVAL = 300  # detik; jarang agar Syncthing tidak sibuk


def library_heartbeat_path(root: Path, device_id: str) -> Path:
    """`_HUB/log/pc-<device_id>.json`: hanya perangkat pemilik yang menulis (seperti event log S5)."""
    return Path(root) / "_HUB" / "log" / f"pc-{device_id}.json"


def write_library_heartbeat(
    root: Path, device_id: str, now: Optional[float] = None, min_interval: float = LIBRARY_HEARTBEAT_INTERVAL
) -> bool:
    """Detak PC di folder sinkron (R1 saran H3): HP menampilkan 'terakhir sinkron dengan PC'.
    Ditulis paling sering tiap `min_interval` detik. True bila ditulis."""
    now = time.time() if now is None else now
    p = library_heartbeat_path(root, device_id)
    try:
        old = json.loads(p.read_text(encoding="utf-8"))
        if now - float(old.get("unix_ms", 0)) / 1000 < min_interval:
            return False
    except (OSError, ValueError, TypeError):
        pass
    p.parent.mkdir(parents=True, exist_ok=True)
    data = {
        "device_id": device_id,
        "time": datetime.fromtimestamp(now).astimezone().isoformat(timespec="seconds"),
        "unix_ms": int(now * 1000),
    }
    tmp = p.with_name(f".{p.name}.tmp")
    tmp.write_text(json.dumps(data), encoding="utf-8")
    os.replace(tmp, p)
    return True


def read_watcher_heartbeat(state_dir: Optional[Path] = None) -> Optional[dict[str, Any]]:
    p = (state_dir or local_state_dir()) / HEARTBEAT_NAME
    try:
        return json.loads(p.read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return None


# ---------------------------------------------------------------- probes

def _http_ok(url: str, timeout: float = 3.0) -> bool:
    try:
        with urllib.request.urlopen(url, timeout=timeout) as resp:
            return 200 <= resp.status < 300
    except Exception:
        return False


def _fmt_age(seconds: float) -> str:
    s = int(max(0, seconds))
    if s < 90:
        return f"{s} s ago"
    if s < 5400:
        return f"{s // 60} min ago"
    return f"{s // 3600} h ago"


def watcher_status(state_dir: Optional[Path] = None, now: Optional[float] = None) -> dict[str, Any]:
    hb = read_watcher_heartbeat(state_dir)
    now = now if now is not None else time.time()
    if not hb:
        return {"running": False, "detail": "Has not reported yet", "fix": "Press Start, or sign out and in to Windows."}
    age = now - float(hb.get("updated_at", 0))
    running = age <= HEARTBEAT_STALE_SECONDS
    mode = "live" if hb.get("apply") else "preview only (dry-run)"
    detail = f"Last check {_fmt_age(age)}, {mode}"
    if hb.get("last_placed"):
        detail += f", {hb['last_placed']} song(s) added in the last cycle"
    out = {"running": running, "detail": detail, "last_seen_seconds": int(age), "apply": bool(hb.get("apply"))}
    if not running:
        out["fix"] = "The watcher stopped. Press Start."
    elif not hb.get("apply"):
        out["fix"] = "Watcher runs in preview mode, so new songs are not moved. Restart it with --apply."
    return out


def syncthing_status(http_ok: Callable[[str], bool] = _http_ok) -> dict[str, Any]:
    ok = http_ok(f"{SYNCTHING_URL}/rest/noauth/health")
    if ok:
        return {"running": True, "detail": "Running on this PC"}
    return {"running": False, "detail": "Not running", "fix": "Press Start. Without it the phone does not receive new songs."}


def slskd_status(http_ok: Callable[[str], bool] = _http_ok) -> dict[str, Any]:
    ok = http_ok(f"{SLSKD_URL}/health")
    if ok:
        return {"running": True, "detail": "Running on this PC, port 5030"}
    return {"running": False, "detail": "Not running", "fix": "Press Start. Soulseek search from the phone needs it."}


def service_status(
    state_dir: Optional[Path] = None,
    http_ok: Callable[[str], bool] = _http_ok,
) -> list[dict[str, Any]]:
    scripts = start_scripts(state_dir)
    rows = [
        {"id": "watcher", **watcher_status(state_dir)},
        {"id": "syncthing", **syncthing_status(http_ok)},
        {"id": "slskd", **slskd_status(http_ok)},
    ]
    for r in rows:
        r["label"] = LABELS[r["id"]]
        r["can_start"] = scripts[r["id"]].is_file()
    return rows


def start_service(
    name: str,
    state_dir: Optional[Path] = None,
    runner: Optional[Callable[[list[str]], Any]] = None,
    http_ok: Callable[[str], bool] = _http_ok,
) -> dict[str, Any]:
    """Nyalakan satu layanan lewat skrip VBS Startup-nya (tidak pernah menjalankan dua kali)."""
    if name not in SERVICES:
        return {"ok": False, "error": "Unknown service"}
    current = {r["id"]: r for r in service_status(state_dir, http_ok)}[name]
    if current["running"]:
        return {"ok": True, "already_running": True}
    script = start_scripts(state_dir)[name]
    if not script.is_file():
        return {"ok": False, "error": f"Start script not found for {LABELS[name]}. Run the setup again."}
    cmd = ["wscript.exe", "//B", str(script)]
    if runner is not None:
        runner(cmd)
    else:
        subprocess.Popen(cmd, cwd=str(script.parent), creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0))
    return {"ok": True, "started": True}


def autostart_status(folder: Optional[Path] = None) -> dict[str, bool]:
    f = folder or startup_folder()
    return {
        "watcher": (f / "DJHub-Watcher.lnk").is_file(),
        "syncthing": (f / "DJHub-Syncthing.lnk").is_file(),
        "slskd": (f / "DJHub-Slskd.lnk").is_file(),
    }


# ---------------------------------------------------------------- phone connection

def lan_addresses() -> list[str]:
    """Alamat IPv4 privat PC ini (untuk diisi di HP). Tidak mengirim paket ke luar."""
    found: list[str] = []
    try:
        for info in socket.getaddrinfo(socket.gethostname(), None, socket.AF_INET):
            ip = info[4][0]
            if _is_private(ip) and ip not in found:
                found.append(ip)
    except OSError:
        pass
    try:
        # UDP connect tidak mengirim apa pun; hanya memilih antarmuka rute default.
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("192.168.0.1", 9))
        ip = s.getsockname()[0]
        s.close()
        if _is_private(ip) and ip not in found:
            found.insert(0, ip)
    except OSError:
        pass
    return found


def _is_private(ip: str) -> bool:
    parts = ip.split(".")
    if len(parts) != 4:
        return False
    a, b = int(parts[0]), int(parts[1])
    return a == 10 or (a == 172 and 16 <= b <= 31) or (a == 192 and b == 168)


def phone_connection_info(addresses: Optional[list[str]] = None) -> dict[str, Any]:
    ips = addresses if addresses is not None else lan_addresses()
    return {
        "host_urls": [f"http://{ip}:{SLSKD_PORT}" for ip in ips],
        "hint": "On the phone open djlibandro > Library > Settings > Library & PC, enter this address and the API key, then tap Save & Test.",
    }
