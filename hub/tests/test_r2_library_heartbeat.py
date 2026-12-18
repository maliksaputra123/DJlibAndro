"""R2: detak PC di _HUB/log untuk indikator 'terakhir sinkron' di HP."""

import json
import tempfile
import unittest
from pathlib import Path

from libcore_py.services import library_heartbeat_path, write_library_heartbeat


class TestLibraryHeartbeat(unittest.TestCase):
    def test_written_then_throttled(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self.assertTrue(write_library_heartbeat(root, "pc_utama", now=1_000_000.0))
            p = library_heartbeat_path(root, "pc_utama")
            self.assertEqual(p, root / "_HUB" / "log" / "pc-pc_utama.json")
            data = json.loads(p.read_text(encoding="utf-8"))
            self.assertEqual(data["unix_ms"], 1_000_000_000)
            self.assertEqual(data["device_id"], "pc_utama")
            self.assertFalse(write_library_heartbeat(root, "pc_utama", now=1_000_100.0))  # < 5 min
            self.assertTrue(write_library_heartbeat(root, "pc_utama", now=1_000_301.0))
            self.assertEqual(json.loads(p.read_text(encoding="utf-8"))["unix_ms"], 1_000_301_000)
            self.assertEqual([x.name for x in p.parent.iterdir()], ["pc-pc_utama.json"])  # no tmp left


if __name__ == "__main__":
    unittest.main()
