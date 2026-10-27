import unittest
from app.core.opener import open_links

class TestOpener(unittest.TestCase):
    def test_open_links_order_and_sleep(self):
        opened_urls = []
        sleep_durations = []
        progress_events = []

        def fake_open(url):
            opened_urls.append(url)
            return True

        def fake_sleep(duration):
            sleep_durations.append(duration)

        def fake_progress(opened_count, total_count, item):
            progress_events.append((opened_count, total_count, item["id"]))

        items = [
            {"id": 1, "url": "https://example.com/1"},
            {"id": 2, "url": "https://example.com/2"},
            {"id": 3, "url": "https://example.com/3"}
        ]

        result = open_links(
            items=items,
            open_fn=fake_open,
            sleep_fn=fake_sleep,
            on_progress=fake_progress,
            delay=0.3
        )

        # Check order
        self.assertEqual(opened_urls, [
            "https://example.com/1",
            "https://example.com/2",
            "https://example.com/3"
        ])

        # Sleep between links: for 3 links, exactly 2 delays (between 1-2 and 2-3)
        # Not before 1, not after 3!
        self.assertEqual(len(sleep_durations), 2)
        self.assertEqual(sleep_durations, [0.3, 0.3])

        # Check progress callbacks
        self.assertEqual(len(progress_events), 3)
        self.assertEqual(progress_events[0], (1, 3, 1))
        self.assertEqual(progress_events[1], (2, 3, 2))
        self.assertEqual(progress_events[2], (3, 3, 3))

        self.assertFalse(result["stopped"])
        self.assertEqual(len(result["opened"]), 3)
        self.assertEqual(len(result["remaining"]), 0)

    def test_should_stop_stops_and_reports_remaining(self):
        opened_urls = []
        sleep_calls = 0

        def fake_open(url):
            opened_urls.append(url)
            return True

        def fake_sleep(duration):
            nonlocal sleep_calls
            sleep_calls += 1

        items = [
            {"id": 1, "url": "https://example.com/1"},
            {"id": 2, "url": "https://example.com/2"},
            {"id": 3, "url": "https://example.com/3"},
            {"id": 4, "url": "https://example.com/4"}
        ]

        # Stop after opening 2 links
        def should_stop():
            return len(opened_urls) >= 2

        result = open_links(
            items=items,
            open_fn=fake_open,
            sleep_fn=fake_sleep,
            should_stop=should_stop,
            delay=0.3
        )

        self.assertTrue(result["stopped"])
        self.assertEqual(len(result["opened"]), 2)
        self.assertEqual(len(result["remaining"]), 2)
        self.assertEqual(result["remaining"][0]["id"], 3)
        self.assertEqual(result["remaining"][1]["id"], 4)
        self.assertEqual(sleep_calls, 1)

    def test_reject_non_http_urls(self):
        opened_urls = []

        def fake_open(url):
            opened_urls.append(url)

        items = [
            {"id": 1, "url": "javascript:alert(1)"},
            {"id": 2, "url": "file:///C:/Windows/win.ini"},
            {"id": 3, "url": "https://example.com/valid"}
        ]

        result = open_links(
            items=items,
            open_fn=fake_open,
            sleep_fn=lambda d: None
        )

        self.assertEqual(opened_urls, ["https://example.com/valid"])
        self.assertEqual(len(result["skipped"]), 2)
        self.assertEqual(len(result["opened"]), 1)

    def test_link_error_does_not_abort_rest(self):
        opened_urls = []

        def fake_open(url):
            if "fail" in url:
                raise RuntimeError("Failed to spawn browser tab")
            opened_urls.append(url)

        items = [
            {"id": 1, "url": "https://example.com/1"},
            {"id": 2, "url": "https://example.com/fail"},
            {"id": 3, "url": "https://example.com/3"}
        ]

        result = open_links(
            items=items,
            open_fn=fake_open,
            sleep_fn=lambda d: None
        )

        self.assertEqual(len(result["opened"]), 2)
        self.assertEqual(len(result["failed"]), 1)
        self.assertEqual(result["failed"][0]["id"], 2)
        self.assertIn("Failed to spawn", result["failed"][0]["error"])
        self.assertEqual(opened_urls, ["https://example.com/1", "https://example.com/3"])

    def test_open_fn_returns_false_marks_failed(self):
        progress_items = []
        def fake_open(url):
            if "fail" in url:
                return False
            return True

        def fake_progress(opened_count, total_count, item):
            progress_items.append(item["id"])

        items = [
            {"id": 1, "url": "https://example.com/1"},
            {"id": 2, "url": "https://example.com/fail"},
            {"id": 3, "url": "https://example.com/3"}
        ]

        result = open_links(
            items=items,
            open_fn=fake_open,
            sleep_fn=lambda d: None,
            on_progress=fake_progress
        )

        self.assertEqual(len(result["opened"]), 2)
        self.assertEqual(len(result["failed"]), 1)
        self.assertEqual(result["failed"][0]["id"], 2)
        self.assertEqual(progress_items, [1, 3])

if __name__ == '__main__':
    unittest.main()
