"""R2: backup data aplikasi (VirtualDJ/djay), tanpa timpa, tanpa license.dat."""

import json
import tempfile
import unittest
from datetime import datetime
from pathlib import Path

from libcore_py.appdata_backup import backup_appdata


class TestAppdataBackup(unittest.TestCase):
    def test_copies_db_skips_secrets_and_cache_never_overwrites(self):
        with tempfile.TemporaryDirectory() as td:
            t = Path(td)
            vdj = t / "VirtualDJ"
            (vdj / "Cache").mkdir(parents=True)
            (vdj / "MyLists").mkdir()
            (vdj / "database.xml").write_text("<VirtualDJ_Database/>", encoding="utf-8")
            (vdj / "license.dat").write_bytes(b"SECRET")
            (vdj / "WebView2Loader.dll").write_bytes(b"x")
            (vdj / "Cache" / "big.bin").write_bytes(b"x" * 10)
            (vdj / "MyLists" / "a.vdjfolder").write_text("<x/>", encoding="utf-8")
            dest = t / "out"
            now = datetime(2026, 12, 18, 20, 0)
            res = backup_appdata(dest, {"virtualdj": vdj, "djay": t / "nope"}, now=now)
            self.assertTrue(res["ok"])
            snap = dest / "20261218_2000" / "virtualdj"
            self.assertTrue((snap / "database.xml").is_file())
            self.assertTrue((snap / "MyLists" / "a.vdjfolder").is_file())
            self.assertFalse((snap / "license.dat").exists())
            self.assertFalse((snap / "Cache").exists())
            self.assertFalse((snap / "WebView2Loader.dll").exists())
            self.assertEqual(res["apps"]["virtualdj"]["verified"], 2)
            self.assertFalse(res["apps"]["djay"]["found"])
            man = json.loads((dest / "20261218_2000" / "MANIFEST.json").read_text(encoding="utf-8"))
            self.assertNotIn("license.dat", json.dumps(man))
            res2 = backup_appdata(dest, {"virtualdj": vdj}, now=now)
            self.assertTrue(res2["dest"].endswith("20261218_2000_2"))
            self.assertTrue((vdj / "license.dat").is_file())  # source untouched


if __name__ == "__main__":
    unittest.main()
