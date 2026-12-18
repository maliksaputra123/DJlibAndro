"""Cek setup lengkap ("doctor"), hanya baca.

Menghasilkan daftar cek {id, label, level: ok|warn|bad|info, detail, fix?} yang langsung
tampil di DJ Crate (kartu "Setup check"), jadi teks berbahasa Inggris dan tanpa istilah dalam.
Tidak menulis apa pun ke library; API key tidak pernah dikembalikan.
"""

from __future__ import annotations

import json
import time
from pathlib import Path
from typing import Any, Callable, Optional

from .audio_hash import find_ffprobe
from .dashboard import build_dashboard
from .services import autostart_status, phone_connection_info, service_status
from .soulseek_worker import load_local_slskd_api_key

DEFAULT_REPORT_DIR = Path(r"C:\backup\laporan-mingguan")
WEEKLY_MAX_AGE_DAYS = 8


def last_weekly_check(report_dir: Optional[Path] = None, now: Optional[float] = None) -> dict[str, Any]:
    d = Path(report_dir) if report_dir else DEFAULT_REPORT_DIR
    files = sorted(d.glob("*.json")) if d.is_dir() else []
    if not files:
        return {"found": False}
    latest = files[-1]
    try:
        data = json.loads(latest.read_text(encoding="utf-8-sig"))
    except (OSError, ValueError):
        return {"found": True, "file": str(latest), "readable": False}
    audit = data.get("audit") or {}
    backup = data.get("backup") or {}
    now = now if now is not None else time.time()
    age_days = (now - latest.stat().st_mtime) / 86400
    return {
        "found": True,
        "readable": True,
        "file": str(latest),
        "time": data.get("waktu", ""),
        "age_days": round(age_days, 1),
        "audit_ok": bool(audit.get("ok")),
        "problems": int(audit.get("problems", 0) or 0),
        "backup_ok": bool(backup.get("ok")),
        "backup_files": f"{backup.get('sha256_matched', 0)}/{backup.get('total_files', 0)}",
    }


def _check(cid: str, label: str, level: str, detail: str, fix: str = "") -> dict[str, Any]:
    out = {"id": cid, "label": label, "level": level, "detail": detail}
    if fix:
        out["fix"] = fix
    return out


def run_doctor(
    root: Optional[Path],
    device_id: str = "pc_utama",
    dashboard: Optional[dict[str, Any]] = None,
    services: Optional[list[dict[str, Any]]] = None,
    autostart: Optional[dict[str, bool]] = None,
    slskd_key_loader: Callable[[], Optional[str]] = load_local_slskd_api_key,
    ffprobe_finder: Callable[[], Optional[str]] = find_ffprobe,
    report_dir: Optional[Path] = None,
    phone_info: Optional[dict[str, Any]] = None,
) -> dict[str, Any]:
    checks: list[dict[str, Any]] = []

    # 1. Library
    if root is None or not (Path(root) / ".djlib" / "library.json").is_file():
        checks.append(_check(
            "library", "Library drive", "bad", "Library not found",
            "Plug in the library drive. The library folder contains a .djlib folder.",
        ))
        return _finish(checks, None, services or service_status(), phone_info)

    dash = dashboard if dashboard is not None else build_dashboard(root, device_id)
    lib = dash.get("library", {})
    checks.append(_check("library", "Library drive", "ok", f"{lib.get('root', root)}"))

    disk = dash.get("disk", {})
    if not disk.get("ok"):
        checks.append(_check("disk", "Drive health", "bad", disk.get("message", "Drive not reachable")))
    else:
        if disk.get("health") not in (None, "", "Healthy") or disk.get("operational") not in (None, "", "OK"):
            checks.append(_check(
                "disk", "Drive health", "warn",
                f"Windows reports {disk.get('health')} ({disk.get('operational')})",
                "Run the weekly check first (it makes a verified backup), then repair the drive.",
            ))
        else:
            checks.append(_check("disk", "Drive health", "ok", f"{disk.get('filesystem', '')} · healthy"))
        if disk.get("free_pct", 100) < 10:
            checks.append(_check("space", "Free space", "warn", f"{disk.get('free_gb')} GB free", "Free up space on the library drive."))
        else:
            checks.append(_check("space", "Free space", "ok", f"{disk.get('free_gb')} GB free ({disk.get('free_pct')} %)"))

    # 2. Tools
    if ffprobe_finder():
        checks.append(_check("ffprobe", "Audio checker (ffprobe)", "ok", "Found"))
    else:
        checks.append(_check(
            "ffprobe", "Audio checker (ffprobe)", "bad", "Not found",
            "Install FFmpeg (winget install Gyan.FFmpeg). Without it new songs stay in the drop folder.",
        ))

    # 3. Services
    svc = services if services is not None else service_status()
    auto = autostart if autostart is not None else autostart_status()
    for s in svc:
        level = "ok" if s["running"] else "bad"
        if s["running"] and s.get("fix"):
            level = "warn"
        detail = s["detail"]
        if not auto.get(s["id"], False):
            detail += " · does not start with Windows"
            if level == "ok":
                level = "warn"
        checks.append(_check(f"svc_{s['id']}", s["label"], level, detail, s.get("fix", "")))

    # 4. Phone
    sync = dash.get("sync", {})
    peers = sync.get("peers") or []
    if not sync.get("ok"):
        checks.append(_check("phone_sync", "Phone sync", "bad", sync.get("message", "Unavailable"),
                             "Start Syncthing on this PC."))
    elif not peers:
        checks.append(_check("phone_sync", "Phone sync", "warn", "No phone paired",
                             "Pair the phone in Syncthing and share the library folder with it."))
    else:
        p = peers[0]
        if p.get("connected"):
            state = "up to date" if sync.get("in_sync") else f"{sync.get('need_files', 0)} files left"
            checks.append(_check("phone_sync", "Phone sync", "ok", f"{p.get('name')} connected · {state}"))
        else:
            seen = (p.get("last_seen") or "")[:16].replace("T", " ")
            checks.append(_check("phone_sync", "Phone sync", "info",
                                 f"{p.get('name')} offline · last seen {seen or 'never'}",
                                 "Normal when the phone is away. Open Syncthing on the phone on the same Wi-Fi to catch up."))

    devices = dash.get("devices") or []
    phones = [d for d in devices if d.get("platform") == "android"]
    if phones:
        checks.append(_check("phone_registered", "Phone registered", "ok", ", ".join(d.get("name", "") for d in phones)))
    else:
        checks.append(_check("phone_registered", "Phone registered", "warn", "No phone has written to the library yet",
                             "Open djlibandro on the phone once after the library folder has synced."))

    if slskd_key_loader():
        checks.append(_check("slskd_key", "Soulseek API key", "ok", "Set on this PC (enter the same key on the phone)"))
    else:
        checks.append(_check("slskd_key", "Soulseek API key", "warn", "Not set",
                             "Set web.authentication.api_keys in slskd.yml, then restart slskd."))

    # 5. Catalog coverage (AMD-008)
    files = lib.get("audio_files")
    tracked = lib.get("tracks_active", 0)
    if isinstance(files, int) and files > tracked:
        checks.append(_check("catalog", "Songs tracked by the Hub", "info",
                             f"{tracked} of {files} songs. Older songs still play from their folders.",
                             "New songs are tracked automatically. Older folders join when you adopt them."))
    else:
        checks.append(_check("catalog", "Songs tracked by the Hub", "ok", f"{tracked} songs"))

    # 6. Weekly check
    wk = last_weekly_check(report_dir)
    if not wk.get("found"):
        checks.append(_check("weekly", "Weekly check", "warn", "Never run", "Press Run weekly check."))
    elif not wk.get("readable"):
        checks.append(_check("weekly", "Weekly check", "warn", "Last report could not be read", "Run the weekly check again."))
    else:
        good = wk["audit_ok"] and wk["backup_ok"]
        when = wk["time"][:16].replace("T", " ")
        if not good:
            checks.append(_check("weekly", "Weekly check", "bad", f"{when}: {wk['problems']} problem(s), backup {wk['backup_files']}",
                                 "Open the report and follow the daily guide, section 4."))
        elif wk["age_days"] > WEEKLY_MAX_AGE_DAYS:
            checks.append(_check("weekly", "Weekly check", "warn", f"Last run {when} ({int(wk['age_days'])} days ago)",
                                 "Run the weekly check."))
        else:
            checks.append(_check("weekly", "Weekly check", "ok", f"{when} · backup {wk['backup_files']} verified"))

    return _finish(checks, dash, svc, phone_info)


def _finish(checks, dash, svc, phone_info) -> dict[str, Any]:
    counts = {lvl: sum(1 for c in checks if c["level"] == lvl) for lvl in ("ok", "warn", "bad", "info")}
    overall = "bad" if counts["bad"] else ("warn" if counts["warn"] else "ok")
    summary = {
        "ok": "Everything is set up",
        "warn": f"{counts['warn']} thing(s) to look at",
        "bad": f"{counts['bad']} problem(s) need fixing",
    }[overall]
    return {
        "overall": overall,
        "summary": summary,
        "counts": counts,
        "checks": checks,
        "services": svc,
        "phone": phone_info if phone_info is not None else phone_connection_info(),
    }
