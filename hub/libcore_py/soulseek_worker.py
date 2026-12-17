"""P5 / F6: Pemroses event download.requested untuk host slskd lokal di PC (default dry-run)."""

import json
import os
import re
import urllib.parse
import urllib.request
from pathlib import Path
from typing import Any, Callable, Optional

from .events import EventStore

DEFAULT_SLSKD_YML = Path(os.environ.get("LOCALAPPDATA", "")) / "djhub" / "slskd" / "config" / "slskd.yml"
DEFAULT_SUBMITTED_STATE = Path(os.environ.get("LOCALAPPDATA", "")) / "djhub" / "submitted_requests.json"


def load_local_slskd_api_key(yml_path: Optional[Path] = None) -> Optional[str]:
    """Baca API key lokal dari slskd.yml di %LOCALAPPDATA% (JANGAN pernah dicetak/dicatat ke log)."""
    p = yml_path or DEFAULT_SLSKD_YML
    if not p.is_file():
        return None
    txt = p.read_text(encoding="utf-8", errors="ignore")
    in_web = False
    for line in txt.splitlines():
        if re.match(r"^web:\s*$", line):
            in_web = True
        elif re.match(r"^[a-zA-Z_]+:\s*", line) and not line.startswith(" "):
            in_web = False
        if in_web:
            m = re.match(r'^\s+key:\s*"([^"]+)"', line)
            if m:
                return m.group(1)
    return None


def find_pending_download_requests(events: list[dict[str, Any]]) -> list[dict[str, Any]]:
    """Kembalikan daftar payload download.requested yang belum memiliki download.done / download.failed."""
    finished: set[str] = set()
    requested: list[dict[str, Any]] = []
    seen_req: set[str] = set()

    for ev in events:
        etype = ev.get("type")
        pl = ev.get("payload") or {}
        rid = pl.get("request_id")
        if not isinstance(rid, str) or not rid:
            continue
        if etype in ("download.done", "download.failed"):
            finished.add(rid)
        elif etype == "download.requested" and rid not in seen_req:
            seen_req.add(rid)
            requested.append(pl)

    return [r for r in requested if r.get("request_id") not in finished]


def _default_http_call(method: str, url: str, api_key: str, body: Any = None) -> Any:
    data = json.dumps(body).encode("utf-8") if body is not None else None
    req = urllib.request.Request(
        url,
        data=data,
        method=method,
        headers={"X-API-Key": api_key, "Content-Type": "application/json"},
    )
    with urllib.request.urlopen(req, timeout=15) as r:
        raw = r.read().decode("utf-8")
        return json.loads(raw) if raw.strip() else None


def _load_submitted(state_path: Path) -> dict[str, dict[str, Any]]:
    if not state_path.is_file():
        return {}
    try:
        return json.loads(state_path.read_text(encoding="utf-8"))
    except Exception:
        return {}


def _save_submitted(state_path: Path, data: dict[str, dict[str, Any]]) -> None:
    state_path.parent.mkdir(parents=True, exist_ok=True)
    state_path.write_text(json.dumps(data, indent=2), encoding="utf-8")


def process_download_requests(
    library_root: str | Path,
    device_id: str = "pc_utama",
    slskd_url: str = "http://127.0.0.1:5030",
    api_key: Optional[str] = None,
    dry_run: bool = True,
    state_path: Optional[Path] = None,
    http_call: Callable[[str, str, str, Any], Any] = _default_http_call,
    ingested_paths: Optional[list[str]] = None,
) -> dict[str, Any]:
    """Kirim permintaan download.requested tertunda ke slskd lokal & catat download.done/failed."""
    root = Path(library_root).resolve()
    store = EventStore(root, device_id)
    events = store.read_all_events()
    pending = find_pending_download_requests(events)

    st_path = state_path or DEFAULT_SUBMITTED_STATE
    submitted = _load_submitted(st_path)
    newly_submitted = 0
    done_count = 0
    failed_count = 0

    # 1. Cocokkan file yang baru masuk FILE LAGU/_BARU dengan request yang sudah disubmit
    if ingested_paths:
        for req in list(pending):
            rid = req["request_id"]
            if rid not in submitted:
                continue
            target_file = (req.get("file") or "").replace("\\", "/").split("/")[-1].lower()
            target_stem = Path(target_file).stem if target_file else ""
            matched_rel = None
            for rel in ingested_paths:
                if target_stem and target_stem[:12] in Path(rel).name.lower():
                    matched_rel = rel
                    break
            if matched_rel is None and len(pending) == 1 and len(ingested_paths) == 1:
                matched_rel = ingested_paths[0]
            if matched_rel:
                store.append(
                    "download.done",
                    {"request_id": rid, "path": matched_rel},
                    dry_run=dry_run,
                )
                done_count += 1
                if not dry_run:
                    submitted.pop(rid, None)
                    _save_submitted(st_path, submitted)

    # Refresh pending after done check
    if done_count > 0 and not dry_run:
        pending = find_pending_download_requests(store.read_all_events())

    if not pending:
        return {
            "dry_run": dry_run,
            "pending": 0,
            "submitted": 0,
            "done": done_count,
            "failed": failed_count,
        }

    key = api_key if api_key is not None else load_local_slskd_api_key()
    if not key:
        return {
            "dry_run": dry_run,
            "pending": len(pending),
            "submitted": 0,
            "done": done_count,
            "failed": 0,
            "note": "API key slskd lokal tidak ditemukan",
        }

    base = slskd_url.rstrip("/")
    for req in pending:
        rid = req["request_id"]
        if rid in submitted:
            continue
        user = (req.get("user") or "").strip()
        filename = (req.get("file") or "").strip()
        size = int(req.get("size") or 0)
        if not user or not filename:
            if not dry_run:
                store.append(
                    "download.failed",
                    {"request_id": rid, "err": "Permintaan unduh tidak memiliki user/file target"},
                    dry_run=False,
                )
            failed_count += 1
            continue

        if dry_run:
            newly_submitted += 1
            continue

        try:
            url = f"{base}/api/v0/transfers/downloads/{urllib.parse.quote(user)}"
            http_call("POST", url, key, [{"filename": filename, "size": size}])
            submitted[rid] = {"user": user, "file": filename}
            _save_submitted(st_path, submitted)
            newly_submitted += 1
        except Exception as exc:
            store.append(
                "download.failed",
                {"request_id": rid, "err": f"Gagal mengirim unduhan ke slskd: {exc}"},
                dry_run=False,
            )
            failed_count += 1

    return {
        "dry_run": dry_run,
        "pending": len(pending),
        "submitted": newly_submitted,
        "done": done_count,
        "failed": failed_count,
    }
