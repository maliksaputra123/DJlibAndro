"""Gelombang 2: ikon tray "DJ Hub" di Windows.

Titik hijau = semua layanan jalan, oranye = HP/sinkron perlu dilihat, merah = ada layanan mati.
Menu: status tiap layanan, Start yang mati, buka DJ Crate, buka library/folder drop, Syncthing, slskd.
Tray hanya membaca status dan menyalakan layanan lewat skrip Startup yang sama; tidak menulis ke library.
Jalankan: pythonw -m libcore_py.tray  (atau dj-hub tray)
"""
from __future__ import annotations

import os
import subprocess
import threading
import time
import webbrowser
from pathlib import Path
from typing import Any, Callable, Optional

from .services import SERVICES, local_state_dir, service_status, start_service

REFRESH_SECONDS = 30
COLORS = {"ok": (48, 209, 88), "warn": (255, 159, 10), "bad": (255, 69, 58)}
TITLES = {"ok": "DJ Hub: all running", "warn": "DJ Hub: check", "bad": "DJ Hub: service stopped"}
DEFAULT_ROOT = r"E:\MAIN\LIBRARY DJ"


def overall_level(services: list[dict[str, Any]]) -> str:
    if any(not s.get("running") for s in services):
        return "bad"
    return "ok"


def tooltip(services: list[dict[str, Any]]) -> str:
    level = overall_level(services)
    down = [s["label"] for s in services if not s.get("running")]
    text = TITLES[level]
    if down:
        text += " (" + ", ".join(down) + ")"
    return text[:127]  # batas tooltip Windows


def find_djcrate(repo_hint: Optional[Path] = None) -> Optional[list[str]]:
    """Perintah untuk membuka DJ Crate: exe terpasang dulu, lalu exe build repo, lalu mode dev."""
    env = os.environ.get("DJCRATE_EXE")
    cands = [Path(env)] if env else []
    cands.append(local_state_dir() / "DJCrate" / "DJCrate.exe")
    repo = repo_hint or Path(__file__).resolve().parents[2]
    cands.append(repo / "desktop" / "dist" / "DJCrate" / "DJCrate.exe")
    for c in cands:
        if c.is_file():
            return [str(c)]
    desktop = repo / "desktop"
    if (desktop / "app" / "main.py").is_file():
        return ["pyw", "-3.14", "-m", "app.main"]
    return None


def library_root() -> Optional[Path]:
    p = Path(os.environ.get("DJLIB_ROOT") or DEFAULT_ROOT)
    if (p / ".djlib" / "library.json").is_file():
        return p
    try:
        from .marker import scan_drives_for_library

        found = scan_drives_for_library()
        return Path(found[0]) if found else None
    except Exception:
        return None


def make_icon(level: str, size: int = 64):
    from PIL import Image, ImageDraw

    # Digambar 4x lalu diperkecil supaya tepi tetap halus di ukuran tray 16-32 px.
    k = 4
    n = size * k
    img = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # Ubin merah Apple Music + piringan vinyl putih: terbaca di taskbar gelap maupun terang.
    # Saat ada layanan mati ubin jadi abu-abu, sehingga lencana merah tetap menonjol.
    tile = (72, 72, 74, 255) if level == "bad" else (250, 36, 60, 255)
    d.rounded_rectangle((0, 0, n - 1, n - 1), radius=n // 4, fill=tile)
    c = n // 2
    r = int(n * 0.30)
    d.ellipse((c - r, c - r, c + r, c + r), fill=(255, 255, 255, 255))
    h = int(n * 0.09)
    d.ellipse((c - h, c - h, c + h, c + h), fill=tile)
    # Lencana status di pojok kanan bawah, berbingkai gelap agar lepas dari ubin merah.
    b = int(n * 0.21)
    ring = int(n * 0.06)
    bx = by = n - b - ring - 1
    d.ellipse((bx - b - ring, by - b - ring, bx + b + ring, by + b + ring), fill=(28, 28, 30, 255))
    d.ellipse((bx - b, by - b, bx + b, by + b), fill=COLORS[level] + (255,))
    return img.resize((size, size), Image.LANCZOS)


class HubTray:
    def __init__(
        self,
        status_fn: Callable[[], list[dict[str, Any]]] = service_status,
        start_fn: Callable[[str], dict[str, Any]] = start_service,
        launch_fn: Optional[Callable[[list[str], Optional[str]], Any]] = None,
        open_fn: Callable[[str], Any] = None,  # type: ignore[assignment]
    ) -> None:
        self.status_fn = status_fn
        self.start_fn = start_fn
        self.launch_fn = launch_fn or self._launch
        self.open_fn = open_fn or (lambda p: os.startfile(p))  # type: ignore[attr-defined]
        self.services: list[dict[str, Any]] = []
        self.icon = None
        self._stop = threading.Event()

    # ------------------------------------------------------------ actions
    @staticmethod
    def _launch(cmd: list[str], cwd: Optional[str]) -> None:
        subprocess.Popen(cmd, cwd=cwd, creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0))

    def refresh(self) -> str:
        try:
            self.services = self.status_fn()
        except Exception:
            self.services = []
        level = overall_level(self.services) if self.services else "warn"
        if self.icon is not None:
            self.icon.icon = make_icon(level)
            self.icon.title = tooltip(self.services) if self.services else "DJ Hub: status unknown"
            try:
                self.icon.update_menu()
            except Exception:
                pass
        return level

    def start_stopped(self) -> list[str]:
        started = []
        for s in self.services or self.status_fn():
            if not s.get("running") and s.get("id") in SERVICES:
                res = self.start_fn(s["id"])
                if res.get("ok"):
                    started.append(s["id"])
        return started

    def open_djcrate(self) -> bool:
        cmd = find_djcrate()
        if not cmd:
            return False
        cwd = None
        if cmd[0] in ("pyw", "py"):
            cwd = str(Path(__file__).resolve().parents[2] / "desktop")
        self.launch_fn(cmd, cwd)
        return True

    def open_place(self, sub: str = "") -> bool:
        root = library_root()
        if root is None:
            return False
        target = root / sub if sub else root
        if sub == "_MASUK/manual":
            target.mkdir(parents=True, exist_ok=True)
        if not target.exists():
            return False
        self.open_fn(str(target))
        return True

    # ------------------------------------------------------------ pystray glue
    def _menu(self):
        import pystray

        def svc_item(i):
            def text(_item):
                if i >= len(self.services):
                    return "…"
                s = self.services[i]
                return ("● " if s.get("running") else "○ ") + s["label"] + (": running" if s.get("running") else ": stopped")
            return pystray.MenuItem(text, None, enabled=False)

        def any_down(_item):
            return any(not s.get("running") for s in self.services)

        def do_start(icon, _item):
            self.start_stopped()
            threading.Timer(6.0, self.refresh).start()

        return pystray.Menu(
            pystray.MenuItem("Open DJ Crate", lambda i, _: self.open_djcrate(), default=True),
            pystray.Menu.SEPARATOR,
            *[svc_item(i) for i in range(len(SERVICES))],
            pystray.MenuItem("Start stopped services", do_start, enabled=any_down),
            pystray.Menu.SEPARATOR,
            pystray.MenuItem("Open library", lambda i, _: self.open_place("")),
            pystray.MenuItem("Open drop folder", lambda i, _: self.open_place("_MASUK/manual")),
            pystray.MenuItem("Syncthing (web)", lambda i, _: webbrowser.open("http://127.0.0.1:8384")),
            pystray.MenuItem("Soulseek (web)", lambda i, _: webbrowser.open("http://127.0.0.1:5030")),
            pystray.Menu.SEPARATOR,
            pystray.MenuItem("Refresh", lambda i, _: self.refresh()),
            pystray.MenuItem("Hide tray icon", lambda i, _: self.stop()),
        )

    def _loop(self) -> None:
        while not self._stop.wait(REFRESH_SECONDS):
            self.refresh()

    def stop(self) -> None:
        self._stop.set()
        if self.icon is not None:
            self.icon.stop()

    def run(self) -> None:
        import pystray

        self.services = self.status_fn()
        level = overall_level(self.services)
        self.icon = pystray.Icon("djhub", make_icon(level), tooltip(self.services), self._menu())
        threading.Thread(target=self._loop, daemon=True).start()
        self.icon.run()


def _already_running() -> bool:
    """Satu ikon saja: mutex bernama Windows."""
    if os.name != "nt":
        return False
    import ctypes

    ctypes.windll.kernel32.CreateMutexW(None, False, "Local\\DJHubTray")
    return ctypes.windll.kernel32.GetLastError() == 183  # ERROR_ALREADY_EXISTS


def main() -> int:
    if _already_running():
        return 0
    HubTray().run()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
