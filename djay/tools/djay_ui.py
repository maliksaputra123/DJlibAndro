"""UI Automation and window-only screenshot utilities for djay Pro (Windows)."""
import ctypes
import ctypes.wintypes
import os
import time
from typing import List, Optional, Tuple
from PIL import Image
from pywinauto import Desktop, Application
from pywinauto.keyboard import send_keys

user32 = ctypes.windll.user32
gdi32 = ctypes.windll.gdi32


class RECT(ctypes.Structure):
    _fields_ = [
        ("left", ctypes.c_long),
        ("top", ctypes.c_long),
        ("right", ctypes.c_long),
        ("bottom", ctypes.c_long),
    ]


def get_djay_windows():
    """Return all top-level UIA windows belonging to djayApp.exe."""
    import subprocess
    out = subprocess.check_output(
        ["powershell", "-NoProfile", "-Command",
         "(Get-Process -Name djayApp -ErrorAction SilentlyContinue).Id"],
        text=True,
    ).strip()
    pids = {int(x) for x in out.splitlines() if x.strip().isdigit()}
    if not pids:
        return []
    wins = []
    for w in Desktop(backend="uia").windows():
        try:
            if w.process_id() in pids:
                wins.append(w)
        except Exception:
            continue
    return wins


def get_main_window():
    wins = get_djay_windows()
    for w in wins:
        if w.window_text() == "djay Pro":
            return w
    return wins[0] if wins else None


def capture_window(hwnd: int, out_path: str) -> Tuple[int, int]:
    """Capture ONLY the target window using PrintWindow (never captures desktop outside)."""
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    if user32.IsIconic(hwnd):
        user32.ShowWindow(hwnd, 9)  # SW_RESTORE
        time.sleep(0.4)
    rect = RECT()
    user32.GetWindowRect(hwnd, ctypes.byref(rect))
    w = rect.right - rect.left
    h = rect.bottom - rect.top
    if w <= 0 or h <= 0:
        raise RuntimeError(f"Invalid window rect: {w}x{h}")

    hwnd_dc = user32.GetWindowDC(hwnd)
    mfc_dc = gdi32.CreateCompatibleDC(hwnd_dc)
    bmp = gdi32.CreateCompatibleBitmap(hwnd_dc, w, h)
    old = gdi32.SelectObject(mfc_dc, bmp)
    user32.PrintWindow(hwnd, mfc_dc, 2)  # PW_RENDERFULLCONTENT

    class BITMAPINFOHEADER(ctypes.Structure):
        _fields_ = [
            ("biSize", ctypes.c_uint32),
            ("biWidth", ctypes.c_int32),
            ("biHeight", ctypes.c_int32),
            ("biPlanes", ctypes.c_uint16),
            ("biBitCount", ctypes.c_uint16),
            ("biCompression", ctypes.c_uint32),
            ("biSizeImage", ctypes.c_uint32),
            ("biXPelsPerMeter", ctypes.c_int32),
            ("biYPelsPerMeter", ctypes.c_int32),
            ("biClrUsed", ctypes.c_uint32),
            ("biClrImportant", ctypes.c_uint32),
        ]

    bmi = BITMAPINFOHEADER()
    bmi.biSize = ctypes.sizeof(BITMAPINFOHEADER)
    bmi.biWidth = w
    bmi.biHeight = -h  # top-down
    bmi.biPlanes = 1
    bmi.biBitCount = 32
    bmi.biCompression = 0  # BI_RGB

    buf = ctypes.create_string_buffer(w * h * 4)
    gdi32.GetDIBits(mfc_dc, bmp, 0, h, buf, ctypes.byref(bmi), 0)

    gdi32.SelectObject(mfc_dc, old)
    gdi32.DeleteObject(bmp)
    gdi32.DeleteDC(mfc_dc)
    user32.ReleaseDC(hwnd, hwnd_dc)

    img = Image.frombuffer("RGBA", (w, h), buf, "raw", "BGRA", 0, 1).convert("RGB")
    img.save(out_path)
    return w, h


def dump_controls(win, max_depth: int = 8) -> List[dict]:
    """Dump UIA descendant controls with type, name, value, toggle state, and rect."""
    items = []
    for c in win.descendants():
        try:
            ei = c.element_info
            ct = ei.control_type
            name = (ei.name or "").strip()
            aid = (ei.automation_id or "").strip()
            rect = ei.rectangle
            entry = {
                "type": ct,
                "name": name,
                "aid": aid,
                "rect": [rect.left, rect.top, rect.right, rect.bottom] if rect else None,
            }
            # Try reading value / toggle / selection state
            try:
                if hasattr(c, "get_toggle_state"):
                    entry["toggle"] = c.get_toggle_state()
            except Exception:
                pass
            try:
                if hasattr(c, "get_value"):
                    entry["value"] = c.get_value()
            except Exception:
                pass
            try:
                if hasattr(c, "selected_text"):
                    st = c.selected_text()
                    if st:
                        entry["selected"] = st
            except Exception:
                pass
            try:
                if hasattr(c, "is_selected"):
                    entry["is_selected"] = c.is_selected()
            except Exception:
                pass
            if name or aid or "toggle" in entry or "value" in entry or "selected" in entry:
                items.append(entry)
        except Exception:
            continue
    return items


if __name__ == "__main__":
    wins = get_djay_windows()
    print("djay windows:", [(w.window_text(), w.handle, w.element_info.class_name) for w in wins])
    main = get_main_window()
    if main:
        main.set_focus()
        time.sleep(0.3)
        send_keys("^,")  # Ctrl+, opens Settings in djay Pro
        time.sleep(1.0)
        wins2 = get_djay_windows()
        print("After Ctrl+, windows:", [(w.window_text(), w.handle, w.element_info.class_name) for w in wins2])
        for w in wins2:
            if w.window_text() != "djay Pro":
                ctrls = dump_controls(w)
                print(f"Window '{w.window_text()}' controls: {len(ctrls)}")
                for x in ctrls[:60]:
                    print(" ", x)
