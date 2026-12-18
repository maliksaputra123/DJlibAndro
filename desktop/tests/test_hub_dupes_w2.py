"""Wave 2: sound-based duplicate scan and reveal from the Library Hub (report only)."""

import json
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from app.core.hub_bridge import HubBridge, _ensure_hub_on_path


def _lib(td: str) -> Path:
    root = Path(td) / "LIB"
    (root / ".djlib").mkdir(parents=True)
    (root / ".djlib" / "library.json").write_text(json.dumps({"library_id": "x", "spec": 1}), encoding="utf-8")
    return root


class TestHubDupes(unittest.TestCase):
    def test_find_duplicates_maps_groups(self):
        _ensure_hub_on_path()
        from libcore_py import dupes

        fake = {"ok": True, "scanned": 3, "groups": [{
            "similarity": 0.97, "keep_suggestion": "FILE LAGU/a.wav",
            "files": [{"path": "FILE LAGU/a.wav", "ext": ".wav", "bitrate_kbps": 1411, "duration": 200.0, "size": 1},
                      {"path": "FILE LAGU/a.mp3", "ext": ".mp3", "bitrate_kbps": 320, "duration": 200.2, "size": 1}]}]}
        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            with mock.patch.object(dupes, "find_duplicates", return_value=fake):
                res = HubBridge(root_finder=lambda: root).find_duplicates()
        self.assertTrue(res["success"])
        self.assertEqual(res["groups"][0]["keep"], "FILE LAGU/a.wav")
        self.assertEqual(res["groups"][0]["files"][1]["kbps"], 320)

    def test_find_duplicates_without_fpcalc(self):
        _ensure_hub_on_path()
        from libcore_py import dupes

        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            with mock.patch.object(dupes, "find_duplicates", return_value={"ok": False, "groups": []}):
                res = HubBridge(root_finder=lambda: root).find_duplicates()
        self.assertFalse(res["success"])
        self.assertIn("fpcalc", res["error"])

    def test_reveal_file_only_inside_library(self):
        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            (root / "FILE LAGU").mkdir()
            (root / "FILE LAGU" / "a.mp3").write_bytes(b"x")
            (Path(td) / "outside.mp3").write_bytes(b"x")
            launched = []
            b = HubBridge(root_finder=lambda: root, launcher=launched.append)
            self.assertTrue(b.reveal_file("FILE LAGU/a.mp3")["success"])
            self.assertFalse(b.reveal_file("../outside.mp3")["success"])
            self.assertFalse(b.reveal_file("FILE LAGU/missing.mp3")["success"])
        self.assertEqual(len(launched), 1)
        self.assertEqual(launched[0][0], "explorer.exe")


if __name__ == "__main__":
    unittest.main()
