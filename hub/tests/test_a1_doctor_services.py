"""A1 (audit publik): doctor, layanan PC, detak watcher, folder kosong _MASUK."""

import json
import os
import tempfile
import time
import unittest
from pathlib import Path

from libcore_py import ingest
from libcore_py.doctor import last_weekly_check, run_doctor
from libcore_py.services import (
    _is_private,
    phone_connection_info,
    read_watcher_heartbeat,
    service_status,
    start_service,
    watcher_status,
    write_watcher_heartbeat,
)


def _lib(td: str) -> Path:
    root = Path(td)
    (root / ".djlib").mkdir()
    (root / ".djlib" / "library.json").write_text(json.dumps({"library_id": "x", "spec_version": 1}), encoding="utf-8")
    return root


def _dash(**over):
    d = {
        "library": {"root": "E:\\LIB", "tracks_active": 3, "audio_files": 190},
        "disk": {"ok": True, "health": "Healthy", "operational": "OK", "filesystem": "exFAT", "free_gb": 300, "free_pct": 60},
        "sync": {"ok": True, "in_sync": True, "need_files": 0, "peers": [{"name": "Phone", "connected": True}]},
        "devices": [{"name": "Phone", "platform": "android"}],
    }
    d.update(over)
    return d


SVC_OK = [
    {"id": "watcher", "label": "Hub Watcher", "running": True, "detail": "ok"},
    {"id": "syncthing", "label": "Syncthing", "running": True, "detail": "ok"},
    {"id": "slskd", "label": "slskd", "running": True, "detail": "ok"},
]
AUTO_OK = {"watcher": True, "syncthing": True, "slskd": True}


class TestHeartbeat(unittest.TestCase):
    def test_write_read_and_staleness(self):
        with tempfile.TemporaryDirectory() as td:
            d = Path(td)
            self.assertFalse(watcher_status(d)["running"])
            write_watcher_heartbeat({"apply": True, "last_placed": 2}, d)
            hb = read_watcher_heartbeat(d)
            self.assertTrue(hb["apply"])
            st = watcher_status(d)
            self.assertTrue(st["running"])
            self.assertIn("2 song(s)", st["detail"])
            self.assertNotIn("fix", st)
            stale = watcher_status(d, now=time.time() + 3600)
            self.assertFalse(stale["running"])
            self.assertIn("fix", stale)

    def test_dry_run_watcher_is_flagged(self):
        with tempfile.TemporaryDirectory() as td:
            write_watcher_heartbeat({"apply": False}, Path(td))
            st = watcher_status(Path(td))
            self.assertTrue(st["running"])
            self.assertIn("preview", st["detail"])
            self.assertIn("fix", st)


class TestServices(unittest.TestCase):
    def test_start_skips_running_and_uses_script(self):
        with tempfile.TemporaryDirectory() as td:
            d = Path(td)
            (d / "syncthing").mkdir()
            (d / "syncthing" / "start-syncthing-hidden.vbs").write_text("' test", encoding="utf-8")
            calls = []
            # Syncthing mati -> jalankan skripnya
            res = start_service("syncthing", d, runner=calls.append, http_ok=lambda u: False)
            self.assertTrue(res["started"])
            self.assertEqual(calls[0][0], "wscript.exe")
            self.assertTrue(calls[0][-1].endswith("start-syncthing-hidden.vbs"))
            # Sudah jalan -> tidak menjalankan apa pun
            calls.clear()
            res = start_service("syncthing", d, runner=calls.append, http_ok=lambda u: True)
            self.assertTrue(res["already_running"])
            self.assertEqual(calls, [])
            # Skrip tidak ada -> pesan jelas
            res = start_service("slskd", d, runner=calls.append, http_ok=lambda u: False)
            self.assertFalse(res["ok"])
            self.assertEqual(start_service("bogus", d)["ok"], False)

    def test_service_status_shape(self):
        with tempfile.TemporaryDirectory() as td:
            rows = service_status(Path(td), http_ok=lambda u: "5030" in u)
            by = {r["id"]: r for r in rows}
            self.assertFalse(by["syncthing"]["running"])
            self.assertTrue(by["slskd"]["running"])
            self.assertFalse(by["watcher"]["can_start"])

    def test_phone_info_only_private(self):
        self.assertTrue(_is_private("192.168.0.103"))
        self.assertTrue(_is_private("10.1.2.3"))
        self.assertFalse(_is_private("8.8.8.8"))
        info = phone_connection_info(["192.168.0.103"])
        self.assertEqual(info["host_urls"], ["http://192.168.0.103:5030"])


class TestDoctor(unittest.TestCase):
    def _run(self, root, **kw):
        args = dict(dashboard=_dash(), services=SVC_OK, autostart=AUTO_OK,
                    slskd_key_loader=lambda: "SECRETKEY123", ffprobe_finder=lambda: "ffprobe",
                    phone_info={"host_urls": []})
        args.update(kw)
        return run_doctor(root, **args)

    def test_missing_library_is_bad(self):
        res = run_doctor(None, services=SVC_OK, phone_info={})
        self.assertEqual(res["overall"], "bad")
        self.assertEqual(res["checks"][0]["id"], "library")

    def test_all_good_with_fresh_weekly(self):
        with tempfile.TemporaryDirectory() as td, tempfile.TemporaryDirectory() as rd:
            root = _lib(td)
            (Path(rd) / "20261218_1350.json").write_text(json.dumps({
                "waktu": "2026-12-18T13:55:47", "audit": {"ok": True, "problems": 0},
                "backup": {"ok": True, "sha256_matched": 5, "total_files": 5}}), encoding="utf-8")
            res = self._run(root, report_dir=Path(rd))
            levels = {c["id"]: c["level"] for c in res["checks"]}
            self.assertEqual(res["overall"], "ok", json.dumps(res["checks"]))
            self.assertEqual(levels["catalog"], "info")  # 3 of 190: informasi, bukan masalah
            self.assertEqual(levels["weekly"], "ok")
            self.assertNotIn("SECRETKEY123", json.dumps(res))  # API key tidak pernah dikembalikan

    def test_problems_are_reported_with_fixes(self):
        with tempfile.TemporaryDirectory() as td, tempfile.TemporaryDirectory() as rd:
            root = _lib(td)
            svc = [dict(SVC_OK[0], running=False, fix="Press Start."), SVC_OK[1], SVC_OK[2]]
            res = self._run(
                root, services=svc, autostart={"watcher": True, "syncthing": False, "slskd": True},
                ffprobe_finder=lambda: None, slskd_key_loader=lambda: None, report_dir=Path(rd),
                dashboard=_dash(disk={"ok": True, "health": "Warning", "operational": "Full Repair Needed",
                                      "free_gb": 5, "free_pct": 2}),
            )
            by = {c["id"]: c for c in res["checks"]}
            self.assertEqual(res["overall"], "bad")
            for cid in ("svc_watcher", "ffprobe"):
                self.assertEqual(by[cid]["level"], "bad")
                self.assertTrue(by[cid]["fix"])
            for cid in ("disk", "space", "svc_syncthing", "slskd_key", "weekly"):
                self.assertEqual(by[cid]["level"], "warn", cid)
            self.assertIn("does not start with Windows", by["svc_syncthing"]["detail"])

    def test_weekly_report_failure_and_age(self):
        with tempfile.TemporaryDirectory() as rd:
            p = Path(rd) / "20261201_0000.json"
            p.write_text(json.dumps({"waktu": "2026-12-01T00:00:00", "audit": {"ok": False, "problems": 2},
                                     "backup": {"ok": True}}), encoding="utf-8")
            wk = last_weekly_check(Path(rd))
            self.assertFalse(wk["audit_ok"])
            self.assertEqual(wk["problems"], 2)
            old = last_weekly_check(Path(rd), now=time.time() + 30 * 86400)
            self.assertGreater(old["age_days"], 8)


class TestEmptyMasukDirs(unittest.TestCase):
    def test_only_old_empty_folders_are_removed(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            src = root / "_MASUK" / "soulseek"
            old_empty = src / "House" / "Sub"
            old_empty.mkdir(parents=True)
            keep_file = src / "Kept"
            keep_file.mkdir()
            (keep_file / "song.mp3").write_bytes(b"x")
            fresh = src / "JustCreated"
            fresh.mkdir()
            past = time.time() - 600
            for p in (old_empty, old_empty.parent):
                os.utime(p, (past, past))
            removed = ingest._remove_empty_masuk_dirs(root)
            self.assertEqual(removed, 1)  # House/Sub; House sendiri baru saja berubah mtime-nya
            self.assertFalse(old_empty.exists())
            self.assertTrue((keep_file / "song.mp3").is_file())
            self.assertTrue(fresh.is_dir())
            self.assertTrue(src.is_dir())


if __name__ == "__main__":
    unittest.main()
