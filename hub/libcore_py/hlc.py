"""S9: Hybrid Logical Clock (HLC) untuk urutan event deterministik lintas perangkat."""

import time
from dataclasses import dataclass

DRIFT_WARN_MS = 60_000


def parse_hlc(ts: str) -> tuple[int, int, str]:
    ms_s, cnt_s, dev = ts.split("-", 2)
    return int(ms_s), int(cnt_s, 16), dev


def format_hlc(ms: int, counter: int, dev: str) -> str:
    return f"{ms:013d}-{counter:04x}-{dev}"


@dataclass
class HLC:
    device_id: str
    last_ms: int = 0
    counter: int = 0

    def tick(self, now_ms: int | None = None) -> str:
        phys = int(time.time() * 1000) if now_ms is None else now_ms
        if phys > self.last_ms:
            self.last_ms = phys
            self.counter = 0
        else:
            self.counter += 1
        return format_hlc(self.last_ms, self.counter, self.device_id)

    def receive(self, remote_ts: str, now_ms: int | None = None) -> tuple[str, bool]:
        phys = int(time.time() * 1000) if now_ms is None else now_ms
        r_ms, r_cnt, _ = parse_hlc(remote_ts)
        drift_warn = abs(r_ms - phys) > DRIFT_WARN_MS
        max_ms = max(phys, self.last_ms, r_ms)
        if max_ms == self.last_ms and max_ms == r_ms:
            cnt = max(self.counter, r_cnt) + 1
        elif max_ms == self.last_ms:
            cnt = self.counter + 1
        elif max_ms == r_ms:
            cnt = r_cnt + 1
        else:
            cnt = 0
        self.last_ms = max_ms
        self.counter = cnt
        return format_hlc(self.last_ms, self.counter, self.device_id), drift_warn
