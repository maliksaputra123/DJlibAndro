#!/usr/bin/env python3
"""build-konteks.py - Menyusun KONTEKS-AI.md v2 dari kartu/*.md + CATATAN-SESI.md + git.

Patuh pada PRD v2.0 §16:
- Header mesin-baca: schema: 2, generated (ISO-8601 +07:00), repo_heads
- Urutan baku 11 bagian
- Ukuran <= 25 KB (25.600 byte)
- Tanpa rahasia, tanpa em dash
"""

import os
import re
import json
import subprocess
from datetime import datetime, timezone, timedelta

PANDUAN_DIR = os.path.dirname(os.path.abspath(__file__))
KARTU_DIR = os.path.join(PANDUAN_DIR, "kartu")
CATATAN_PATH = os.path.join(PANDUAN_DIR, "CATATAN-SESI.md")
OUTPUT_PATH = os.path.join(PANDUAN_DIR, "KONTEKS-AI.md")
MAX_BYTES = 25600

WIB = timezone(timedelta(hours=7))

ACTIVE_REPOS = {
    "djlibandro": r"C:\08_VIBECODE_PROJECT\djlibandro",
    "rekorbox-to-vdj": r"C:\08_VIBECODE_PROJECT\rekorbox to virtual dj",
    "dj-hub": r"C:\08_VIBECODE_PROJECT\dj-hub",
}


def run_git(repo_path: str, args: list[str]) -> str:
    if not os.path.exists(os.path.join(repo_path, ".git")):
        return ""
    r = subprocess.run(
        ["git", "-C", repo_path] + args,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    return r.stdout.strip() if r.returncode == 0 else ""


def get_live_version(version_source: str, repo_path: str) -> str:
    if version_source.startswith("static:"):
        return version_source.split(":", 1)[1].strip()
    if version_source.startswith("gradle:"):
        rel = version_source.split(":", 1)[1].strip()
        fp = os.path.join(repo_path, rel)
        if os.path.exists(fp):
            txt = open(fp, encoding="utf-8", errors="replace").read()
            vn = re.search(r'versionName\s*=\s*"([^"]+)"', txt)
            vc = re.search(r"versionCode\s*=\s*(\d+)", txt)
            if vn and vc:
                return f"`{vn.group(1)}` (build {vc.group(1)})"
    elif version_source.startswith("python:"):
        rel = version_source.split(":", 1)[1].strip()
        fp = os.path.join(repo_path, rel)
        if os.path.exists(fp):
            txt = open(fp, encoding="utf-8", errors="replace").read()
            m = re.search(r'VERSION\s*=\s*"([^"]+)"', txt)
            if m:
                return f"`{m.group(1)}`"
    elif version_source.startswith("vdj_profile:"):
        rel = version_source.split(":", 1)[1].strip()
        fp = os.path.join(repo_path, rel)
        if os.path.exists(fp):
            obj = json.loads(open(fp, encoding="utf-8", errors="replace").read())
            upd = str(obj.get("updatedAt", ""))[:10]
            tgt = obj.get("vdjTargetVersion", "")
            return f"Profil `{upd}` ({tgt})"
    return "BELUM DIKETAHUI"


def parse_single_card(path: str) -> dict:
    txt = open(path, encoding="utf-8", errors="replace").read()
    meta = {}
    for key in ("id", "git_repo_path", "version_source"):
        m = re.search(rf"-\s*`{key}`:\s*`([^`]+)`", txt)
        meta[key] = m.group(1).strip() if m else ""
    fields = {}
    for line in txt.splitlines():
        if line.startswith("|") and not line.startswith("|---") and not line.startswith("| Bidang"):
            parts = [p.strip() for p in line.strip("|").split("|")]
            if len(parts) >= 2:
                fields[parts[0]] = parts[1]
    meta["fields"] = fields
    return meta


def parse_archive_card(path: str) -> list[list[str]]:
    if not os.path.exists(path):
        return []
    txt = open(path, encoding="utf-8", errors="replace").read()
    rows = []
    for line in txt.splitlines():
        if line.startswith("|") and not line.startswith("|---") and not line.startswith("| Nama"):
            parts = [p.strip() for p in line.strip("|").split("|")]
            if len(parts) >= 6:
                rows.append(parts[:6])
    return rows


def parse_last_sessions(path: str, limit: int = 10) -> list[str]:
    if not os.path.exists(path):
        return []
    txt = open(path, encoding="utf-8", errors="replace").read()
    rows = []
    for line in txt.splitlines():
        if line.startswith("| 20"):
            rows.append(line.strip())
    return rows[-limit:]


def main() -> None:
    now = datetime.now(WIB).replace(microsecond=0)
    generated_iso = now.isoformat()
    today_str = now.strftime("%Y-%m-%d")

    repo_heads = {}
    repo_commit_dates = {}
    for name, rpath in ACTIVE_REPOS.items():
        head = run_git(rpath, ["rev-parse", "--short", "HEAD"]) or "NONE"
        cdate = run_git(rpath, ["log", "-1", "--format=%cI"]) or "NONE"
        repo_heads[name] = head
        repo_commit_dates[name] = cdate

    # Load main cards in deterministic order
    card_order = [
        "djlibandro.md",
        "dj-crate.md",
        "rekorbox-to-vdj.md",
        "dj-hub.md",
        "library-spec.md",
    ]
    app_rows = []
    for cname in card_order:
        cpath = os.path.join(KARTU_DIR, cname)
        if not os.path.exists(cpath):
            continue
        card = parse_single_card(cpath)
        f = card["fields"]
        repo_p = card["git_repo_path"]
        live_ver = get_live_version(card["version_source"], repo_p) if repo_p != "NONE" else f.get("Versi", "-")
        head_tag = ""
        if repo_p != "NONE" and os.path.exists(os.path.join(repo_p, ".git")):
            h = run_git(repo_p, ["rev-parse", "--short", "HEAD"])
            if h:
                head_tag = f" (`{h}`)"
        app_rows.append(
            f"| {f.get('Nama', '-')} | {f.get('Path', '-')} | {f.get('Repo GitHub', '-')}{head_tag} | {live_ver} | {f.get('Status', '-')} | {f.get('Perintah build/test', '-')} |"
        )

    # Append archived & out-of-PRD rows from kartu/arsip-dan-lainnya.md
    for row in parse_archive_card(os.path.join(KARTU_DIR, "arsip-dan-lainnya.md")):
        app_rows.append("| " + " | ".join(row) + " |")

    sessions = parse_last_sessions(CATATAN_PATH, limit=10)
    sessions_block = "\n".join(sessions) if sessions else "| BELUM ADA | - | - | - | - | - |"

    repo_heads_yaml = "\n".join(f"  {k}: {v}" for k, v in repo_heads.items())

    doc = f"""---
schema: 2
generated: {generated_iso}
repo_heads:
{repo_heads_yaml}
---

# KONTEKS-AI v2 (File Konteks Tunggal Proyek Malik)

Terakhir dicek: {today_str} (dibangun otomatis oleh `build-konteks.py`; jangan edit manual)

## 1. Cara Memakai File Ini
- **AI di chat web (tanpa akses PC):** Cukup baca file ini sampai habis. Semua inti (aplikasi, path, arsitektur Library Spec v1, aturan, dan keputusan final) sudah ada langsung di sini. Jangan menebak isi kode; minta Malik menempel file bila perlu detail.
- **AI dengan akses PC (Antigravity / Codex / Claude Code):** Baca file ini dulu, lalu buka `C:\\08_VIBECODE_PROJECT\\00_PUSAT_PANDUAN\\PRD\\dj-environment-prd.md` (v2.0 FINAL) dan `ACUAN.md` pada repo yang disentuh.
- **Cara memperbarui:** Ubah sumber di `kartu\\*.md` atau `CATATAN-SESI.md`, lalu jalankan `python build-konteks.py` dan `cek-panduan.ps1`.

## 2. Siapa Malik & Aturan Komunikasi
| Hal | Aturan |
|---|---|
| Pemilik | Malik (DJ dan pembuat aplikasi pribadi, bukan tim korporat). |
| Bahasa | Indonesia santai dan sederhana untuk dokumen/chat; istilah teknis diberi penjelasan singkat; UI aplikasi `djlibandro` tetap bahasa Inggris. |
| Format | Pakai tabel ringkas, hindari paragraf panjang. |
| Anti-asumsi | Bila ambigu atau fakta belum ada, STOP dan tanya Malik dengan bahasa non-teknis. Tulis `BELUM DIKETAHUI` bila tidak ada sumber. |
| Kejujuran bukti | Dilarang klaim selesai/lulus tanpa output nyata perintah/tes. |

## 3. Aturan Lintas Proyek & Penutup Sesi (PRD §14)
1. **Dilarang keras:** hapus/timpa file lagu atau data pengguna; `fallbackToDestructiveMigration`; force-push; menulis rahasia (password, API key, token, isi keystore) ke dokumen/git; mengubah folder buatan Malik di `E:\\MAIN\\LIBRARY DJ`; menaruh database SQLite di folder yang disinkron; memakai salinan lama `C:\\djlibandro`.
2. **Pemindahan/pengarsipan folder lama:** wajib izin Malik per item, selalu pindah ke `C:\\08_VIBECODE_PROJECT\\_ARSIP\\`, tidak menghapus.
3. **Satu fase per sesi:** patuhi gerbang §11/§12 PRD, jangan loncat fase.
4. **Aturan Penutup Sesi (WAJIB sebelum menyatakan selesai):** (1) perbarui `KONTEKS-AI.md` lewat `build-konteks.py`; (2) tambah 1 baris baru di `CATATAN-SESI.md`; (3) perbarui `02-APP-*.md` + `ACUAN.md`/`CHANGELOG.md` repo; (4) jalankan `cek-panduan.ps1` dan lampirkan hasilnya; (5) catat path baru di `00-MULAI-DI-SINI.md`; (6) salin `KONTEKS-AI.md` ke `E:\\MAIN\\LIBRARY DJ\\_TOOLS\\` setelah folder `_TOOLS` ada (mulai P2).

## 4. Peta Arsitektur & Ringkasan Library Spec v1 (PRD §01, §07)
**Prinsip:** Satu library, banyak pintu, tanpa otak pusat. Library Malik adalah folder mandiri `E:\\MAIN\\LIBRARY DJ` (AMD-006) di HDD portabel yang bisa dicolok ke laptop/PC mana saja.
- **Alur:** `SoundCloud (link gratis/browser) · Soulseek (slskd di PC) · browser · file manual` -> **`E:\\MAIN\\LIBRARY DJ` (HDD)** <-> **HP Poco X8 Pro** (`Music/DJLIB`, Syncthing dua arah, salinan penuh) & **Laptop/PC mana pun** -> **VirtualDJ 2026 + DDJ-FLX4**.
- **Library Spec v1** (kontrak tunggal di `00_PUSAT_PANDUAN\\spec\\`, selesai di P1): semua perangkat setara, menulis catatan perubahan ke log event per perangkat (`_HUB\\events\\`) agar tidak bentrok; cache SQLite hanya lokal per perangkat (`%LOCALAPPDATA%\\djhub\\` di PC, Room v6 di HP), tidak disinkron; file lama Malik di `E:\\MAIN\\LIBRARY DJ` tidak diubah; folder sistem baru berawalan `_` (`_MASUK`, `_KARANTINA`, `_HUB`, `_TOOLS`).

## 5. Tabel Aplikasi & Proyek
| Nama | Path | Repo | Versi | Status | Perintah build/test |
|---|---|---|---|---|---|
{chr(10).join(app_rows)}

## 6. Path Penting (Tanpa Rahasia)
| Peran | Path | Catatan |
|---|---|---|
| Pusat Panduan (repo git lokal) | `C:\\08_VIBECODE_PROJECT\\00_PUSAT_PANDUAN` | Repo privat lokal `dj-environment-docs` (berisi `PRD\\`, `kartu\\`, `spec\\`, `build-konteks.py`, `cek-panduan.ps1`) |
| PRD Final v2.0 | `C:\\08_VIBECODE_PROJECT\\00_PUSAT_PANDUAN\\PRD\\dj-environment-prd.md` | Sumber kebenaran arsitektur & keputusan final §18 |
| Library Pusat DJ (HDD, AMD-006) | `E:\\MAIN\\LIBRARY DJ` | Folder buatan Malik (`FILE LAGU`, `ARTWORK`, dll.) tidak diubah; penanda `E:\\MAIN\\LIBRARY DJ\\.djlib\\library.json` dibuat di P1; `E:\\LIBRARY DJ` lama kosong (tidak dipakai) |
| Backup Audio H0 (T3) | `C:\\backup\\audio` | Salinan penuh terverifikasi SHA-256 100% dari `E:\\MAIN\\LIBRARY DJ` (`robocopy /E`) |
| Lokasi rahasia keystore `djlibandro` (TANPA nilai) | `C:\\08_VIBECODE_PROJECT\\djlibandro\\keystore.properties` (baris 1-3), `app\\release.jks`, backup `C:\\backup\\keystore\\` | Jangan pernah salin nilainya atau commit ke git |
| Arsip pemindahan (rencana) | `C:\\08_VIBECODE_PROJECT\\_ARSIP` | Tujuan pengarsipan aman setelah izin Malik per item |
| ADB Android SDK | `C:\\Users\\BAJAK-LAUT\\AppData\\Local\\Android\\Sdk\\platform-tools\\adb.exe` | Belum di PATH global |

## 7. Perangkat & Jaringan
| Kategori | Detail Terverifikasi |
|---|---|
| PC Utama | Windows 11 IoT Enterprise LTSC (build 26100), RTX 3050 6 GB, RAM 12 GB. |
| Drive PC | `C:` SSD 512 GB (NTFS, sisa ~164 GB, kode & backup) · `E:` HDD Seagate 500 GB (exFAT, sisa ~374 GB, Library DJ, wajib eject aman) · `J:` USB 124 GB (`PIONEER`, `VirtualDJ`) · `D:` SSD lama sudah dijual. |
| HP Utama | Poco X8 Pro (`2511FPC34G` / `klee`, serial ADB `9XOJCIHAQGNBT8VW`, Android 16 / API 36, `390x848 dp`, 120 Hz, RAM 12 GB, HyperOS). Samsung Galaxy J7 Prime resmi pensiun. |
| Perangkat & Software DJ | Pioneer DDJ-FLX4 (`PIFLX4`), Novation Launchpad Mini MK1, VirtualDJ 2026 (b9644), Rekordbox 7.2.19, djay Pro, Serato 4.0.8. |
| Alat Dev | Antigravity, Git 2.55, Python 3.13.18 & `py -3.14`, Node 24, OpenJDK 17, Rust 1.98, PowerShell 5.1. `slskd` & `Syncthing` belum terpasang (dipasang di P4/P5). |
| Jaringan (rencana P4/P5) | HTTP LAN + bearer token terenkripsi (IP privat saja) untuk `slskd`; Syncthing P2P 2 arah; Tailscale opsional untuk luar rumah. |

## 8. Keputusan Terkunci (PRD §18 — FINAL, Jangan Diubah Tanpa Amandemen)
- **18A (Dikunci Malik + AMD-006):** (1) Library = `E:\\MAIN\\LIBRARY DJ` portabel di HDD; (2) isi lama buatan Malik tidak diubah; (3) semua perangkat setara menulis langsung ke library; (4) semua sumber (Soulseek, SoundCloud, browser, manual) tercatat & terlihat 2 arah PC-HP; (5) pengembangan tanpa pindah-pindah file; (6) semua data lagu & zona kerja di HDD `E:`; (7) semua lagu disalin ke HP (bila ruang kurang < ukuran + 20%, hanya crate pilihan, §17-R5); (8) Soulseek dicari & diunduh dari `djlibandro`; (9) terintegrasi VirtualDJ; (10) P0 dokumentasi & perapian dulu.
- **18B (Integrasi FINAL):** `U1` tanpa otak pusat (event log per perangkat + cache SQLite lokal); `U2` Library Spec v1 + `libcore` Python & Kotlin; `U3` DJ Hub Lite portabel di `_TOOLS\\`; `U4` file lama utuh, identitas pakai hash audio; `U5` HP ikut tulis tag (uji spike T0, fallback event); `U6` host Soulseek = `slskd` di PC; `U7` Syncthing 2 arah + versioning + huruf drive `E:`; `U8` tanpa hapus otomatis (hapus = `_KARANTINA`), duplikat hanya ditandai; `U9` nama `Artis - Judul (Mix).ext` tanpa folder per-genre; `U10` tanpa transcode; `U11` database VDJ tidak disentuh & tidak disinkron; `U12` `DJLib` & `SCDL Exporter` diarsipkan; `U13` Rekordbox/Serato/djay di luar MVP; `U14` HTTP LAN + bearer token (IP privat) + Tailscale opsional; `U15` `djlibandro` offline-first, SoundCloud = tautan resmi/gerbang gratis browser.
- **18C (Aturan Lama Tetap):** Dark mode only (Apple Music), UI Inggris / dokumen Indonesia, tanpa BPM/Key di `djlibandro`/Hub, tanpa UI backup/restore manual baru di `djlibandro`, Room migrasi non-destruktif + tes, `PlaybackService` `exported=false` (DR-001), Poco X8 Pro (janky < 1%, p95 <= 11 ms), `rekorbox to virtual dj` & `.djcrate` v1 tidak dirusak, `C:\\djlibandro` arsip dilarang dipakai, dilarang force-push, backup terverifikasi sebelum P2, GitHub Release `v1.6.4` tunggu izin Malik.

## 9. Pekerjaan Berjalan & Fase Aktif
- **Fase aktif:** **P2 (`libcore-py` + DJ Hub Lite)** selesai pada {today_str} (`C:\\08_VIBECODE_PROJECT\\dj-hub` v0.1.0, 11/11 unit+spec test, uji 200 file `C:\\dj-test` lulus 100%, `dj-hub-lite.exe` & `fpcalc` 1.6.2 di `_TOOLS\\`, `KONTEKS-AI.md` disalin ke `_TOOLS\\`, 426/426 file asli `E:\\MAIN\\LIBRARY DJ` utuh; laporan `laporan\\P2-dj-hub.md`).
- **Fase berikutnya:** **P3 (`libcore-kt` + `djlibandro` Local Library + Add Track)** — mulai hanya setelah Malik menyetujui akhir P2 dan menyambungkan Poco X8 Pro untuk spike storage & T0.

## 10. Pertanyaan Terbuka untuk Malik
1. Kapan Poco X8 Pro siap disambungkan via USB (`adb`) untuk masuk ke **Fase P3** (spike akses penyimpanan Android 16 & spike T0 tulis tag)?
2. Kapan isi `E:\\MAIN\\LIBRARY DJ\\FILE LAGU` siap untuk adopsi nyata (AMD-008: saat ini adopsi library asli masih ditunda menunggu aba-aba Malik)?
3. Apakah repo lokal `00_PUSAT_PANDUAN` dan `dj-hub` nanti mau dibuatkan remote GitHub privat atau tetap lokal dulu?

## 11. Riwayat 10 Sesi Terakhir (dari `CATATAN-SESI.md`)
| Tanggal | AI / Alat | Aplikasi | Yang Diubah | Hasil Tes / Verifikasi | Sisa Kerja |
|---|---|---|---|---|---|
{sessions_block}
"""

    # Ensure zero em dashes
    doc = doc.replace("\u2014", "-")

    encoded = doc.encode("utf-8")
    if len(encoded) > MAX_BYTES:
        raise RuntimeError(
            f"KONTEKS-AI.md melebihi batas 25 KB ({len(encoded)} byte > {MAX_BYTES} byte)!"
        )

    with open(OUTPUT_PATH, "w", encoding="utf-8", newline="\n") as f:
        f.write(doc)

    print(f"OK: {OUTPUT_PATH} berhasil dibangun ({len(encoded)} byte / {MAX_BYTES} byte, {len(doc.splitlines())} baris).")


if __name__ == "__main__":
    main()
