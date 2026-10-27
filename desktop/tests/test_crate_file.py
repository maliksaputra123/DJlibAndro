import os
import unittest
import tempfile
import json
from app.core.crate_file import parse_crate_file, parse_crate_dict, CrateFileError

class TestCrateFile(unittest.TestCase):
    def setUp(self):
        self.fixtures_dir = os.path.join(os.path.dirname(__file__), 'fixtures')
        self.sample_path = os.path.join(self.fixtures_dir, 'sample.djcrate')
        self.real_t4_path = os.path.join(self.fixtures_dir, 'real_t4_sample.djcrate')

    def test_parse_sample_success(self):
        data = parse_crate_file(self.sample_path)
        self.assertEqual(data['format'], 'djcrate')
        self.assertEqual(data['schemaVersion'], 1)
        self.assertEqual(data['crate']['name'], 'Weekend Warmup & Peak Time')
        self.assertEqual(len(data['tracks']), 6)

        # Check track ordering preserved
        self.assertEqual(data['tracks'][0]['scTrackId'], 10000001)
        self.assertEqual(data['tracks'][1]['scTrackId'], 10000002)
        self.assertEqual(data['tracks'][2]['scTrackId'], 10000003)
        self.assertEqual(data['tracks'][3]['scTrackId'], 10000004)
        self.assertEqual(data['tracks'][4]['scTrackId'], 10000005)
        self.assertEqual(data['tracks'][5]['scTrackId'], 10000006)

        # Check track with link: null
        self.assertIsNone(data['tracks'][1]['link'])

        # Check Unicode, quotes, &
        t3 = data['tracks'][2]
        self.assertEqual(t3['title'], '"Café del Mar" & "Bossa Nova" — Étude #1 ♪')
        self.assertEqual(t3['artist'], 'DJ João & Sōl')

        # Check tags mixed with null & foreign tag status
        self.assertIsNone(data['tracks'][3]['tags']['energy'])
        self.assertEqual(data['tracks'][5]['tags']['status'], 'CustomStatus')

    def test_parse_real_t4_sample_from_phone(self):
        self.assertTrue(os.path.exists(self.real_t4_path), f"File {self.real_t4_path} should exist")
        data = parse_crate_file(self.real_t4_path)
        self.assertEqual(data['format'], 'djcrate')
        self.assertEqual(data['schemaVersion'], 1)
        self.assertEqual(len(data['tracks']), 3)
        self.assertEqual(data['crate']['id'], '88d94ecd-3b10-4a3f-9dfe-86d6aa9808bd')
        self.assertEqual(data['crate']['name'], 'Crate 2026-10-27 15:03')

        for track in data['tracks']:
            self.assertIsNotNone(track['link'])
            self.assertTrue(track['link']['url'].startswith('https://'))
            self.assertIsNone(track['tags']['genre'])
            self.assertIsNone(track['tags']['energy'])
            self.assertIsNone(track['tags']['vocal'])
            self.assertEqual(track['tags']['status'], 'Untested')

    def test_invalid_format(self):
        payload = {
            "format": "invalid_format",
            "schemaVersion": 1,
            "crate": {"id": "1", "name": "test"},
            "tracks": []
        }
        with self.assertRaises(CrateFileError) as ctx:
            parse_crate_dict(payload)
        self.assertIn("format", str(ctx.exception).lower())

    def test_unsupported_schema_version(self):
        payload = {
            "format": "djcrate",
            "schemaVersion": 2,
            "crate": {"id": "1", "name": "test"},
            "tracks": []
        }
        with self.assertRaises(CrateFileError) as ctx:
            parse_crate_dict(payload)
        self.assertIn("schemaversion 2", str(ctx.exception).lower())

    def test_corrupt_json(self):
        with tempfile.NamedTemporaryFile('w', suffix='.djcrate', delete=False) as f:
            f.write("{ not a valid json")
            tmp_path = f.name
        try:
            with self.assertRaises(CrateFileError) as ctx:
                parse_crate_file(tmp_path)
            self.assertIn("json", str(ctx.exception).lower())
        finally:
            if os.path.exists(tmp_path):
                os.remove(tmp_path)

    def test_tracks_not_a_list(self):
        payload = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "1", "name": "test"},
            "tracks": "not-a-list"
        }
        with self.assertRaises(CrateFileError) as ctx:
            parse_crate_dict(payload)
        self.assertIn("tracks", str(ctx.exception).lower())

    def test_track_limit_exceeded(self):
        fake_tracks = [{"scTrackId": i, "title": f"T{i}", "artist": "A"} for i in range(5001)]
        payload = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "1", "name": "test"},
            "tracks": fake_tracks
        }
        with self.assertRaises(CrateFileError) as ctx:
            parse_crate_dict(payload)
        self.assertIn("5000", str(ctx.exception))

    def test_file_size_limit_exceeded(self):
        with tempfile.NamedTemporaryFile('wb', suffix='.djcrate', delete=False) as f:
            # Write > 10MB (10 * 1024 * 1024 + 10 bytes)
            f.seek(10 * 1024 * 1024 + 10)
            f.write(b'0')
            tmp_path = f.name
        try:
            with self.assertRaises(CrateFileError) as ctx:
                parse_crate_file(tmp_path)
            self.assertIn("10 mb", str(ctx.exception).lower())
        finally:
            if os.path.exists(tmp_path):
                os.remove(tmp_path)

    def test_extra_fields_ignored(self):
        payload = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "1", "name": "test", "extra_crate_field": 999},
            "extra_root": "ignored",
            "tracks": [
                {
                    "scTrackId": 1,
                    "title": "Song",
                    "artist": "Artist",
                    "extra_track_attr": True
                }
            ]
        }
        data = parse_crate_dict(payload)
        self.assertEqual(len(data['tracks']), 1)
        self.assertEqual(data['tracks'][0]['title'], "Song")

    def test_non_http_link_url_treated_as_null(self):
        payload = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "1", "name": "test"},
            "tracks": [
                {
                    "scTrackId": 1,
                    "title": "Bad Link Track 1",
                    "artist": "Hacker",
                    "link": {"url": "javascript:alert(1)", "host": "evil.com", "status": "alive"}
                },
                {
                    "scTrackId": 2,
                    "title": "Bad Link Track 2",
                    "artist": "Hacker",
                    "link": {"url": "file:///C:/Windows/win.ini", "host": "local", "status": "alive"}
                },
                {
                    "scTrackId": 3,
                    "title": "Good Link Track",
                    "artist": "Good DJ",
                    "link": {"url": "https://example.com/download", "host": "example.com", "status": "alive"}
                }
            ]
        }
        data = parse_crate_dict(payload)
        self.assertIsNone(data['tracks'][0]['link'])
        self.assertIsNone(data['tracks'][1]['link'])
        self.assertIsNotNone(data['tracks'][2]['link'])
        self.assertEqual(data['tracks'][2]['link']['url'], "https://example.com/download")

if __name__ == '__main__':
    unittest.main()
