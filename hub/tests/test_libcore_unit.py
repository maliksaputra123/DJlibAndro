"""Unit test modul libcore_py (S1-S9 + AMD-006/007/008)."""

import json
import os
import struct
import tempfile
import unittest
import uuid
from pathlib import Path

from libcore_py.audio_hash import compute_audio_hash
from libcore_py.events import EventStore, new_ulid
from libcore_py.backup import backup_audio
from libcore_py.ingest import adopt_library, process_masuk
from libcore_py.marker import MarkerError, load_library_marker, resolve_rel_path, to_rel_path
from libcore_py.reconciler import CatalogDB, reconcile_to_db
from libcore_py.scope import load_scope, write_default_scope


def _make_wav(path: Path, pcm_bytes: bytes) -> None:
    """Buat file WAV PCM valid 44.1 kHz mono 16-bit."""
    path.parent.mkdir(parents=True, exist_ok=True)
    data_size = len(pcm_bytes)
    header = struct.pack(
        "<4sI4s4sIHHIIHH4sI",
        b"RIFF", 36 + data_size, b"WAVE",
        b"fmt ", 16, 1, 1, 44100, 88200, 2, 16,
        b"data", data_size,
    )
    path.write_bytes(header + pcm_bytes)


def _init_temp_library(root: Path) -> str:
    lib_id = str(uuid.uuid4())
    (root / ".djlib").mkdir(parents=True, exist_ok=True)
    (root / ".djlib" / "library.json").write_text(
        json.dumps({"library_id": lib_id, "spec": 1, "created": "2026-12-17T14:00:00+07:00"}),
        encoding="utf-8",
    )
    write_default_scope(root)
    for sub in ["FILE LAGU/_BARU", "HIPHOP SERATO", "Sampler", "_MASUK/soulseek", "_MASUK/browser", "_MASUK/manual", "_KARANTINA/rusak", "_HUB/events"]:
        (root / Path(*sub.split("/"))).mkdir(parents=True, exist_ok=True)
    return lib_id


class TestLibcoreUnit(unittest.TestCase):
    def test_marker_and_relative_paths(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            lib_id = _init_temp_library(root)
            m = load_library_marker(root)
            self.assertEqual(m["library_id"], lib_id)
            rel = to_rel_path(root, root / "FILE LAGU" / "sub" / "a.wav")
            self.assertEqual(rel, "FILE LAGU/sub/a.wav")
            self.assertEqual(resolve_rel_path(root, rel), (root / "FILE LAGU" / "sub" / "a.wav").resolve())
            with self.assertRaises(MarkerError):
                resolve_rel_path(root, "E:/MAIN/a.wav")
            with self.assertRaises(MarkerError):
                resolve_rel_path(root, "../outside.wav")

    def test_scope_include_exclude_nested(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _init_temp_library(root)
            sc = load_scope(root)
            self.assertTrue(sc.is_in_scope("FILE LAGU/ukg/track.mp3"))
            self.assertTrue(sc.is_in_scope("HIPHOP SERATO/sub/beat.wav"))
            self.assertFalse(sc.is_in_scope("Sampler/fx.wav"))
            self.assertFalse(sc.is_in_scope("Recording/set.wav"))
            self.assertFalse(sc.is_in_scope("_MASUK/soulseek/new.mp3"))

    def test_mp3_audio_hash_ignores_id3v2_tag_change(self):
        with tempfile.TemporaryDirectory() as td:
            payload = b"\xff\xfb\x90\x00" + (b"\x11\x22\x33\x44" * 200)
            p1 = Path(td) / "a.mp3"
            p2 = Path(td) / "b.mp3"
            # ID3v2 header of 20 bytes payload (synchsafe = 0x14)
            id3_a = b"ID3\x03\x00\x00\x00\x00\x00\x14" + (b"A" * 20)
            id3_b = b"ID3\x03\x00\x00\x00\x00\x00\x14" + (b"B" * 20)
            p1.write_bytes(id3_a + payload)
            p2.write_bytes(id3_b + payload)
            self.assertEqual(compute_audio_hash(p1), compute_audio_hash(p2))

    def test_sqlite_inside_library_rejected(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _init_temp_library(root)
            with self.assertRaises(ValueError):
                CatalogDB(root, db_path=root / "_HUB" / "catalog.db")

    def test_adopt_idempotent_move_missing_and_rebuild(self):
        with tempfile.TemporaryDirectory() as td_lib, tempfile.TemporaryDirectory() as td_db:
            root = Path(td_lib)
            db_path = Path(td_db) / "catalog.db"
            _init_temp_library(root)

            f1 = root / "FILE LAGU" / "nested" / "song1.wav"
            f2 = root / "HIPHOP SERATO" / "song2.wav"
            f_excl = root / "Sampler" / "kick.wav"
            _make_wav(f1, b"\x01\x02" * 4410)
            _make_wav(f2, b"\x03\x04" * 4410)
            _make_wav(f_excl, b"\x05\x06" * 4410)

            # Dry-run writes 0 events
            r_dry = adopt_library(root, "pc_utama", dry_run=True)
            self.assertEqual(r_dry["added"], 2)
            self.assertFalse((root / "_HUB" / "events" / "pc_utama.jsonl").exists())

            # Real adopt
            r1 = adopt_library(root, "pc_utama", dry_run=False)
            self.assertEqual(r1["added"], 2)
            # Second adopt is idempotent (0 new events)
            r2 = adopt_library(root, "pc_utama", dry_run=False)
            self.assertEqual(r2["added"], 0)
            self.assertEqual(r2["moved"], 0)
            self.assertEqual(r2["skipped_idempotent"], 2)

            # Move f1 to a new subfolder -> track.moved
            f1_new = root / "FILE LAGU" / "moved_sub" / "song1_renamed_by_malik.wav"
            f1_new.parent.mkdir(parents=True, exist_ok=True)
            f1.rename(f1_new)
            r3 = adopt_library(root, "pc_utama", dry_run=False)
            self.assertEqual(r3["moved"], 1)
            self.assertEqual(r3["added"], 0)

            # Delete f2 -> marked missing in local SQLite ONLY, no event added
            ev_before = len(EventStore(root, "pc_utama").read_all_events())
            f2.unlink()
            rec = reconcile_to_db(root, "pc_utama", db_path=db_path, rebuild=True)
            ev_after = len(EventStore(root, "pc_utama").read_all_events())
            self.assertEqual(ev_before, ev_after)
            self.assertEqual(rec["tracks_missing"], 1)

            # Delete SQLite DB and rebuild -> identical snapshot
            snap1 = CatalogDB(root, db_path=db_path).snapshot()
            db_path.unlink()
            reconcile_to_db(root, "pc_utama", db_path=db_path, rebuild=True)
            snap2 = CatalogDB(root, db_path=db_path).snapshot()
            self.assertEqual(snap1, snap2)

    def test_process_masuk_dry_run_corrupt_and_collision(self):
        with tempfile.TemporaryDirectory() as td_lib:
            root = Path(td_lib)
            _init_temp_library(root)
            m1 = root / "_MASUK" / "soulseek" / "Artist A - Track One.wav"
            m2 = root / "_MASUK" / "browser" / "Artist A - Track One.wav"
            m_bad = root / "_MASUK" / "manual" / "broken.mp3"
            _make_wav(m1, b"\x10\x20" * 4410)
            _make_wav(m2, b"\x30\x40" * 4410)
            m_bad.write_bytes(b"NOT_AN_AUDIO_FILE_AT_ALL")

            # Dry-run must not move anything
            d = process_masuk(root, "pc_utama", dry_run=True, settle_seconds=0)
            self.assertEqual(d["placed"], 2)
            self.assertEqual(d["quarantined_rusak"], 1)
            self.assertTrue(m1.exists() and m2.exists() and m_bad.exists())

            # Real ingest: both placed with no overwrite ([6-hash] on second), broken quarantined
            r = process_masuk(root, "pc_utama", dry_run=False, settle_seconds=0)
            self.assertEqual(r["placed"], 2)
            self.assertEqual(r["quarantined_rusak"], 1)
            placed_files = sorted(p.name for p in (root / "FILE LAGU" / "_BARU").iterdir())
            self.assertEqual(len(placed_files), 2)
            self.assertTrue(any(" [" in name for name in placed_files))
            self.assertEqual(len(list((root / "_KARANTINA" / "rusak").iterdir())), 1)

    def test_process_masuk_skips_file_still_being_copied(self):
        """File yang ukurannya berubah selama jeda cek tidak boleh dipindah (dicoba lagi nanti)."""
        import threading
        with tempfile.TemporaryDirectory() as td_lib:
            root = Path(td_lib)
            _init_temp_library(root)
            growing = root / "_MASUK" / "manual" / "Artist G - Growing.wav"
            _make_wav(growing, b"\x01\x02" * 4410)
            stop = threading.Event()

            def _writer():
                # Simulasi penyalinan yang masih berjalan: file terus bertambah
                while not stop.is_set():
                    with open(growing, "ab") as fh:
                        fh.write(b"\x00" * 512)
                    stop.wait(0.05)

            t = threading.Thread(target=_writer)
            t.start()
            try:
                r = process_masuk(root, "pc_utama", dry_run=False, settle_seconds=0.5)
            finally:
                stop.set()
                t.join()
            self.assertEqual(r["placed"], 0)
            self.assertEqual(r["skipped_incomplete"], 1)
            self.assertTrue(growing.exists())
            self.assertEqual(list((root / "FILE LAGU" / "_BARU").iterdir()), [])

            # Setelah salin selesai, siklus berikutnya memindahkannya
            r2 = process_masuk(root, "pc_utama", dry_run=False, settle_seconds=0.2)
            self.assertEqual(r2["skipped_incomplete"], 0)
            self.assertEqual(r2["placed"] + r2["quarantined_rusak"], 1)
            self.assertFalse(growing.exists())

    @unittest.skipUnless(os.name == "nt", "cek kunci file khusus Windows")
    def test_process_masuk_skips_file_open_by_other_writer(self):
        """File yang masih dibuka untuk ditulis (mis. Explorer menyalin) tidak boleh dipindah."""
        import subprocess, sys, time as _t
        with tempfile.TemporaryDirectory() as td_lib:
            root = Path(td_lib)
            _init_temp_library(root)
            f = root / "_MASUK" / "browser" / "Artist L - Locked.wav"
            _make_wav(f, b"\x05\x06" * 4410)
            # Proses lain memegang file terbuka untuk ditulis tanpa mengubah ukurannya
            holder = subprocess.Popen(
                [sys.executable, "-c", "import sys,time; fh=open(sys.argv[1],'r+b'); print('ok',flush=True); time.sleep(30)", str(f)],
                stdout=subprocess.PIPE, text=True,
            )
            try:
                self.assertEqual(holder.stdout.readline().strip(), "ok")
                r = process_masuk(root, "pc_utama", dry_run=False, settle_seconds=0.2)
                self.assertEqual(r["placed"], 0)
                self.assertEqual(r["skipped_incomplete"], 1)
                self.assertTrue(f.exists())
            finally:
                holder.kill()
                holder.wait()
            _t.sleep(0.2)
            r2 = process_masuk(root, "pc_utama", dry_run=False, settle_seconds=0.2)
            self.assertEqual(r2["placed"], 1)
            self.assertFalse(f.exists())

    @unittest.skipUnless(os.name == "nt", "backup-audio memakai robocopy (Windows)")
    def test_backup_audio_excludes_stems_crates_masuk(self):
        with tempfile.TemporaryDirectory() as td_src, tempfile.TemporaryDirectory() as td_dst:
            src, dst = Path(td_src), Path(td_dst)
            _make_wav(src / "FILE LAGU" / "A - One.wav", b"\x11\x22" * 100)
            (src / "_HUB" / "events").mkdir(parents=True)
            (src / "_HUB" / "events" / "pc_utama.jsonl").write_text("{}\n", encoding="utf-8")
            (src / "_HUB" / "log").mkdir(parents=True)
            (src / "_HUB" / "log" / "pc-pc_utama.json").write_text("{}", encoding="utf-8")  # detak: tidak dinilai
            for d in ("_STEMS", "_CRATES", "_MASUK/manual"):
                (src / d).mkdir(parents=True)
                (src / d / "x.bin").write_bytes(b"x")
            old = dst / "lama.wav"
            old.write_bytes(b"lama")  # file lama di backup tidak boleh terhapus (tanpa /MIR)
            res = backup_audio(src, dst)
            self.assertTrue(res["ok"], res)
            self.assertEqual(res["total_files"], 2)
            self.assertTrue((dst / "FILE LAGU" / "A - One.wav").is_file())
            self.assertTrue((dst / "_HUB" / "events" / "pc_utama.jsonl").is_file())
            for d in ("_STEMS", "_CRATES", "_MASUK"):
                self.assertFalse((dst / d).exists(), d)
            self.assertTrue(old.is_file())

    @unittest.skipUnless(os.name == "nt", "backup-audio memakai robocopy (Windows)")
    def test_backup_copy_is_never_detected_as_library_root(self):
        from libcore_py.marker import find_library_root, is_backup_copy
        with tempfile.TemporaryDirectory() as td_src, tempfile.TemporaryDirectory() as td_dst:
            src, dst = Path(td_src), Path(td_dst)
            (src / ".djlib").mkdir()
            (src / ".djlib" / "library.json").write_text("{}", encoding="utf-8")
            _make_wav(src / "FILE LAGU" / "A - One.wav", b"\x11\x22" * 100)
            self.assertTrue(backup_audio(src, dst)["ok"])
            self.assertTrue((dst / ".djlib" / "library.json").is_file())
            self.assertTrue(is_backup_copy(dst))
            self.assertFalse(is_backup_copy(src))
            self.assertIsNone(find_library_root(dst / "FILE LAGU"))
            self.assertEqual(find_library_root(src / "FILE LAGU"), src.resolve())

    def test_ulid_length(self):
        self.assertEqual(len(new_ulid()), 26)


if __name__ == "__main__":
    unittest.main()
