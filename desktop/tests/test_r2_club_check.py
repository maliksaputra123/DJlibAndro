"""R2: club-ready check from the Library Hub (read only)."""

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


class TestHubClubCheck(unittest.TestCase):
    def test_falls_back_to_all_songs_and_maps_problems(self):
        _ensure_hub_on_path()
        from libcore_py import club_check as cc

        empty = {"target_label": "CDJ-3000 / 3000X", "ready": True, "crates": []}
        full = {"target_label": "CDJ-3000 / 3000X", "ready": False, "crates": [{
            "name": "All songs", "tracks": 2, "bad": 1, "warn": 0,
            "problems": [{"path": "FILE LAGU/a.wav", "issues": [{"level": "bad", "code": "bit_depth", "text": "32 float"}]}]}]}
        calls = []

        def fake(root, target="cdj3000", all_songs=False, **kw):
            calls.append((target, all_songs))
            return full if all_songs else empty

        with tempfile.TemporaryDirectory() as td:
            root = _lib(td)
            with mock.patch.object(cc, "club_check", side_effect=fake):
                res = HubBridge(root_finder=lambda: root).club_check("evil")
        self.assertTrue(res["success"])
        self.assertEqual(calls, [("cdj3000", False), ("cdj3000", True)])  # unknown target -> default
        self.assertFalse(res["ready"])
        self.assertEqual(res["problems"][0], {"crate": "All songs", "path": "FILE LAGU/a.wav", "issues": ["32 float"], "bad": True})

    def test_no_library(self):
        res = HubBridge(root_finder=lambda: None).club_check()
        self.assertFalse(res["success"])


if __name__ == "__main__":
    unittest.main()
