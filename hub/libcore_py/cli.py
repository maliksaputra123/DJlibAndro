"""CLI utama DJ Hub Lite (portabel di HDD _TOOLS\\, default dry-run)."""

import argparse
import json
import sys
import time
from pathlib import Path

from . import VERSION
from .appdata_backup import backup_appdata
from .backup import backup_audio
from .exporters.vdj import (
    apply_mytags_from_events,
    export_crates_vdj,
    export_prepare_stems_m3u,
    scan_stems_status,
)
from .audit import audit_library
from .club_check import TARGETS, club_check
from .dashboard import build_dashboard
from .doctor import run_doctor
from .ingest import adopt_library, process_masuk
from .marker import find_library_root, load_library_marker, scan_drives_for_library
from .reconciler import reconcile_to_db
from .services import (
    SERVICES,
    phone_connection_info,
    service_status,
    start_service,
    write_library_heartbeat,
    write_watcher_heartbeat,
)
from .soulseek_worker import process_download_requests
from .sources import link_sources


def _resolve_root(arg_root: str | None) -> Path:
    if arg_root:
        return Path(arg_root).resolve()
    cwd_root = find_library_root(Path.cwd())
    if cwd_root:
        return cwd_root
    scanned = scan_drives_for_library()
    if scanned:
        return scanned[0]
    raise SystemExit("Akar library (.djlib/library.json) tidak ditemukan. Gunakan --root <path>.")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="dj-hub", description=f"DJ Hub Lite v{VERSION} (Library Spec v1)")
    parser.add_argument("--root", help="Path akar library (opsional; otomatis cari .djlib/library.json)")
    parser.add_argument("--device-id", default="pc_utama", help="ID perangkat penulis event (default: pc_utama)")
    parser.add_argument("--db", help="Override path SQLite cache lokal (wajib di luar library)")

    sub = parser.add_subparsers(dest="cmd", required=True)
    sub.add_parser("version", help="Tampilkan versi DJ Hub Lite")
    sub.add_parser("status", help="Tampilkan status penanda library & cache")
    sub.add_parser("doctor", help="Cek setup lengkap: library, layanan, HP, cek mingguan (hanya baca)")
    sub.add_parser("services", help="Status layanan PC: Hub Watcher, Syncthing, slskd (hanya baca)")
    p_start = sub.add_parser("start", help="Nyalakan layanan PC yang mati (lewat skrip Startup)")
    p_start.add_argument("service", choices=list(SERVICES) + ["all"])
    sub.add_parser("phone-info", help="Alamat PC untuk diisi di HP (Settings > Library & PC)")
    sub.add_parser("tray", help="Ikon tray DJ Hub: status layanan, Start, buka DJ Crate (butuh pystray)")
    p_dupes = sub.add_parser("dupes", help="Cari lagu dobel beda encode lewat sidik audio fpcalc (hanya laporan)")
    p_dupes.add_argument("--threshold", type=float, default=None, help="Ambang kemiripan 0..1 (default 0.85)")
    p_dupes.add_argument("--fpcalc", help="Path fpcalc.exe (default: _TOOLS/bin atau PATH)")

    p_adopt = sub.add_parser("adopt", help="Adopsi file audio dalam scope (default: dry-run)")
    p_adopt.add_argument("--apply", action="store_true", help="Tulis event nyata (tanpa flag = dry-run)")
    p_adopt.add_argument("--fpcalc", help="Path opsional fpcalc.exe untuk deteksi duplikat Chromaprint")

    p_ing = sub.add_parser("ingest", help="Proses file baru di _MASUK ke FILE LAGU/_BARU (default: dry-run)")
    p_ing.add_argument("--apply", action="store_true", help="Pindahkan file baru secara nyata (tanpa flag = dry-run)")

    p_rec = sub.add_parser("reconcile", help="Bangun/perbarui cache katalog SQLite lokal dari event")
    p_rec.add_argument("--no-rebuild", action="store_true", help="Jangan reset tabel sebelum reconcile")

    p_bak = sub.add_parser("backup-audio", help="Backup tambah-saja (robocopy /E) + verifikasi SHA-256")
    p_bak.add_argument("--dest", default=r"C:\backup\audio", help="Folder tujuan backup (default: C:\\backup\\audio)")

    p_app = sub.add_parser("backup-appdata", help="Salin database VirtualDJ & library djay ke folder bertanggal (tanpa timpa/hapus)")
    p_app.add_argument("--dest", default=r"C:\backup\app-data", help="Folder tujuan (default: C:\\backup\\app-data)")

    p_watch = sub.add_parser("watch", help="Pantau _MASUK dan download.requested berkala (default: dry-run)")
    p_watch.add_argument("--apply", action="store_true", help="Aktifkan mode nyata untuk file baru di _MASUK dan download.requested")
    p_watch.add_argument("--interval", type=int, default=5, help="Jeda cek dalam detik")
    p_watch.add_argument("--cycles", type=int, default=1, help="Jumlah siklus (0 = terus menerus)")
    p_watch.add_argument("--slskd-url", default="http://127.0.0.1:5030", help="URL API slskd lokal")

    p_req = sub.add_parser("process-requests", help="Proses event download.requested ke slskd lokal (default: dry-run)")
    p_req.add_argument("--apply", action="store_true", help="Kirim permintaan nyata ke slskd (tanpa flag = dry-run)")
    p_req.add_argument("--slskd-url", default="http://127.0.0.1:5030", help="URL API slskd lokal")

    p_vdj = sub.add_parser("export-vdj", help="Ekspor crate ke M3U8/.vdjfolder relatif & Siapkan Stems.m3u8 (default: dry-run)")
    p_vdj.add_argument("--apply", action="store_true", help="Tulis file ekspor nyata (tanpa flag = dry-run)")
    p_vdj.add_argument("--out-dir", help="Override folder tujuan ekspor (default: <root>/_CRATES)")
    p_vdj.add_argument("--stems-dir", help="Override folder _STEMS (default: <root>/_STEMS)")

    p_stems = sub.add_parser("stems-status", help="Tampilkan status dasbor 'stems siap X/Y' (AMD-010)")
    p_stems.add_argument("--stems-dir", help="Override folder _STEMS (default: <root>/_STEMS)")

    p_tags = sub.add_parser("apply-tags", help="Terapkan MyTag dari event log ke tag file audio (default: dry-run)")
    p_tags.add_argument("--apply", action="store_true", help="Tulis tag nyata ke file audio (tanpa flag = dry-run)")

    p_dash = sub.add_parser("dashboard", help="Tampilkan data dasbor Hub (hanya baca, P7)")
    p_dash.add_argument("--no-sync", action="store_true", help="Lewati cek Syncthing")

    p_audit = sub.add_parser("audit", help="Audit keutuhan library: katalog, file terbaca, backup (hanya baca, P8)")
    p_audit.add_argument("--backup", default=None, help=r"Folder backup untuk dibandingkan (mis. C:\backup\audio)")

    p_club = sub.add_parser("club-check", help="Cek crate siap dipakai di CDJ club: format, sample rate, ruang USB (hanya baca)")
    p_club.add_argument("--target", choices=list(TARGETS), default="cdj3000", help="Jenis pemutar di club (default cdj3000)")
    p_club.add_argument("--crate", help="Nama crate (default: semua crate)")
    p_club.add_argument("--all-songs", action="store_true", help="Cek semua lagu di folder library (berbasis berkas)")
    p_club.add_argument("--folder", help="Cek semua lagu di satu folder, mis. folder playlist")
    p_club.add_argument("--usb", help="Path flashdisk tujuan, mis. J:\\ (cek ruang kosong & sistem berkas)")

    p_cue = sub.add_parser("djay-cues", help="Pasang hot cue djay ke file lagu (tag Serato, terbaca VirtualDJ) (default: dry-run)")
    p_cue.add_argument("--usb", help="Ambil cue dari USB hasil ekspor djay (tanpa ini: dari database djay di PC)")
    p_cue.add_argument("--folder", help="Folder MP3 tujuan (default: FILE LAGU di library)")
    p_cue.add_argument("--apply", action="store_true", help="Tulis tag nyata (tanpa flag = dry-run)")
    p_cue.add_argument("--overwrite", action="store_true", help="Ganti tag Serato Markers2 yang sudah ada (cue Serato lama hilang)")

    p_link = sub.add_parser("link-sources", help="Tautkan link SoundCloud ke lagu katalog (default: dry-run)")
    p_link.add_argument("--apply", action="store_true", help="Tulis event source.linked nyata")

    args = parser.parse_args(argv)

    if args.cmd == "version":
        print(f"dj-hub {VERSION}")
        return 0

    if args.cmd == "services":
        print(json.dumps(service_status(), indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "start":
        names = list(SERVICES) if args.service == "all" else [args.service]
        res = {n: start_service(n) for n in names}
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0 if all(r.get("ok") for r in res.values()) else 1
    if args.cmd == "phone-info":
        print(json.dumps(phone_connection_info(), indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "tray":
        from .tray import main as tray_main
        return tray_main()

    if args.cmd == "backup-appdata":
        res = backup_appdata(args.dest)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0 if res["ok"] else 1

    if args.cmd == "doctor":
        try:
            droot = _resolve_root(args.root)
        except SystemExit:
            droot = None
        res = run_doctor(droot, args.device_id)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0 if res["overall"] != "bad" else 1

    root = _resolve_root(args.root)
    if args.cmd == "dupes":
        from .dupes import DEFAULT_THRESHOLD, find_duplicates
        res = find_duplicates(
            root,
            threshold=args.threshold if args.threshold is not None else DEFAULT_THRESHOLD,
            fpcalc=args.fpcalc,
            progress=lambda d, t: print(f"fingerprint {d}/{t}", file=sys.stderr) if d % 20 == 0 or d == t else None,
        )
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0 if res.get("ok") else 1
    if args.cmd == "status":
        marker = load_library_marker(root)
        print(json.dumps({"root": str(root), "marker": marker}, indent=2))
        return 0
    if args.cmd == "adopt":
        res = adopt_library(root, args.device_id, dry_run=not args.apply, fpcalc_path=args.fpcalc)
        print(json.dumps(res, indent=2))
        return 0
    if args.cmd == "ingest":
        res = process_masuk(root, args.device_id, dry_run=not args.apply)
        print(json.dumps(res, indent=2))
        return 0
    if args.cmd == "reconcile":
        res = reconcile_to_db(root, args.device_id, db_path=args.db, rebuild=not args.no_rebuild)
        print(json.dumps(res, indent=2))
        return 0
    if args.cmd == "backup-audio":
        res = backup_audio(root, args.dest)
        print(json.dumps(res, indent=2))
        return 0 if res["ok"] else 1
    if args.cmd == "process-requests":
        res = process_download_requests(root, args.device_id, slskd_url=args.slskd_url, dry_run=not args.apply)
        print(json.dumps(res, indent=2))
        return 0
    if args.cmd == "export-vdj":
        dry = not args.apply
        crates_res = export_crates_vdj(root, args.device_id, out_dir=args.out_dir, dry_run=dry)
        stems_res = export_prepare_stems_m3u(
            root, args.device_id, out_dir=args.out_dir, stems_dir=args.stems_dir, dry_run=dry
        )
        print(json.dumps({"crates_export": crates_res, "prepare_stems": stems_res}, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "stems-status":
        res = scan_stems_status(root, args.device_id, stems_dir=args.stems_dir)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "apply-tags":
        res = apply_mytags_from_events(root, args.device_id, dry_run=not args.apply)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0 if res["ok"] else 1
    if args.cmd == "dashboard":
        res = build_dashboard(root, args.device_id, use_syncthing=not args.no_sync)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "audit":
        res = audit_library(root, args.backup, args.device_id)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0 if res["ok"] else 1
    if args.cmd == "club-check":
        res = club_check(root, args.device_id, target=args.target, crate=args.crate, usb=args.usb,
                         all_songs=args.all_songs, folder=args.folder)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0 if res["ready"] else 1
    if args.cmd == "djay-cues":
        from .cue_bridge import bridge_cues, sync_djay_cues
        if not args.usb:
            res = sync_djay_cues(root, dry_run=not args.apply)
            print(json.dumps(res, indent=2, ensure_ascii=False))
            return 0 if res["errors"] == 0 else 1
        folder = Path(args.folder) if args.folder else root / "FILE LAGU"
        targets = sorted(folder.rglob("*.mp3"))
        res = bridge_cues(args.usb, targets, dry_run=not args.apply, overwrite=args.overwrite)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "link-sources":
        res = link_sources(root, args.device_id, dry_run=not args.apply)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "watch":
        from .cue_bridge import djay_db_stamp, sync_djay_cues
        i = 0
        djay_stamp, djay_last = None, 0.0
        while args.cycles == 0 or i < args.cycles:
            res = process_masuk(root, args.device_id, dry_run=not args.apply)
            ingested_paths = [
                a.get("dst") for a in res.get("actions", [])
                if a.get("action") == "place" and a.get("dst")
            ]
            req_res = process_download_requests(
                root,
                args.device_id,
                slskd_url=args.slskd_url,
                dry_run=not args.apply,
                ingested_paths=ingested_paths,
            )
            link_res = link_sources(root, args.device_id, dry_run=not args.apply)
            cue_written = 0
            # djay selesai analisis/edit cue -> pasang ke file (paling sering tiap 60 detik saat djay terbuka)
            if args.apply and time.time() - djay_last >= 60 and djay_db_stamp() != djay_stamp:
                djay_last = time.time()
                try:
                    cue_res = sync_djay_cues(root, dry_run=False)
                    cue_written = cue_res["written"]
                    if cue_res["errors"] == 0:
                        djay_stamp = djay_db_stamp()
                except Exception:
                    pass  # coba lagi siklus berikutnya
            try:
                write_watcher_heartbeat({
                    "root": str(root),
                    "apply": bool(args.apply),
                    "cycle": i + 1,
                    "interval": args.interval,
                    "last_placed": res.get("placed", 0),
                    "last_quarantined": res.get("quarantined_rusak", 0),
                    "waiting": res.get("skipped_incomplete", 0),
                })
            except OSError:
                pass  # detak hanya informasi; jangan hentikan watcher
            if args.apply:
                try:
                    write_library_heartbeat(root, args.device_id)  # HP: "terakhir sinkron dengan PC"
                except OSError:
                    pass
            print(json.dumps(
                {"cycle": i + 1, **res, "soulseek_requests": req_res, "soundcloud_links": link_res["linked"], "djay_cues_written": cue_written},
                ensure_ascii=False,
            ))
            i += 1
            if args.cycles == 0 or i < args.cycles:
                time.sleep(args.interval)
        return 0
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
