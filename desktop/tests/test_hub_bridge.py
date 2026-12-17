"""P7: Library Hub tab bridge (read-only)."""

import json
import tempfile
import unittest
from pathlib import Path

from app.core.hub_bridge import HubBridge, _ensure_hub_on_path
from app.main import Api


class TestHubBridge(unittest.TestCase):
    def test_no_library_gives_friendly_error(self):
        res = HubBridge(root_finder=lambda: None).dashboard()
        self.assertFalse(res["success"])
        self.assertIn("Library drive not found", res["error"])

    def test_builder_error_has_no_stack_trace(self):
        def boom(root):
            raise RuntimeError("secret internals")
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            res = HubBridge(root_finder=lambda: root, builder=boom).dashboard()
        self.assertFalse(res["success"])
        self.assertNotIn("secret internals", res["error"])

    def test_real_dashboard_on_temp_library(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            (root / ".djlib").mkdir()
            (root / ".djlib" / "library.json").write_text(json.dumps(
                {"library_id": "11111111-2222-4333-8444-555555555555", "spec": 1,
                 "created": "2026-12-17T18:30:00+07:00"}), encoding="utf-8")
            _ensure_hub_on_path()
            from libcore_py.dashboard import build_dashboard

            bridge = HubBridge(
                root_finder=lambda: root,
                builder=lambda r: build_dashboard(r, use_syncthing=False, volume_probe=lambda _: {}),
            )
            res = Api(hub=bridge).get_hub_dashboard()
        self.assertTrue(res["success"])
        self.assertEqual(res["data"]["library"]["tracks_active"], 0)
        self.assertIn("recent_events", res["data"])


if __name__ == "__main__":
    unittest.main()
