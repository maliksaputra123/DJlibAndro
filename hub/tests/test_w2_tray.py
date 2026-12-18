"""Gelombang 2: logika ikon tray DJ Hub (tanpa membuka ikon sungguhan)."""
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from libcore_py import tray

UP = [{"id": "watcher", "label": "Hub Watcher", "running": True},
      {"id": "syncthing", "label": "Syncthing (phone sync)", "running": True},
      {"id": "slskd", "label": "Soulseek (slskd)", "running": True}]


def _down(name):
    return [dict(s, running=(s["id"] != name)) for s in UP]


class TrayTest(unittest.TestCase):
    def test_level_and_tooltip(self):
        self.assertEqual(tray.overall_level(UP), "ok")
        self.assertEqual(tray.tooltip(UP), "DJ Hub: all running")
        self.assertEqual(tray.overall_level(_down("slskd")), "bad")
        self.assertIn("Soulseek (slskd)", tray.tooltip(_down("slskd")))
        self.assertLessEqual(len(tray.tooltip(_down("watcher"))), 127)

    def test_icon_colors(self):
        img = tray.make_icon("bad")
        self.assertEqual(img.getpixel((32, 32))[:3], tray.COLORS["bad"])
        self.assertEqual(tray.make_icon("ok").getpixel((32, 32))[:3], tray.COLORS["ok"])

    def test_start_only_stopped(self):
        calls = []
        t = tray.HubTray(status_fn=lambda: _down("watcher"), start_fn=lambda n: calls.append(n) or {"ok": True})
        t.refresh()
        self.assertEqual(t.start_stopped(), ["watcher"])
        self.assertEqual(calls, ["watcher"])

    def test_refresh_survives_errors(self):
        def boom():
            raise RuntimeError("x")
        self.assertEqual(tray.HubTray(status_fn=boom).refresh(), "warn")

    def test_open_drop_folder_inside_library(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            opened = []
            t = tray.HubTray(status_fn=lambda: UP, open_fn=opened.append)
            with mock.patch.object(tray, "library_root", return_value=root):
                self.assertTrue(t.open_place("_MASUK/manual"))
                self.assertFalse(t.open_place("_CRATES"))
            self.assertEqual(opened, [str(root / "_MASUK" / "manual")])

    def test_open_djcrate_uses_env_exe(self):
        with tempfile.TemporaryDirectory() as td:
            exe = Path(td) / "DJCrate.exe"
            exe.write_bytes(b"")
            launched = []
            t = tray.HubTray(status_fn=lambda: UP, launch_fn=lambda c, cwd: launched.append(c))
            with mock.patch.dict("os.environ", {"DJCRATE_EXE": str(exe)}):
                self.assertTrue(t.open_djcrate())
            self.assertEqual(launched, [[str(exe)]])


if __name__ == "__main__":
    unittest.main()
