import os
import unittest
import tempfile
import shutil
import json
import threading
from app.core.store import CrateStore

class TestCrateStore(unittest.TestCase):
    def setUp(self):
        self.test_dir = tempfile.mkdtemp()
        self.store = CrateStore(base_dir=self.test_dir)
        self.sample_crate = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {
                "id": "crate-uuid-1",
                "name": "Test Crate",
                "createdAt": "2026-10-27T10:00:00Z",
                "exportedAt": "2026-10-27T10:30:00Z"
            },
            "tracks": [
                {
                    "scTrackId": 101,
                    "title": "Track 1",
                    "artist": "Artist 1",
                    "link": {"url": "https://example.com/1", "host": "example.com", "status": "alive"},
                    "tags": {"genre": "House", "energy": "Mid", "vocal": None, "status": "Untested"}
                },
                {
                    "scTrackId": 102,
                    "title": "Track 2",
                    "artist": "Artist 2",
                    "link": None,
                    "tags": {"genre": None, "energy": None, "vocal": None, "status": "Untested"}
                }
            ]
        }

    def tearDown(self):
        shutil.rmtree(self.test_dir, ignore_errors=True)

    def test_save_and_get_crate(self):
        self.store.save_crate(self.sample_crate)
        crate = self.store.get_crate("crate-uuid-1")
        self.assertIsNotNone(crate)
        self.assertEqual(crate["crate"]["name"], "Test Crate")
        self.assertEqual(len(crate["tracks"]), 2)
        # By default not opened
        self.assertFalse(crate["tracks"][0].get("isOpened", False))

    def test_list_crates(self):
        self.store.save_crate(self.sample_crate)
        crates = self.store.list_crates()
        self.assertEqual(len(crates), 1)
        self.assertEqual(crates[0]["id"], "crate-uuid-1")
        self.assertEqual(crates[0]["name"], "Test Crate")
        self.assertEqual(crates[0]["trackCount"], 2)
        self.assertEqual(crates[0]["linkCount"], 1)
        self.assertEqual(crates[0]["openedCount"], 0)

    def test_mark_opened_and_persistence(self):
        self.store.save_crate(self.sample_crate)
        self.store.mark_opened("crate-uuid-1", 101)

        crate = self.store.get_crate("crate-uuid-1")
        self.assertTrue(crate["tracks"][0]["isOpened"])
        self.assertIsNotNone(crate["tracks"][0]["openedAt"])
        self.assertFalse(crate["tracks"][1]["isOpened"])

        # Check in list_crates
        crates = self.store.list_crates()
        self.assertEqual(crates[0]["openedCount"], 1)

    def test_reimport_overwrites_content_preserves_opened(self):
        self.store.save_crate(self.sample_crate)
        self.store.mark_opened("crate-uuid-1", 101)

        # Updated crate with modified track title and a new track
        updated_crate = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {
                "id": "crate-uuid-1",
                "name": "Updated Test Crate",
                "createdAt": "2026-10-27T10:00:00Z",
                "exportedAt": "2026-10-27T11:00:00Z"
            },
            "tracks": [
                {
                    "scTrackId": 101,
                    "title": "Track 1 Modified",
                    "artist": "Artist 1",
                    "link": {"url": "https://example.com/1", "host": "example.com", "status": "alive"},
                    "tags": {"genre": "UK Garage", "energy": "High", "vocal": "Rap", "status": "Proven"}
                },
                {
                    "scTrackId": 103,
                    "title": "Track 3 New",
                    "artist": "Artist 3",
                    "link": {"url": "https://example.com/3", "host": "example.com", "status": "alive"},
                    "tags": {"genre": "Afro", "energy": "Peak", "vocal": None, "status": "Untested"}
                }
            ]
        }
        self.store.save_crate(updated_crate)

        crate = self.store.get_crate("crate-uuid-1")
        self.assertEqual(crate["crate"]["name"], "Updated Test Crate")
        self.assertEqual(len(crate["tracks"]), 2)
        # Track 101 is still marked as opened
        self.assertEqual(crate["tracks"][0]["title"], "Track 1 Modified")
        self.assertTrue(crate["tracks"][0]["isOpened"])
        # Track 103 is not opened
        self.assertFalse(crate["tracks"][1]["isOpened"])

    def test_corrupt_state_starts_empty_without_crash(self):
        state_file = os.path.join(self.test_dir, "state.json")
        with open(state_file, "w", encoding="utf-8") as f:
            f.write("{ invalid json state ...")

        # Loading or marking opened should handle corrupt state gracefully
        store2 = CrateStore(base_dir=self.test_dir)
        store2.save_crate(self.sample_crate)
        crate = store2.get_crate("crate-uuid-1")
        self.assertIsNotNone(crate)
        self.assertFalse(crate["tracks"][0]["isOpened"])

    def test_delete_crate(self):
        self.store.save_crate(self.sample_crate)
        self.store.mark_opened("crate-uuid-1", 101)
        self.assertEqual(len(self.store.list_crates()), 1)

        result = self.store.delete_crate("crate-uuid-1")
        self.assertTrue(result)
        self.assertEqual(len(self.store.list_crates()), 0)
        self.assertIsNone(self.store.get_crate("crate-uuid-1"))

    def test_atomic_write_simulation(self):
        # Verify writing state does not leave leftover corrupt file
        self.store.save_crate(self.sample_crate)
        self.store.mark_opened("crate-uuid-1", 101)
        state_path = os.path.join(self.test_dir, "state.json")
        self.assertTrue(os.path.exists(state_path))
        with open(state_path, "r", encoding="utf-8") as f:
            data = json.load(f)
        self.assertIn("opened", data)
        self.assertIn("crate-uuid-1", data["opened"])

    def test_save_crate_missing_id_raises_error(self):
        bad_crate = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"name": "No ID Crate"},
            "tracks": []
        }
        with self.assertRaises(ValueError):
            self.store.save_crate(bad_crate)

    def test_invalid_crate_id_path_traversal_protection(self):
        parent_dir = os.path.dirname(self.test_dir)
        parent_files_before = set(os.listdir(parent_dir))

        invalid_ids = [
            "../../evil",
            "..\\evil",
            "a/b",
            "a\\b",
            "a:b",
            "con",
            "NUL",
            "",
            "x" * 65,
            ".hidden"
        ]
        for bad_id in invalid_ids:
            with self.subTest(bad_id=bad_id):
                # save_crate raises ValueError
                bad_crate = {
                    "format": "djcrate",
                    "schemaVersion": 1,
                    "crate": {"id": bad_id, "name": "Bad Crate"},
                    "tracks": []
                }
                with self.assertRaises(ValueError):
                    self.store.save_crate(bad_crate)

                # get_crate returns None
                self.assertIsNone(self.store.get_crate(bad_id))

                # delete_crate returns False
                self.assertFalse(self.store.delete_crate(bad_id))

        # Verify no files were created outside crates_dir (in test_dir or parent_dir)
        parent_files_after = set(os.listdir(parent_dir))
        self.assertEqual(parent_files_before, parent_files_after)
        crates_files = os.listdir(self.store.crates_dir)
        self.assertEqual(len(crates_files), 0)

    def test_concurrent_mark_opened(self):
        self.store.save_crate(self.sample_crate)
        threads = []
        for i in range(20):
            t = threading.Thread(target=self.store.mark_opened, args=("crate-uuid-1", f"track-{i}"))
            threads.append(t)
        for t in threads:
            t.start()
        for t in threads:
            t.join()

        state = self.store._load_state()
        opened_tracks = state.get("opened", {}).get("crate-uuid-1", {})
        self.assertEqual(len(opened_tracks), 20)
        for i in range(20):
            self.assertIn(f"track-{i}", opened_tracks)

    def test_crate_id_zero_supported(self):
        zero_crate = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": 0, "name": "Zero Crate"},
            "tracks": []
        }
        saved = self.store.save_crate(zero_crate)
        self.assertEqual(saved["crate"]["id"], 0)
        loaded = self.store.get_crate(0)
        self.assertIsNotNone(loaded)
        self.assertEqual(loaded["crate"]["name"], "Zero Crate")

    def test_concurrent_mark_opened_and_read(self):
        self.store.save_crate(self.sample_crate)
        errors = []
        threads = []

        def writer(i):
            try:
                self.store.mark_opened("crate-uuid-1", f"track-rw-{i}")
            except Exception as e:
                errors.append(e)

        def reader():
            try:
                self.store.list_crates()
                self.store.get_crate("crate-uuid-1")
            except Exception as e:
                errors.append(e)

        for i in range(15):
            threads.append(threading.Thread(target=writer, args=(i,)))
            threads.append(threading.Thread(target=reader))

        for t in threads:
            t.start()
        for t in threads:
            t.join()

        self.assertEqual(errors, [])
        crate = self.store.get_crate("crate-uuid-1")
        self.assertIsNotNone(crate)

if __name__ == '__main__':
    unittest.main()


