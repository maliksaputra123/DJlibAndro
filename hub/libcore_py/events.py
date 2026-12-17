"""S5: ULID generator dan penulis/pembaca event log append-only per perangkat."""

import json
import os
import secrets
import time
from pathlib import Path
from typing import Any

from .hlc import HLC, parse_hlc

CROCKFORD = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"

KNOWN_EVENT_TYPES = {
    "track.added",
    "track.tagged",
    "track.moved",
    "track.removed",
    "source.linked",
    "crate.set",
    "crate.add",
    "crate.remove",
    "dup.suspected",
    "download.requested",
    "download.done",
    "download.failed",
}


def new_ulid(now_ms: int | None = None) -> str:
    ms = int(time.time() * 1000) if now_ms is None else now_ms
    t_chars = []
    v = ms
    for _ in range(10):
        t_chars.append(CROCKFORD[v & 0x1F])
        v >>= 5
    t_part = "".join(reversed(t_chars))
    r_part = "".join(CROCKFORD[secrets.randbelow(32)] for _ in range(16))
    return t_part + r_part


class EventStore:
    """Append-only event log pada _HUB/events/<device_id>.jsonl (S5)."""

    def __init__(self, library_root: str | Path, device_id: str) -> None:
        self.root = Path(library_root)
        self.device_id = device_id
        self.events_dir = self.root / "_HUB" / "events"
        self.hlc = HLC(device_id=device_id)
        self._sync_hlc_from_disk()

    @property
    def device_log_path(self) -> Path:
        return self.events_dir / f"{self.device_id}.jsonl"

    def _sync_hlc_from_disk(self) -> None:
        if not self.events_dir.is_dir():
            return
        for ev in self.read_all_events():
            ts = ev.get("ts")
            if isinstance(ts, str):
                try:
                    self.hlc.receive(ts)
                except Exception:
                    pass

    def append(self, event_type: str, payload: dict[str, Any], dry_run: bool = False) -> dict[str, Any]:
        ev = {
            "v": 1,
            "id": new_ulid(),
            "ts": self.hlc.tick(),
            "dev": self.device_id,
            "type": event_type,
            "payload": payload,
        }
        if not dry_run:
            self.events_dir.mkdir(parents=True, exist_ok=True)
            line = json.dumps(ev, ensure_ascii=False, separators=(",", ":")) + "\n"
            with self.device_log_path.open("a", encoding="utf-8", newline="\n") as fp:
                fp.write(line)
                fp.flush()
                os.fsync(fp.fileno())
        return ev

    def read_all_events(self) -> list[dict[str, Any]]:
        if not self.events_dir.is_dir():
            return []
        out: list[dict[str, Any]] = []
        for jf in sorted(self.events_dir.glob("*.jsonl")):
            for line_no, raw in enumerate(jf.read_text(encoding="utf-8").splitlines(), 1):
                s = raw.strip()
                if not s:
                    continue
                try:
                    ev = json.loads(s)
                    if ev.get("v") == 1 and isinstance(ev.get("ts"), str):
                        out.append(ev)
                except json.JSONDecodeError:
                    continue
        out.sort(key=lambda e: (parse_hlc(e["ts"]), e.get("id", "")))
        return out
