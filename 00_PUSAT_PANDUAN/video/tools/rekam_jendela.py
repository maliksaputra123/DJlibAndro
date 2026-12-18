"""Rekam satu jendela Windows (walau tertutup jendela lain) ke urutan PNG lalu MP4.
Pakai: python rekam_jendela.py "DJ Crate" detik keluaran.mp4 [fps]"""
import ctypes, ctypes.wintypes as W, sys, time, os, subprocess, tempfile, shutil
from PIL import Image
u32, g32 = ctypes.windll.user32, ctypes.windll.gdi32
u32.SetProcessDPIAware()
title, secs, out = sys.argv[1], float(sys.argv[2]), sys.argv[3]
fps = int(sys.argv[4]) if len(sys.argv) > 4 else 10
hwnd = u32.FindWindowW(None, title)
if not hwnd: sys.exit("jendela tidak ketemu: " + title)
class BIH(ctypes.Structure):
    _fields_ = [("biSize",W.DWORD),("biWidth",W.LONG),("biHeight",W.LONG),("biPlanes",W.WORD),("biBitCount",W.WORD),
                ("biCompression",W.DWORD),("biSizeImage",W.DWORD),("biXPelsPerMeter",W.LONG),("biYPelsPerMeter",W.LONG),
                ("biClrUsed",W.DWORD),("biClrImportant",W.DWORD)]
def grab():
    r = W.RECT(); u32.GetWindowRect(hwnd, ctypes.byref(r))
    w, h = r.right - r.left, r.bottom - r.top
    hdc = u32.GetWindowDC(hwnd); mdc = g32.CreateCompatibleDC(hdc)
    bmp = g32.CreateCompatibleBitmap(hdc, w, h); g32.SelectObject(mdc, bmp)
    u32.PrintWindow(hwnd, mdc, 2)
    bi = BIH(); bi.biSize = ctypes.sizeof(BIH); bi.biWidth = w; bi.biHeight = -h; bi.biPlanes = 1; bi.biBitCount = 32
    buf = ctypes.create_string_buffer(w * h * 4)
    g32.GetDIBits(mdc, bmp, 0, h, buf, ctypes.byref(bi), 0)
    g32.DeleteObject(bmp); g32.DeleteDC(mdc); u32.ReleaseDC(hwnd, hdc)
    return Image.frombuffer("RGB", (w, h), buf, "raw", "BGRX", 0, 1)
tmp = tempfile.mkdtemp(); n = 0; t0 = time.time()
while time.time() - t0 < secs:
    t = time.time(); grab().save(os.path.join(tmp, f"f{n:05d}.png")); n += 1
    time.sleep(max(0, 1/fps - (time.time() - t)))
real = n / (time.time() - t0)
subprocess.run(["ffmpeg","-y","-loglevel","error","-framerate",f"{real:.3f}","-i",os.path.join(tmp,"f%05d.png"),
                "-vf","scale=trunc(iw/2)*2:trunc(ih/2)*2,fps=30","-c:v","libx264","-pix_fmt","yuv420p",out], check=True)
shutil.rmtree(tmp); print(out, n, "frames", round(real,1), "fps")
