#!/usr/bin/env python3
"""build-konteks.py - Menyusun KONTEKS-AI.md v2 (Monorepo AMD-011) dari kartu/*.md + CATATAN-SESI.md + git.

Patuh pada PRD v2.0 §16 + AMD-011:
- Header mesin-baca: schema: 2, generated (ISO-8601 +07:00), repo_heads (1 entri: djlibandro)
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
REPO_ROOT = os.path.dirname(PANDUAN_DIR)
KARTU_DIR = os.path.join(PANDUAN_DIR, "kartu")
CATATAN_PATH = os.path.join(PANDUAN_DIR, "CATATAN-SESI.md")
OUTPUT_PATH = os.path.join(PANDUAN_DIR, "KONTEKS-AI.md")
MAX_BYTES = 25600
WIB = timezone(timedelta(hours=7))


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
        fp = os.path.join(repo_path, version_source.split(":", 1)[1].strip())
        if os.path.exists(fp):
            txt = open(fp, encoding="utf-8", errors="replace").read()
            vn = re.search(r'versionName\s*=\s*"([^"]+)"', txt)
            vc = re.search(r"versionCode\s*=\s*(\d+)", txt)
            if vn and vc:
                return f"`{vn.group(1)}` (build {vc.group(1)})"
    elif version_source.startswith("python:"):
        fp = os.path.join(repo_path, version_source.split(":", 1)[1].strip())
        if os.path.exists(fp):
            txt = open(fp, encoding="utf-8", errors="replace").read()
            m = re.search(r'VERSION\s*=\s*"([^"]+)"', txt)
            if m:
                return f"`{m.group(1)}`"
    elif version_source.startswith("vdj_profile:"):
        fp = os.path.join(repo_path, version_source.split(":", 1)[1].strip())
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
    return [line.strip() for line in txt.splitlines() if line.startswith("| 20")][-limit:]


def main() -> None:
    now = datetime.now(WIB).replace(microsecond=0)
    generated_iso = now.isoformat()
    today_str = now.strftime("%Y-%m-%d")

    mono_head = run_git(REPO_ROOT, ["rev-parse", "--short", "HEAD"]) or "NONE"

    card_order = [
        "djlibandro.md",
        "dj-crate.md",
        "dj-hub.md",
        "rekorbox-to-vdj.md",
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
        head_tag = f" (`{mono_head}`)" if repo_p != "NONE" else ""
        app_rows.append(
            f"| {f.get('Nama', '-')} | {f.get('Path', '-')} | {f.get('Repo GitHub', '-')}{head_tag} | {live_ver} | {f.get('Status', '-')} | {f.get('Perintah build/test', '-')} |"
        )

    for row in parse_archive_card(os.path.join(KARTU_DIR, "arsip-dan-lainnya.md")):
        app_rows.append("| " + " | ".join(row) + " |")

    sessions = parse_last_sessions(CATATAN_PATH, limit=10)
    sessions_block = "\n".join(sessions) if sessions else "| BELUM ADA | - | - | - | - | - |"

    doc = f"""---
schema: 2
generated: {generated_iso}
repo_heads:
  djlibandro: {mono_head}
---

# KONTEKS-AI v2 (File Konteks Tunggal Monorepo Malik)

Terakhir dicek: {today_str} (dibangun otomatis oleh `00_PUSAT_PANDUAN\\build-konteks.py`; jangan edit manual)

## 1. Cara Memakai File Ini
- **AI di chat web (tanpa akses PC):** Cukup baca file ini sampai habis. Semua inti (monorepo `djlibandro`, path, arsitektur Library Spec v1, aturan, dan keputusan final) sudah ada langsung di sini. Jangan menebak isi kode; minta Malik menempel file bila perlu detail.
- **AI dengan akses PC (Antigravity / Codex / Claude Code):** Baca file ini dulu, lalu buka `C:\\08_VIBECODE_PROJECT\\djlibandro\\00_PUSAT_PANDUAN\\PRD\\dj-environment-prd.md` (v2.0 FINAL + AMD-006..011) dan `ACUAN.md` komponen yang disentuh.
- **Cara memperbarui:** Ubah sumber di `00_PUSAT_PANDUAN\\kartu\\*.md` atau `CATATAN-SESI.md`, lalu jalankan `python 00_PUSAT_PANDUAN\\build-konteks.py` dan `00_PUSAT_PANDUAN\\cek-panduan.ps1`.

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
2. **Pemindahan/pengarsipan folder lama:** wajib izin Malik per item, selalu pindah ke `C:\\08_VIBECODE_PROJECT\\_ARSIP\\` (di luar repo), tidak menghapus.
3. **Satu fase per sesi:** patuhi gerbang §11/§12 PRD, jangan loncat fase.
4. **Aturan Penutup Sesi (WAJIB sebelum menyatakan selesai):** (1) perbarui `KONTEKS-AI.md` lewat `00_PUSAT_PANDUAN\\build-konteks.py`; (2) tambah 1 baris baru di `CATATAN-SESI.md`; (3) perbarui `kartu\\*.md` + `ACUAN.md`/`CHANGELOG.md`; (4) jalankan `00_PUSAT_PANDUAN\\cek-panduan.ps1` (`EXIT 0`) dan lampirkan hasilnya; (5) catat path baru di `00-MULAI-DI-SINI.md`; (6) salin `KONTEKS-AI.md` ke `E:\\MAIN\\LIBRARY DJ\\_TOOLS\\` bila sesi menyentuh `E:`.

## 4. Peta Arsitektur & Ringkasan Library Spec v1 (PRD §01, §07, AMD-011)
**Prinsip:** Satu library, banyak pintu, tanpa otak pusat; seluruh kode & panduan berada dalam **satu monorepo** `C:\\08_VIBECODE_PROJECT\\djlibandro` (`app\\`, `desktop\\`, `hub\\`, `vdj-profile\\`, `00_PUSAT_PANDUAN\\`).
- **Alur:** `SoundCloud (link gratis/browser) · Soulseek (slskd di PC) · browser · file manual` -> **`E:\\MAIN\\LIBRARY DJ` (HDD)** <-> **HP Poco X8 Pro** (`Music/DJLIB`, Syncthing dua arah, salinan penuh) & **Laptop/PC mana pun** -> **VirtualDJ 2026 + DDJ-FLX4**.
- **Library Spec v1** (`00_PUSAT_PANDUAN\\spec\\`, v1.1, `34/34 PASS`): semua perangkat setara, menulis log event per perangkat (`_HUB\\events\\`); cache SQLite hanya lokal (`%LOCALAPPDATA%\\djhub\\` di PC, Room v6 di HP), tidak disinkron; file Malik di `E:\\MAIN\\LIBRARY DJ` tidak diubah; lagu baru aplikasi mendarat di `FILE LAGU\\_BARU\\`.

## 5. Tabel Komponen & Proyek (Monorepo `djlibandro` + Arsip)
| Nama | Path | Repo | Versi | Status | Perintah build/test |
|---|---|---|---|---|---|
{chr(10).join(app_rows)}

## 6. Path Penting (Tanpa Rahasia)
| Peran | Path | Catatan |
|---|---|---|
| Monorepo Induk (AMD-011) | `C:\\08_VIBECODE_PROJECT\\djlibandro` | Satu repo git lokal `main` berisi `app\\`, `desktop\\`, `hub\\`, `vdj-profile\\`, `00_PUSAT_PANDUAN\\` |
| Pusat Panduan & PRD v2.0 | `C:\\08_VIBECODE_PROJECT\\djlibandro\\00_PUSAT_PANDUAN\\PRD\\dj-environment-prd.md` | Sumber kebenaran §18 + AMD-006..021 |
| Library Pusat DJ (HDD, AMD-006) | `E:\\MAIN\\LIBRARY DJ` | Penanda `E:\\MAIN\\LIBRARY DJ\\.djlib\\library.json`; `_TOOLS\\dj-hub-lite\\`, `_TOOLS\\bin\\fpcalc.exe`, `_TOOLS\\KONTEKS-AI.md` |
| Backup Audio H0 (T3) | `C:\\backup\\audio` | Salinan penuh terverifikasi SHA-256 `425/425 MATCH` dari `E:\\MAIN\\LIBRARY DJ` |
| Lokasi rahasia keystore `djlibandro` (TANPA nilai) | `C:\\08_VIBECODE_PROJECT\\djlibandro\\keystore.properties` (baris 1-3), `app\\release.jks`, backup `C:\\backup\\keystore\\` | Jangan pernah salin nilainya atau commit ke git |
| Arsip pemindahan (di luar repo) | `C:\\08_VIBECODE_PROJECT\\_ARSIP` | Berisi arsip lama & `konsolidasi_20261217\\` (sumber lama sebelum konsolidasi) |
| ADB Android SDK | `C:\\Users\\BAJAK-LAUT\\AppData\\Local\\Android\\Sdk\\platform-tools\\adb.exe` | Belum di PATH global |
| `slskd 0.26.2` & Share OPSI 2 (lokal) | `%LOCALAPPDATA%\\djhub\\slskd\\` · `C:\\dj-share` (kosong) | Tidak disinkron/git; autostart `Startup\\DJHub-Slskd.lnk` & `Startup\\DJHub-Watcher.lnk` |
| Backup DB VirtualDJ (P6) & Panduan | `C:\\backup\\vdj\\20261217_p6_pre_v0` · `00_PUSAT_PANDUAN\\PANDUAN-VIRTUALDJ.md` | Cadangan tambah-saja `%LOCALAPPDATA%\\VirtualDJ` (`51` file, SHA-256 cocok); DB asli utuh |

## 7. Perangkat & Jaringan
| Kategori | Detail Terverifikasi |
|---|---|
| PC Utama | Windows 11 IoT Enterprise LTSC (build 26100), RTX 3050 6 GB, RAM 12 GB. |
| Drive PC | `C:` SSD 512 GB (NTFS, sisa ~150 GB) · `E:` HDD Seagate 500 GB (`USB`, `exFAT`, `Healthy`, sisa ~348 GB, Library DJ, wajib eject aman) · `J:` USB 124 GB (label `DJ`, **FAT32**, kosong sejak 2026-12-18 untuk membangun ulang library club) · `D:` SSD lama dijual. |
| HP Utama | Poco X8 Pro (`2511FPC34G` / `klee`, serial ADB `9XOJCIHAQGNBT8VW`, Android 16 / API 36, `390x848 dp`, 120 Hz, RAM 12 GB, sisa ruang `386 GB`/`478 GB`, HyperOS). Samsung Galaxy J7 Prime resmi pensiun. |
| Perangkat & Software DJ | Pioneer DDJ-FLX4 (`PIFLX4`), Novation Launchpad Mini MK1, VirtualDJ 2026 (b9644), Rekordbox 7.2.19, djay Pro, Serato 4.0.8. |
| Alat Dev | Antigravity, Git 2.55, Python 3.13.18 & `py -3.14` (PyInstaller 6.22.3, pytest 9.1.1), Node 24, OpenJDK 17, Rust 1.98, PowerShell 5.1, `ffprobe`, `fpcalc` 1.6.2. `slskd` & `Syncthing` dipasang di P4/P5. |
| Jaringan (rencana P4/P5) | HTTP LAN + bearer token terenkripsi (IP privat saja) untuk `slskd`; Syncthing P2P 2 arah; Tailscale opsional untuk luar rumah. |

## 8. Keputusan Terkunci (PRD §18 + AMD-006..021 - FINAL)
- **18A (Dikunci Malik + AMD-006..011):** (1) Library = `E:\\MAIN\\LIBRARY DJ` portabel di HDD; (2) isi lama buatan Malik tidak diubah; (3) semua perangkat setara menulis langsung ke library; (4) semua sumber tercatat & terlihat 2 arah PC-HP; (5) pengembangan tanpa pindah-pindah file; (6) semua data lagu & zona kerja di HDD `E:`; (7) semua lagu disalin ke HP (§17-R5); (8) Soulseek dicari & diunduh dari `djlibandro`; (9) terintegrasi VirtualDJ; (10) P0-P2 + Fase K konsolidasi monorepo `djlibandro` (AMD-011).
- **18B (Integrasi FINAL):** `U1` tanpa otak pusat (event log per perangkat + cache SQLite lokal); `U2` Library Spec v1 + `libcore` Python & Kotlin; `U3` DJ Hub Lite portabel di `_TOOLS\\`; `U4` file lama utuh, identitas pakai hash audio; `U5` HP ikut tulis tag (uji T0, fallback event); `U6` host Soulseek = `slskd` di PC; `U7` Syncthing 2 arah + versioning + huruf drive `E:`; `U8` tanpa hapus otomatis (hapus = `_KARANTINA`), duplikat hanya ditandai; `U9` nama `Artis - Judul (Mix).ext` (untuk file baru aplikasi di `FILE LAGU\\_BARU\\`, AMD-008); `U10` tanpa transcode; `U11` database VDJ tidak disentuh & tidak disinkron; `U12` `DJLib` & `SCDL Exporter` diarsipkan; `U13` Rekordbox/Serato/djay di luar MVP; `U14` HTTP LAN + bearer token (IP privat) + Tailscale opsional; `U15` `djlibandro` offline-first, SoundCloud = tautan resmi/gerbang gratis browser.
- **18C (Aturan Lama Tetap):** Dark mode only (Apple Music), UI Inggris / dokumen Indonesia, tanpa BPM/Key di `djlibandro`/Hub, tanpa UI backup manual baru di `djlibandro`, Room migrasi non-destruktif + tes, `PlaybackService` `exported=false` (DR-001), Poco X8 Pro (janky < 1%, p95 <= 11 ms), `vdj-profile` & `.djcrate` v1 tidak dirusak, `C:\\djlibandro` arsip dilarang dipakai, dilarang force-push, backup terverifikasi sebelum P2 (lulus H0), GitHub Release `v1.6.4` tunggu izin Malik.

## 9. Pekerjaan Berjalan & Fase Aktif
- **Status fase (diselaraskan sampai AMD-023):** **P0-P5** selesai/lulus (`P4`: Y0/Y1 `belum diuji` per AMD-015/016; `P5`: Soulseek E2E 2/2 MATCH, `djlibandro` v1.8.0 b31) · **P6 (VirtualDJ, PC utama; laptop kedua `BELUM TERBUKTI`)**: **V0 LULUS** untuk crate & kolom (AMD-021, 5/5 crate Opsi A terbukti via UI otomatis + screenshot `C:\\dj-test\\v0\\bukti\\`, `hub` `18/18` OK, `validate_spec` `67/67` PASS termasuk fixture S8 Comment idempoten; `_CRATES\\` satu arah tidak disinkron/backup; impor VDJ->Hub = backlog **B2**); **V1 stem LULUS (AMD-022)**; uji FLX4 & laptop kedua `BELUM TERBUKTI` · **P7 (SoundCloud + dasbor) lulus uji nonfisik** (AMD-023: `link-sources`, `dashboard`, tab Library Hub DJ Crate 0.2.0, impor Download HP) · **P8 lulus nonfisik** (2026-12-18: E2E 5 sumber PC⇄Poco, `hub audit` 194 file 0 rusak, `hub\\scripts\\cek-mingguan.ps1`, `PANDUAN-HARIAN.md`, rilis `djlibandro` 1.8.0 b31 terpasang, 1.770 lagu utuh).
- **Langkah berikutnya:** Semua tes fisik (chkdsk `E:`, folder unduhan browser, DDJ-FLX4, Y0, laptop kedua) dilewati atas keputusan Malik dan tetap terbuka: checklist `laporan\\P7-soundcloud-dasbor.md` §5. Saran pengembangan menunggu keputusan Malik: `laporan\\P8-uji-penuh-rutinitas.md` §7 (bangun ulang `_TOOLS\\dj-hub-lite` sebelum laptop kedua).

## 10. Pertanyaan Terbuka untuk Malik
1. Hasil checklist tes fisik P6 (V0 visual, V1 stem setelah pindah lagu, pengaturan `stemsSavedFolder` ke `_STEMS`, dan tombol DDJ-FLX4).
2. Kapan `E:\\MAIN\\LIBRARY DJ\\FILE LAGU` siap untuk adopsi nyata (AMD-008) & kapan tes fisik gabungan dijadwalkan?
3. Opsional P5: jalankan 1 baris Firewall Admin PowerShell untuk LAN port `5030` bila ingin cari langsung dari HP saat satu Wi-Fi.

## 11. Riwayat 10 Sesi Terakhir (dari `CATATAN-SESI.md`)
| Tanggal | AI / Alat | Aplikasi | Yang Diubah | Hasil Tes / Verifikasi | Sisa Kerja |
|---|---|---|---|---|---|
{sessions_block}
"""

    doc = doc.replace("\u2014", "-")
    encoded = doc.encode("utf-8")
    if len(encoded) > MAX_BYTES:
        raise RuntimeError(f"KONTEKS-AI.md melebihi batas 25 KB ({len(encoded)} byte > {MAX_BYTES} byte)!")

    with open(OUTPUT_PATH, "w", encoding="utf-8", newline="\n") as f:
        f.write(doc)

    print(f"OK: {OUTPUT_PATH} berhasil dibangun ({len(encoded)} byte / {MAX_BYTES} byte, {len(doc.splitlines())} baris).")


if __name__ == "__main__":
    main()
