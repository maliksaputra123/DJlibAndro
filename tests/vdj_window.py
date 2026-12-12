"""Helper to launch, capture (VDJ window ONLY via Win32 PrintWindow), and gracefully close VirtualDJ."""

from __future__ import annotations

import ctypes
import subprocess
import time
from pathlib import Path

from PIL import Image
import win32gui
import win32process
import win32ui

REPO_ROOT = Path(__file__).resolve().parent.parent
SCREENS_DIR = REPO_ROOT / "artifacts" / "screens"
VDJ_EXE_CANDIDATES = [
    Path(r"C:\Program Files\Atomix\Virtual DJ\virtualdj.exe"),
    Path(r"C:\Program Files\VirtualDJ\VirtualDJ.exe"),
]

PW_RENDERFULLCONTENT = 0x00000002


def find_vdj_exe() -> Path:
    for p in VDJ_EXE_CANDIDATES:
        if p.exists():
            return p
    raise FileNotFoundError("VirtualDJ executable not found")


def _get_vdj_pids() -> set[int]:
    out = subprocess.run(
        [
            "powershell",
            "-NoProfile",
            "-Command",
            "(Get-Process -Name '*virtualdj*' -ErrorAction SilentlyContinue).Id",
        ],
        capture_output=True,
        text=True,
        check=False,
    ).stdout
    pids: set[int] = set()
    for line in out.splitlines():
        line = line.strip()
        if line.isdigit():
            pids.add(int(line))
    return pids


def find_vdj_hwnd(timeout: float = 20.0) -> int | None:
    deadline = time.time() + timeout
    while time.time() < deadline:
        vdj_pids = _get_vdj_pids()
        found = []

        def enum_cb(hwnd, _):
            if not win32gui.IsWindowVisible(hwnd):
                return
            _, pid = win32process.GetWindowThreadProcessId(hwnd)
            if pid not in vdj_pids:
                return
            title = win32gui.GetWindowText(hwnd) or ""
            rect = win32gui.GetWindowRect(hwnd)
            w = rect[2] - rect[0]
            h = rect[3] - rect[1]
            if w > 400 and h > 300:
                found.append((hwnd, w * h, title))

        win32gui.EnumWindows(enum_cb, None)
        if found:
            found.sort(key=lambda x: x[1], reverse=True)
            return found[0][0]
        time.sleep(0.5)
    return None


def launch_vdj(wait_sec: float = 8.0) -> int:
    hwnd = find_vdj_hwnd(timeout=1.0)
    if hwnd is None:
        exe = find_vdj_exe()
        subprocess.Popen([str(exe)], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        hwnd = find_vdj_hwnd(timeout=25.0)
        if hwnd is None:
            raise RuntimeError("VirtualDJ window did not appear within 25s")
        time.sleep(wait_sec)
    return hwnd


def capture_vdj_window(name: str, hwnd: int | None = None) -> Path:
    """Capture ONLY the VirtualDJ window surface via Win32 PrintWindow (never other apps)."""
    SCREENS_DIR.mkdir(parents=True, exist_ok=True)
    if hwnd is None:
        hwnd = find_vdj_hwnd(timeout=5.0)
    if hwnd is None:
        raise RuntimeError("VirtualDJ window not found for screenshot")

    left, top, right, bottom = win32gui.GetWindowRect(hwnd)
    width = max(1, right - left)
    height = max(1, bottom - top)

    hwnd_dc = win32gui.GetWindowDC(hwnd)
    mfc_dc = win32ui.CreateDCFromHandle(hwnd_dc)
    save_dc = mfc_dc.CreateCompatibleDC()
    bitmap = win32ui.CreateBitmap()
    bitmap.CreateCompatibleBitmap(mfc_dc, width, height)
    save_dc.SelectObject(bitmap)

    res = ctypes.windll.user32.PrintWindow(hwnd, save_dc.GetSafeHdc(), PW_RENDERFULLCONTENT)
    if res != 1:
        res = ctypes.windll.user32.PrintWindow(hwnd, save_dc.GetSafeHdc(), 0)

    bmpinfo = bitmap.GetInfo()
    bmpstr = bitmap.GetBitmapBits(True)
    img = Image.frombuffer(
        "RGB",
        (bmpinfo["bmWidth"], bmpinfo["bmHeight"]),
        bmpstr,
        "raw",
        "BGRX",
        0,
        1,
    )

    win32gui.DeleteObject(bitmap.GetHandle())
    save_dc.DeleteDC()
    mfc_dc.DeleteDC()
    win32gui.ReleaseDC(hwnd, hwnd_dc)

    out_path = SCREENS_DIR / f"{name}.png"
    img.save(out_path)
    return out_path


def close_vdj(timeout: float = 15.0) -> None:
    subprocess.run(
        [
            "powershell",
            "-NoProfile",
            "-Command",
            "$p = Get-Process -Name '*virtualdj*' -ErrorAction SilentlyContinue; "
            "if ($p) { $p | ForEach-Object { $_.CloseMainWindow() | Out-Null }; "
            f"$p | Wait-Process -Timeout {int(timeout)} -ErrorAction SilentlyContinue }}",
        ],
        check=False,
    )
    time.sleep(1.0)
    subprocess.run(
        [
            "powershell",
            "-NoProfile",
            "-Command",
            "$p = Get-Process -Name '*virtualdj*' -ErrorAction SilentlyContinue; "
            "if ($p) { $p | Stop-Process -Force }",
        ],
        check=False,
    )


if __name__ == "__main__":
    h = launch_vdj(wait_sec=4.0)
    p = capture_vdj_window("p2_vdj_launch_check", h)
    print(f"Captured VDJ window ONLY via PrintWindow: {p} (hwnd={h})")
