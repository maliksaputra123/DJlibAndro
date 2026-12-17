"""Unit tests for P5 Soulseek download.requested worker."""

import tempfile
import unittest
from pathlib import Path

from libcore_py.events import EventStore
from libcore_py.soulseek_worker import find_pending_download_requests, process_download_requests


class TestSoulseekWorker(unittest.TestCase):
    def test_dry_run_submit_and_done_lifecycle(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td) / "lib"
            root.mkdir()
            state_file = Path(td) / "submitted.json"

            hp_store = EventStore(root, "poco_x8_pro")
            hp_store.append(
                "download.requested",
                {
                    "request_id": "req-001",
                    "query": "Fisher Losing It",
                    "user": "djpeer",
                    "file": r"music\House\Fisher - Losing It.mp3",
                    "size": 8000000,
                    "requested_by": "poco_x8_pro",
                },
            )

            calls = []

            def fake_http(method, url, key, body):
                calls.append((method, url, body))
                return {"ok": True}

            # 1. Dry-run must NOT call slskd HTTP
            r_dry = process_download_requests(
                root, "pc_utama", api_key="test-key", dry_run=True, state_path=state_file, http_call=fake_http
            )
            self.assertEqual(r_dry["submitted"], 1)
            self.assertEqual(len(calls), 0)

            # 2. Apply submits once to slskd
            r_apply = process_download_requests(
                root, "pc_utama", api_key="test-key", dry_run=False, state_path=state_file, http_call=fake_http
            )
            self.assertEqual(r_apply["submitted"], 1)
            self.assertEqual(len(calls), 1)
            self.assertIn("/api/v0/transfers/downloads/djpeer", calls[0][1])

            # 3. Second cycle is idempotent (does not re-submit)
            r_again = process_download_requests(
                root, "pc_utama", api_key="test-key", dry_run=False, state_path=state_file, http_call=fake_http
            )
            self.assertEqual(r_again["submitted"], 0)
            self.assertEqual(len(calls), 1)

            # 4. Once ingested into FILE LAGU/_BARU, marks download.done
            r_done = process_download_requests(
                root,
                "pc_utama",
                api_key="test-key",
                dry_run=False,
                state_path=state_file,
                http_call=fake_http,
                ingested_paths=["FILE LAGU/_BARU/Fisher - Losing It.mp3"],
            )
            self.assertEqual(r_done["done"], 1)
            pending = find_pending_download_requests(EventStore(root, "pc_utama").read_all_events())
            self.assertEqual(pending, [])


if __name__ == "__main__":
    unittest.main()
