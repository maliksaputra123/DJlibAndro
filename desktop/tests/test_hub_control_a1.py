"""A1: Library Hub control center actions (overview, start, open, export, settings)."""

import json
import tempfile
import unittest
from pathlib import Path

from app.core import hub_bridge
from app.core.hub_bridge import HubBridge
from app.main import Api


def _lib(td: str) -> Path:
    root = Path(td) / "LIB"
    (root / ".djlib").mkdir(parents=True)
    (root / ".djlib" / "library.json").write_text(json.dumps(
        {"library_id": "11111111-2222-4333-8444-555555555555", "spec": 1,
         "created": "2026-12-17T18:30:00+07:00"}), encoding="utf-8")
    return root


class TestHubControl(unittest.TestCase):
    def test_overview_without_library_still_returns_setup_check(self):
        doc = {"overall": "bad", "checks": [{"id": "library", "level": "bad"}]}
        res = HubBridge(root_finder=lambda: None, doctor=lambda root, **kw: doc).overview()
        self.assertFalse(res["success"])
        self.assertEqual(res["doctor"]["overall"], "bad")
        self.assertIn("Library drive not found", res["error"])

    def test_overview_passes_dashboard_to_doctor(self):
        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            seen = {}

            def doctor(r, dashboard=None):
                seen["dash"] = dashboard
                return {"overall": "ok", "checks": []}

            res = Api(hub=HubBridge(root_finder=lambda: root, builder=lambda r: {"library": {"tracks_active": 1}},
                                    doctor=doctor)).get_hub_overview()
        self.assertTrue(res["success"])
        self.assertEqual(seen["dash"]["library"]["tracks_active"], 1)

    def test_open_place_only_known_folders(self):
        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            opened = []
            b = HubBridge(root_finder=lambda: root, opener=opened.append)
            self.assertTrue(b.open_place("library")["success"])
            self.assertTrue(b.open_place("drop")["success"])  # created on demand
            self.assertTrue((root / "_MASUK" / "manual").is_dir())
            self.assertFalse(b.open_place("crates")["success"])  # does not exist yet: not created
            self.assertFalse(b.open_place("..\\..\\Windows")["success"])
            self.assertEqual(opened, [str(root), str(root / "_MASUK" / "manual")])

    def test_set_library_root_validates_and_saves(self):
        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            prefs = Path(td) / "prefs" / "settings.json"
            b = HubBridge(root_finder=lambda: None, prefs_path=prefs)
            bad = b.set_library_root(td)  # parent folder: no .djlib
            self.assertFalse(bad["success"])
            self.assertIn(".djlib", bad["error"])
            ok = b.set_library_root(str(root))
            self.assertTrue(ok["success"])
            self.assertEqual(hub_bridge.load_prefs(prefs)["library_root"], str(root))
            self.assertEqual(b.settings()["library_root"], str(root))

    def test_weekly_check_launches_script_with_root(self):
        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            launched = []
            res = HubBridge(root_finder=lambda: root, launcher=launched.append).run_weekly_check()
        self.assertTrue(res["success"])
        self.assertTrue(launched[0][-3].endswith("cek-mingguan.ps1"))
        self.assertEqual(launched[0][-1], str(root))

    def test_start_service_rejects_unknown(self):
        self.assertFalse(HubBridge(root_finder=lambda: None).start_service("rm -rf")["success"])

    def test_export_crates_on_empty_library(self):
        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            res = HubBridge(root_finder=lambda: root).export_crates()
        self.assertTrue(res["success"], res)
        self.assertEqual(res["crates"], 0)


if __name__ == "__main__":
    unittest.main()


class TestRevealKey(unittest.TestCase):
    def test_reveal_uses_local_slskd_config_only_on_request(self):
        hub_bridge._ensure_hub_on_path()
        import libcore_py.soulseek_worker as sw
        orig = sw.load_local_slskd_api_key
        try:
            sw.load_local_slskd_api_key = lambda: "TESTKEY"
            self.assertEqual(HubBridge(root_finder=lambda: None).reveal_slskd_key()["key"], "TESTKEY")
            sw.load_local_slskd_api_key = lambda: None
            self.assertFalse(HubBridge(root_finder=lambda: None).reveal_slskd_key()["success"])
        finally:
            sw.load_local_slskd_api_key = orig
