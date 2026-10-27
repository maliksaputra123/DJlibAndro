import os
import unittest
import tempfile
import shutil
from unittest.mock import patch, MagicMock

from app.main import Api
from app.core.store import CrateStore

class TestApi(unittest.TestCase):
    def setUp(self):
        self.test_dir = tempfile.mkdtemp()
        self.store = CrateStore(base_dir=self.test_dir)
        self.api = Api(store=self.store)
        self.fixtures_dir = os.path.join(os.path.dirname(__file__), 'fixtures')
        self.sample_path = os.path.join(self.fixtures_dir, 'sample.djcrate')
        self.real_t4_path = os.path.join(self.fixtures_dir, 'real_t4_sample.djcrate')

    def tearDown(self):
        shutil.rmtree(self.test_dir, ignore_errors=True)

    def test_import_file_success(self):
        res = self.api.import_file(self.sample_path)
        self.assertTrue(res["success"])
        self.assertEqual(res["crateId"], "e8a93b45-1234-4567-89ab-cdef01234567")

        crates = self.api.list_crates()
        self.assertEqual(len(crates), 1)
        self.assertEqual(crates[0]["trackCount"], 6)

    def test_import_real_t4_file(self):
        res = self.api.import_file(self.real_t4_path)
        self.assertTrue(res["success"])
        self.assertEqual(res["crateId"], "88d94ecd-3b10-4a3f-9dfe-86d6aa9808bd")

        crate = self.api.get_crate("88d94ecd-3b10-4a3f-9dfe-86d6aa9808bd")
        self.assertIsNotNone(crate)
        self.assertEqual(len(crate["tracks"]), 3)
        self.assertEqual(crate["tracks"][0]["title"], "I CRY HARDER IN BRAZIL (ZYS EDIT) *preview due to copyright*")
        self.assertEqual(crate["tracks"][0]["tags"]["status"], "Untested")

    def test_import_non_existent_file(self):
        res = self.api.import_file("non_existent_path.djcrate")
        self.assertFalse(res["success"])
        self.assertIn("not found", res["error"].lower())

    def test_import_content_json_string(self):
        with open(self.sample_path, "r", encoding="utf-8") as f:
            content = f.read()
        res = self.api.import_content(content)
        self.assertTrue(res["success"])

    @patch("webbrowser.open_new_tab")
    def test_open_link_success(self, mock_open):
        self.api.import_file(self.sample_path)
        res = self.api.open_link("e8a93b45-1234-4567-89ab-cdef01234567", 10000001)
        self.assertTrue(res["success"])
        mock_open.assert_called_once_with("https://hypeddit.com/track/10000001")

        crate = self.api.get_crate("e8a93b45-1234-4567-89ab-cdef01234567")
        self.assertTrue(crate["tracks"][0]["isOpened"])

    def test_open_link_missing_or_no_link(self):
        self.api.import_file(self.sample_path)
        # Track 10000002 has link: null
        res = self.api.open_link("e8a93b45-1234-4567-89ab-cdef01234567", 10000002)
        self.assertFalse(res["success"])
        self.assertIn("no download link", res["error"].lower())

    def test_delete_crate(self):
        self.api.import_file(self.sample_path)
        self.assertEqual(len(self.api.list_crates()), 1)
        res = self.api.delete_crate("e8a93b45-1234-4567-89ab-cdef01234567")
        self.assertTrue(res["success"])
        self.assertEqual(len(self.api.list_crates()), 0)

    @patch("subprocess.run")
    def test_copy_text(self, mock_run):
        mock_run.return_value = MagicMock(returncode=0)
        res = self.api.copy_text("GENRE: House | ENERGY: Mid | VOCAL: - | STATUS: Untested")
        self.assertTrue(res["success"])
        mock_run.assert_called_once()

    def test_stop_open(self):
        res = self.api.stop_open()
        self.assertTrue(res["stopped"])

    def test_open_all(self):
        self.api.import_file(self.sample_path)
        with patch("app.main.open_links") as mock_open_links:
            mock_open_links.return_value = {
                "opened": [{"id": 1, "url": "https://example.com/1"}],
                "failed": [],
                "skipped": [],
                "remaining": [],
                "stopped": False
            }
            res = self.api.open_all("e8a93b45-1234-4567-89ab-cdef01234567")
            self.assertTrue(res["started"])
            # sample.djcrate has 6 tracks, 1 has link: null -> 5 unopened items
            self.assertEqual(res["count"], 5)

    def test_import_unexpected_error_sanitized(self):
        with patch.object(self.store, "save_crate", side_effect=OSError("Disk full [Errno 28]")):
            res = self.api.import_file(self.sample_path)
            self.assertFalse(res["success"])
            self.assertEqual(res["error"], "Import failed: could not save the crate")

            with open(self.sample_path, "r", encoding="utf-8") as f:
                content = f.read()
            res2 = self.api.import_content(content)
            self.assertFalse(res2["success"])
            self.assertEqual(res2["error"], "Import failed: could not save the crate")

    @patch("webbrowser.open_new_tab", return_value=False)
    def test_open_link_returns_false_fails_and_not_marked(self, mock_open):
        self.api.import_file(self.sample_path)
        res = self.api.open_link("e8a93b45-1234-4567-89ab-cdef01234567", 10000001)
        self.assertFalse(res["success"])
        self.assertEqual(res["error"], "Could not open the browser")

        crate = self.api.get_crate("e8a93b45-1234-4567-89ab-cdef01234567")
        self.assertFalse(crate["tracks"][0]["isOpened"])

    def test_api_injection_and_open_link_false(self):
        fake_opened = []
        def fake_open(url):
            if "10000001" in url:
                return False
            fake_opened.append(url)
            return True

        api = Api(store=self.store, open_fn=fake_open, sleep_fn=lambda s: None)
        api.import_file(self.sample_path)
        res = api.open_link("e8a93b45-1234-4567-89ab-cdef01234567", 10000001)
        self.assertFalse(res["success"])
        self.assertEqual(res["error"], "Could not open the browser")
        crate = api.get_crate("e8a93b45-1234-4567-89ab-cdef01234567")
        self.assertFalse(crate["tracks"][0]["isOpened"])

    def test_open_all_second_attempt_rejected_while_running(self):
        self.api.import_file(self.sample_path)
        self.api._is_opening = True
        res = self.api.open_all("e8a93b45-1234-4567-89ab-cdef01234567")
        self.assertFalse(res["started"])
        self.assertEqual(res["error"], "Batch open is already in progress")
        self.api._is_opening = False

    def test_get_version(self):
        from app import VERSION
        self.assertEqual(VERSION, "0.1.0")
        self.assertEqual(self.api.get_version(), "0.1.0")

    def test_open_all_40_links_sequential_and_callbacks(self):
        local_path = os.path.join(self.fixtures_dir, 'local_links.djcrate')
        res_import = self.api.import_file(local_path)
        self.assertTrue(res_import["success"])
        crate_id = res_import["crateId"]

        opened_urls = []
        sleep_durations = []

        def fake_open(url):
            opened_urls.append(url)
            return True

        def fake_sleep(duration):
            sleep_durations.append(duration)

        class MockWindow:
            def __init__(self):
                self.calls = []
            def evaluate_js(self, js):
                self.calls.append(js)

        window = MockWindow()
        api = Api(store=self.store, open_fn=fake_open, sleep_fn=fake_sleep)
        api.set_window(window)

        res_open = api.open_all(crate_id)
        self.assertTrue(res_open["started"])
        self.assertEqual(res_open["count"], 40)

        # Worker thread should be running and joinable
        self.assertIsNotNone(api._worker)
        api._worker.join(timeout=5)
        self.assertFalse(api._worker.is_alive())

        # 40 links opened in exact order
        expected_urls = [f"http://127.0.0.1:8765/t{i:02d}" for i in range(1, 41)]
        self.assertEqual(opened_urls, expected_urls)

        # sleep_fn called exactly 39 times with 0.3 (not before 1st link)
        self.assertEqual(len(sleep_durations), 39)
        self.assertEqual(sleep_durations, [0.3] * 39)

        # evaluate_js calls: 40 onLinkOpened and 1 onOpenAllFinished
        link_opened_calls = [c for c in window.calls if "onLinkOpened" in c]
        finished_calls = [c for c in window.calls if "onOpenAllFinished" in c]
        self.assertEqual(len(link_opened_calls), 40)
        self.assertEqual(len(finished_calls), 1)
        self.assertIn("false, 0, 0", finished_calls[0])

    def test_open_all_stop_at_15_and_resume_remaining_25(self):
        local_path = os.path.join(self.fixtures_dir, 'local_links.djcrate')
        res_import = self.api.import_file(local_path)
        crate_id = res_import["crateId"]

        opened_urls = []

        class MockWindow:
            def __init__(self):
                self.calls = []
            def evaluate_js(self, js):
                self.calls.append(js)

        window = MockWindow()

        api = None
        def fake_open(url):
            opened_urls.append(url)
            if len(opened_urls) == 15:
                api.stop_open()
            return True

        api = Api(store=self.store, open_fn=fake_open, sleep_fn=lambda d: None)
        api.set_window(window)

        # First run: stops at 15
        res1 = api.open_all(crate_id)
        self.assertTrue(res1["started"])
        self.assertEqual(res1["count"], 40)
        api._worker.join(timeout=5)
        self.assertFalse(api._worker.is_alive())

        self.assertEqual(len(opened_urls), 15)
        finished_calls_1 = [c for c in window.calls if "onOpenAllFinished" in c]
        self.assertEqual(len(finished_calls_1), 1)
        self.assertIn("true, 25, 0", finished_calls_1[0])

        # Second run: open remaining 25
        window.calls.clear()
        res2 = api.open_all(crate_id)
        self.assertTrue(res2["started"])
        self.assertEqual(res2["count"], 25)
        api._worker.join(timeout=5)
        self.assertFalse(api._worker.is_alive())

        self.assertEqual(len(opened_urls), 40)
        self.assertEqual(len(set(opened_urls)), 40)

        finished_calls_2 = [c for c in window.calls if "onOpenAllFinished" in c]
        self.assertEqual(len(finished_calls_2), 1)
        self.assertIn("false, 0, 0", finished_calls_2[0])

        # Verify state.json has exactly 40 entries
        state = self.store._load_state()
        opened_map = state.get("opened", {}).get(crate_id, {})
        self.assertEqual(len(opened_map), 40)

    def test_open_all_link_failure_or_false_in_middle(self):
        local_path = os.path.join(self.fixtures_dir, 'local_links.djcrate')
        res_import = self.api.import_file(local_path)
        crate_id = res_import["crateId"]

        opened_urls = []
        failed_urls = []

        def fake_open(url):
            if "t10" in url:
                failed_urls.append(url)
                return False
            if "t20" in url:
                failed_urls.append(url)
                raise RuntimeError("Network down")
            opened_urls.append(url)
            return True

        class MockWindow:
            def __init__(self):
                self.calls = []
            def evaluate_js(self, js):
                self.calls.append(js)

        window = MockWindow()
        api = Api(store=self.store, open_fn=fake_open, sleep_fn=lambda d: None)
        api.set_window(window)

        res = api.open_all(crate_id)
        self.assertTrue(res["started"])
        self.assertEqual(res["count"], 40)
        api._worker.join(timeout=5)
        self.assertFalse(api._worker.is_alive())

        # 38 opened, 2 failed
        self.assertEqual(len(opened_urls), 38)
        self.assertEqual(len(failed_urls), 2)

        finished_calls = [c for c in window.calls if "onOpenAllFinished" in c]
        self.assertEqual(len(finished_calls), 1)
        self.assertIn("false, 0, 2", finished_calls[0])

        # Verify track 2010 (t10) and 2020 (t20) are NOT marked opened
        crate = api.get_crate(crate_id)
        t10 = next(t for t in crate["tracks"] if t["scTrackId"] == 2010)
        t20 = next(t for t in crate["tracks"] if t["scTrackId"] == 2020)
        self.assertFalse(t10["isOpened"])
        self.assertFalse(t20["isOpened"])

if __name__ == '__main__':
    unittest.main()
