"""Susun video panduan dari rekaman mentah + kartu teks + narasi suara AI (bahasa Indonesia).
Pakai: python tools/susun_video.py  (dari folder 00_PUSAT_PANDUAN/video)
Butuh: ffmpeg full build (libx264) di PATH, Pillow, dan edge-tts (`pip install edge-tts`, butuh internet).
Naskah ada di naskah.py (daftar SEGMEN)."""
import os, subprocess, sys, asyncio, json
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(__file__))
from naskah import SEGMEN as _SEG, JUDUL_FILE, SUARA
SEGMEN = [s for s in _SEG if isinstance(s, dict)]

W, H = 1920, 1080
BG = (12, 12, 14)
MERAH = (250, 45, 72)  # aksen Apple Music
PUTIH, ABU, KOTAK = (245, 245, 247), (160, 160, 168), (28, 28, 32)
F = "C:/Windows/Fonts/"
def font(nama, ukuran): return ImageFont.truetype(F + nama, ukuran)

KERJA = "build"
os.makedirs(KERJA, exist_ok=True)
JEDA = 0.9  # detik hening sesudah narasi


def tulis(d, xy, teks, fnt, warna, lebar_maks, spasi=10):
    x, y = xy
    for par in teks.split("\n"):
        baris, cur = [], ""
        for k in par.split(" "):
            uji = (cur + " " + k).strip()
            if d.textlength(uji, font=fnt) <= lebar_maks: cur = uji
            else: baris.append(cur); cur = k
        baris.append(cur)
        for b in baris:
            d.text((x, y), b, font=fnt, fill=warna)
            y += fnt.size + spasi
        y += fnt.size // 2
    return y


def gambar_alur(d, kotak, y):
    n = len(kotak); gap = 70; lebar = (1640 - gap * (n - 1)) // n; tinggi = 230
    for i, t in enumerate(kotak):
        x = 140 + i * (lebar + gap)
        d.rounded_rectangle([x, y, x + lebar, y + tinggi], 22, fill=KOTAK, outline=MERAH if i == 1 else (60, 60, 66), width=3)
        baris = t.split("\n")
        ty = y + (tinggi - (len(baris) * 44 - 8)) // 2
        for j, b in enumerate(baris):
            f = font("segoeuib.ttf", 38) if j == 0 else font("segoeui.ttf", 30)
            d.text((x + lebar / 2, ty + j * 44), b, font=f, fill=PUTIH if j == 0 else ABU, anchor="ma")
        if i < n - 1:
            ax = x + lebar + 12; ay = y + tinggi // 2
            d.line([ax, ay, ax + gap - 24, ay], fill=MERAH, width=5)
            d.polygon([(ax + gap - 24, ay - 12), (ax + gap - 10, ay), (ax + gap - 24, ay + 12)], fill=MERAH)
    return y + tinggi


def latar(seg, nomor, total, layout):
    im = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(im)
    bagian = seg.get("bagian", "")
    if layout == "kartu":
        d.rectangle([0, 0, 14, H], fill=MERAH)
        top = 150 if seg.get("alur") else 170
        if bagian: d.text((140, top), bagian.upper(), font=font("segoeuib.ttf", 34), fill=MERAH)
        y = tulis(d, (140, top + 60), seg["judul"], font("segoeuib.ttf", 84 if bagian else 120), PUTIH, 1640, 14)
        if seg.get("alur"):
            y = gambar_alur(d, seg["alur"], y + 30)
            tulis(d, (140, y + 50), seg.get("isi", ""), font("segoeui.ttf", 36), ABU, 1640, 12)
        else:
            tulis(d, (140, y + 30), seg.get("isi", ""), font("segoeui.ttf", 44), ABU, 1640, 16)
    else:
        x0, y0, lebar = (900, 200, 900) if layout == "hp" else (1370, 200, 500)
        if bagian: d.text((x0, y0 - 60), bagian.upper(), font=font("segoeuib.ttf", 28), fill=MERAH)
        y = tulis(d, (x0, y0), seg["judul"], font("segoeuib.ttf", 56 if layout == "hp" else 46), PUTIH, lebar, 10)
        tulis(d, (x0, y + 20), seg.get("isi", ""), font("segoeui.ttf", 36 if layout == "hp" else 30), ABU, lebar, 12)
    d.text((W - 260, H - 70), f"{nomor:02d} / {total:02d}", font=font("segoeui.ttf", 28), fill=(90, 90, 96))
    d.text((60, H - 70), "DJ Environment · Panduan Workflow", font=font("segoeui.ttf", 28), fill=(90, 90, 96))
    p = os.path.join(KERJA, f"latar_{nomor:02d}.png"); im.save(p); return p


def jalankan(args):
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error"] + args, check=True)


def durasi(path):
    out = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "json", path],
                         capture_output=True, text=True, check=True).stdout
    return float(json.loads(out)["format"]["duration"])


def narasi(seg, nomor):
    """Buat MP3 narasi (cache per teks). Hasil: path, panjang detik."""
    teks = seg.get("suara")
    if not teks: return None, 0
    p = os.path.join(KERJA, f"suara_{nomor:02d}.mp3"); tanda = p + ".txt"
    if not (os.path.exists(p) and os.path.exists(tanda) and open(tanda, encoding="utf8").read() == teks):
        import edge_tts, time
        for coba in range(5):  # layanan kadang menutup koneksi; ulangi dengan jeda
            try:
                asyncio.run(edge_tts.Communicate(teks, SUARA, rate="-4%").save(p)); break
            except Exception as e:
                if coba == 4: raise
                print("ulang narasi", nomor, type(e).__name__); time.sleep(3 * (coba + 1))
        open(tanda, "w", encoding="utf8").write(teks)
    return p, durasi(p)


def klip(seg, nomor, total):
    out = os.path.join(KERJA, f"seg_{nomor:02d}.mp4")
    sumber = seg.get("sumber")
    layout = "kartu" if not sumber else ("hp" if os.path.basename(sumber).startswith("hp_") else "pc")
    bg = latar(seg, nomor, total, layout)
    suara, pjg = narasi(seg, nomor)
    dur = max(seg.get("durasi", 0), pjg + JEDA + 0.4, 4)
    audio = (["-i", suara] if suara else ["-f", "lavfi", "-i", "anullsrc=r=48000:cl=stereo"])
    af = f"adelay=400|400,apad,atrim=0:{dur:.2f},aresample=48000,aformat=channel_layouts=stereo"
    if not sumber:
        jalankan(["-loop", "1", "-t", f"{dur:.2f}", "-i", bg] + audio +
                 ["-filter_complex", f"[0:v]fps=30,format=yuv420p,fade=in:0:10,fade=out:st={dur-0.35:.2f}:d=0.35[v];[1:a]{af}[a]",
                  "-map", "[v]", "-map", "[a]", "-c:v", "libx264", "-crf", "20", "-c:a", "aac", "-b:a", "160k", "-t", f"{dur:.2f}", out])
        return out
    mulai, akhir = seg.get("mulai", 0), seg.get("akhir")
    pot = ["-ss", str(mulai)] + (["-to", str(akhir)] if akhir else [])
    if layout == "hp":
        skala, pos = "scale=-2:1000", "overlay=170+(560-w)/2:40"
    else:
        skala, pos = "scale=1260:-2", "overlay=60:(1080-h)/2-20"
    crop = f"crop={seg['crop']}," if seg.get("crop") else ""
    geser = ""
    if seg.get("geser"):  # rekaman jendela tinggi: geser pelan dari atas ke bawah
        geser = f",crop=1260:900:0:'min(ih-900,max(0,(t-1.5)/{max(dur-4,1):.2f}*(ih-900)))'"
    fc = (f"[1:v]setpts=(PTS-STARTPTS)/{seg.get('kecepatan', 1)},fps=30,{crop}{skala},"
          f"tpad=stop_mode=clone:stop_duration={dur:.2f}{geser}[v];"
          f"[0:v][v]{pos}:shortest=1,format=yuv420p,fade=in:0:8,fade=out:st={dur-0.35:.2f}:d=0.35[o];[2:a]{af}[a]")
    jalankan(["-loop", "1", "-i", bg] + pot + ["-i", sumber] + audio +
             ["-filter_complex", fc, "-map", "[o]", "-map", "[a]", "-c:v", "libx264", "-crf", "20",
              "-c:a", "aac", "-b:a", "160k", "-t", f"{dur:.2f}", out])
    return out


def main():
    total = len(SEGMEN)
    daftar = [klip(s, i + 1, total) for i, s in enumerate(SEGMEN)]
    with open(os.path.join(KERJA, "daftar.txt"), "w", encoding="utf8") as f:
        for p in daftar: f.write(f"file '{os.path.abspath(p)}'\n")
    jalankan(["-f", "concat", "-safe", "0", "-i", os.path.join(KERJA, "daftar.txt"), "-c", "copy", "-movflags", "+faststart", JUDUL_FILE])
    print("SELESAI:", os.path.abspath(JUDUL_FILE), round(durasi(JUDUL_FILE), 1), "detik")


if __name__ == "__main__":
    main()
