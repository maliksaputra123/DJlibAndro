"""R2b: djay hot cues to song files from the Library Hub."""

import json
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from app.core.hub_bridge import HubBridge, _ensure_hub_on_path


class TestHubDjayCues(unittest.TestCase):
    def test_maps_sync_result(self):
        _ensure_hub_on_path()
        from libcore_py import cue_bridge as cb

        with tempfile.TemporaryDirectory() as td:
            root = Path(td) / "LIB"
            (root / ".djlib").mkdir(parents=True)
            (root / ".djlib" / "library.json").write_text(json.dumps({"library_id": "x", "spec": 1}), encoding="utf-8")
            fake = {"written": 2, "up_to_date": 1, "skip_foreign_cues": 1, "errors": 0, "tracks": 5,
                    "actions": [{"action": "skip_format"}]}
            with mock.patch.object(cb, "sync_djay_cues", return_value=fake) as m:
                res = HubBridge(root_finder=lambda: root).djay_cues()
            self.assertEqual(m.call_args.kwargs["dry_run"], False)
        self.assertTrue(res["success"])
        self.assertEqual((res["written"], res["kept"], res["skipped_format"]), (2, 1, 1))

    def test_no_drive(self):
        self.assertFalse(HubBridge(root_finder=lambda: None).djay_cues()["success"])


if __name__ == "__main__":
    unittest.main()
