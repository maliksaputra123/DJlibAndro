import json
import os
import shutil
import tempfile
import unittest

from app.core.crate_file import CrateFileError, parse_crate_file
from app.core.opener import open_links
from app.core.store import CrateStore
from app.main import Api


class TestSeamsI9AndI10(unittest.TestCase):
    def setUp(self):
        self.test_dir = tempfile.mkdtemp()
        self.store = CrateStore(base_dir=self.test_dir)
        self.fixtures_dir = os.path.join(os.path.dirname(__file__), "fixtures")
        self.contract_path = os.path.join(self.fixtures_dir, "android_exported_contract.djcrate")
        self.real_t4_path = os.path.join(self.fixtures_dir, "real_t4_sample.djcrate")

    def tearDown(self):
        shutil.rmtree(self.test_dir, ignore_errors=True)

    def test_seam_i9_android_export_desktop_import_every_field_preserved(self):
        with open(self.contract_path, "r", encoding="utf-8") as f:
            expected = json.load(f)

        api = Api(store=self.store)
        res = api.import_file(self.contract_path)
        self.assertTrue(res["success"])

        loaded = api.get_crate(expected["crate"]["id"])
        self.assertIsNotNone(loaded)
        self.assertEqual(loaded["format"], expected["format"])
        self.assertEqual(loaded["schemaVersion"], expected["schemaVersion"])
        self.assertEqual(loaded["crate"]["id"], expected["crate"]["id"])
        self.assertEqual(loaded["crate"]["name"], expected["crate"]["name"])
        self.assertEqual(loaded["crate"]["createdAt"], expected["crate"]["createdAt"])
        self.assertEqual(loaded["crate"]["exportedAt"], expected["crate"]["exportedAt"])
        self.assertEqual(len(loaded["tracks"]), len(expected["tracks"]))

        for exp_track, got_track in zip(expected["tracks"], loaded["tracks"]):
            self.assertEqual(got_track["scTrackId"], exp_track["scTrackId"])
            self.assertEqual(got_track["title"], exp_track["title"])
            self.assertEqual(got_track["artist"], exp_track["artist"])
            self.assertEqual(got_track["artworkUrl"], exp_track["artworkUrl"])
            self.assertEqual(got_track["permalinkUrl"], exp_track["permalinkUrl"])
            self.assertEqual(got_track["link"], exp_track["link"])
            self.assertEqual(got_track["tags"], exp_track["tags"])

        # Also validate historical PHY-J7 export real_t4_sample parses intact
        real_t4 = parse_crate_file(self.real_t4_path)
        self.assertEqual(len(real_t4["tracks"]), 3)

    def test_seam_i9_hostile_variants_rejected(self):
        bad_payloads = [
            '{"format":"other","schemaVersion":1,"crate":{"id":"x","name":"X"},"tracks":[]}',
            '{"format":"djcrate","schemaVersion":99,"crate":{"id":"x","name":"X"},"tracks":[]}',
            '{"format":"djcrate","schemaVersion":1,"crate":{"id":"../../bad","name":"X"},"tracks":[]}',
            '{"format":"djcrate","schemaVersion":1,"crate":{"id":"ok","name":"   "},"tracks":[]}',
            '{"format":"djcrate","schemaVersion":1,"crate":{"id":"ok","name":"X"},"tracks":{}}',
        ]
        api = Api(store=self.store)
        for bad in bad_payloads:
            with self.subTest(payload=bad):
                res = api.import_content(bad)
                self.assertFalse(res["success"])

    def test_seam_i10_end_to_end_import_open_state_and_opener_pacing(self):
        opened_urls = []
        sleeps = []
        api = Api(
            store=self.store,
            open_fn=lambda u: opened_urls.append(u) or True,
            sleep_fn=lambda d: sleeps.append(d),
        )
        res = api.import_file(self.contract_path)
        self.assertTrue(res["success"])
        cid = res["crateId"]

        # Opening track 990001 persists in state.json and reflects in list_crates
        open_res = api.open_link(cid, 990001)
        self.assertTrue(open_res["success"])
        self.assertEqual(opened_urls, ["https://hypeddit.com/track/990001"])
        listed = api.list_crates()
        self.assertEqual(listed[0]["openedCount"], 1)

        # Track without link returns clean error without calling opener
        no_link_res = api.open_link(cid, 990002)
        self.assertFalse(no_link_res["success"])

        # Opener helper enforces scheme filter even if invoked directly
        batch = open_links(
            items=[
                {"id": 1, "url": "https://hypeddit.com/track/990001"},
                {"id": 2, "url": "javascript:alert(1)"},
                {"id": 3, "url": "https://toneden.io/tiga/bootleg"},
            ],
            open_fn=lambda u: opened_urls.append(u) or True,
            sleep_fn=lambda d: sleeps.append(d),
            delay=0.3,
        )
        self.assertEqual(len(batch["opened"]), 2)
        self.assertEqual(len(batch["skipped"]), 1)
        self.assertEqual(sleeps, [0.3])
