import os
import unittest
import tempfile
import json
from app.core.crate_file import (
    parse_crate_file,
    parse_crate_dict,
    CrateFileError,
    format_copy_tags,
    format_chip_tag,
    format_status_with_marker,
    is_valid_crate_id
)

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

    def test_format_copy_tags_and_chips_sample(self):
        data = parse_crate_file(self.sample_path)
        tracks = data['tracks']

        # Track 0: fully tagged Untested
        self.assertEqual(
            format_copy_tags(tracks[0]['tags']),
            "GENRE: UK Garage | ENERGY: High | VOCAL: Rap | STATUS: Untested"
        )
        self.assertEqual(
            format_chip_tag(tracks[0]['tags']),
            "UK Garage · High · Rap · Untested"
        )

        # Track 2: Proven (with Unicode text in title/artist)
        self.assertEqual(
            format_copy_tags(tracks[2]['tags']),
            "GENRE: Baile/Miami | ENERGY: Peak | VOCAL: Pop | STATUS: Proven"
        )
        self.assertEqual(
            format_chip_tag(tracks[2]['tags']),
            "Baile/Miami · Peak · Pop · ★ Proven"
        )

        # Track 3: null energy
        self.assertEqual(
            format_copy_tags(tracks[3]['tags']),
            "GENRE: Afro | ENERGY: - | VOCAL: Indo | STATUS: Untested"
        )
        self.assertEqual(
            format_chip_tag(tracks[3]['tags']),
            "Afro · Indo · Untested"
        )

        # Track 4: Flopped
        self.assertEqual(
            format_copy_tags(tracks[4]['tags']),
            "GENRE: Jersey Club | ENERGY: Peak | VOCAL: Instrumental | STATUS: Flopped"
        )
        self.assertEqual(
            format_chip_tag(tracks[4]['tags']),
            "Jersey Club · Peak · Instrumental · ✕ Flopped"
        )

        # Track 5: Custom status
        self.assertEqual(
            format_copy_tags(tracks[5]['tags']),
            "GENRE: Bass | ENERGY: Low | VOCAL: - | STATUS: CustomStatus"
        )
        self.assertEqual(
            format_chip_tag(tracks[5]['tags']),
            "Bass · Low · • CustomStatus"
        )

    def test_format_copy_tags_and_chips_real_t4(self):
        data = parse_crate_file(self.real_t4_path)
        tracks = data['tracks']
        self.assertEqual(len(tracks), 3)

        # Real phone export has all tags null except status Untested
        for track in tracks:
            self.assertEqual(
                format_copy_tags(track['tags']),
                "GENRE: - | ENERGY: - | VOCAL: - | STATUS: Untested"
            )
            self.assertEqual(
                format_chip_tag(track['tags']),
                "Untested"
            )

    def test_t5_tagged_if_available(self):
        # Look for t5_tagged.djcrate in _uji_adb/fix17 if Malik generated it
        project_root = os.path.abspath(os.path.join(self.fixtures_dir, '..', '..', '..'))
        t5_candidates = [
            os.path.join(project_root, '_uji_adb', 'fix17', 't5_tagged.djcrate'),
            os.path.join(project_root, '_uji_adb', 'fix17', '2026-10-27', 't5_tagged.djcrate')
        ]
        t5_path = next((p for p in t5_candidates if os.path.exists(p)), None)
        if t5_path:
            data = parse_crate_file(t5_path)
            self.assertTrue(len(data['tracks']) > 0)
            for track in data['tracks']:
                copy_line = format_copy_tags(track.get('tags'))
                self.assertTrue(copy_line.startswith("GENRE:"))
                self.assertIn("STATUS:", copy_line)
                chip_line = format_chip_tag(track.get('tags'))
                self.assertTrue(len(chip_line) > 0)
        else:
            self.skipTest("Optional manual PHY-J7 fixture _uji_adb/fix17/t5_tagged.djcrate not present in repo (covered by real_t4_sample.djcrate and sample.djcrate)")

    def test_sc_track_id_null_fallback(self):
        payload = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "test-id", "name": "Test"},
            "tracks": [
                {"scTrackId": None, "title": "Track Null ID", "artist": "Artist"},
                {"scTrackId": 99999, "title": "Track Int ID", "artist": "Artist"}
            ]
        }
        data = parse_crate_dict(payload)
        self.assertEqual(data['tracks'][0]['scTrackId'], "idx-0")
        self.assertEqual(data['tracks'][1]['scTrackId'], 99999)

    def test_modified_or_unusual_data_handling(self):
        payload = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "test-id", "name": "Test Crate"},
            # app field is intentionally omitted
            "tracks": [
                {
                    "scTrackId": None,
                    "title": None,
                    "artist": None
                },
                {
                    "scTrackId": 1001,
                    "title": 99999,
                    "artist": "Artist Numeric Title"
                },
                {
                    "scTrackId": 2002,
                    "title": "First Duplicate",
                    "artist": "Artist Alpha"
                },
                {
                    "scTrackId": 2002,
                    "title": "Second Duplicate (Should be ignored)",
                    "artist": "Artist Beta"
                },
                {
                    "scTrackId": 3,
                    "title": "Real ID 3 at index 3",
                    "artist": "Artist Real 3"
                },
                {
                    "scTrackId": None,
                    "title": "Null ID at index 4",
                    "artist": "Artist Fallback"
                }
            ]
        }
        data = parse_crate_dict(payload)

        # 1. app omitted -> {}
        self.assertEqual(data["app"], {})

        # 2. Check title/artist null -> ""
        t0 = data["tracks"][0]
        self.assertEqual(t0["title"], "")
        self.assertEqual(t0["artist"], "")
        self.assertEqual(t0["scTrackId"], "idx-0")

        # 3. Check numeric title converted to string
        t1 = data["tracks"][1]
        self.assertEqual(t1["title"], "99999")

        # 4. Check duplicate scTrackId 2002: only first is kept
        # Total tracks: 6 submitted, 1 duplicate -> 5 kept
        self.assertEqual(len(data["tracks"]), 5)
        t2 = data["tracks"][2]
        self.assertEqual(t2["scTrackId"], 2002)
        self.assertEqual(t2["title"], "First Duplicate")
        # Ensure second duplicate is not present
        titles = [t["title"] for t in data["tracks"]]
        self.assertNotIn("Second Duplicate (Should be ignored)", titles)

        # 5. Check real ID 3 and fallback index collision avoidance
        t3 = data["tracks"][3]
        self.assertEqual(t3["scTrackId"], 3)
        self.assertEqual(t3["title"], "Real ID 3 at index 3")

        t4 = data["tracks"][4]
        # index in original array was 5
        self.assertEqual(t4["scTrackId"], "idx-5")
        self.assertNotEqual(t4["scTrackId"], 3)


    def test_artwork_and_permalink_security_sanitization(self):
        payload = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "test-id", "name": "Test"},
            "tracks": [
                {
                    "scTrackId": 1,
                    "title": "Bad Media Track",
                    "artist": "Artist",
                    "artworkUrl": "javascript:alert('xss')",
                    "permalinkUrl": "file:///C:/secret.txt"
                },
                {
                    "scTrackId": 2,
                    "title": "Good Media Track",
                    "artist": "Artist",
                    "artworkUrl": "https://i1.sndcdn.com/artworks-1.jpg",
                    "permalinkUrl": "https://soundcloud.com/artist/good"
                }
            ]
        }
        data = parse_crate_dict(payload)
        self.assertIsNone(data['tracks'][0]['artworkUrl'])
        self.assertIsNone(data['tracks'][0]['permalinkUrl'])
        self.assertEqual(data['tracks'][1]['artworkUrl'], "https://i1.sndcdn.com/artworks-1.jpg")
        self.assertEqual(data['tracks'][1]['permalinkUrl'], "https://soundcloud.com/artist/good")

    def test_invalid_crate_ids_rejected(self):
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
                self.assertFalse(is_valid_crate_id(bad_id), f"ID '{bad_id}' should be invalid")
                payload = {
                    "format": "djcrate",
                    "schemaVersion": 1,
                    "crate": {"id": bad_id, "name": "Test"},
                    "tracks": []
                }
                with self.assertRaises(CrateFileError) as ctx:
                    parse_crate_dict(payload)
                self.assertEqual(str(ctx.exception), "Crate id is not valid")

        # Also verify valid IDs pass
        valid_ids = ["1", "test-id", "crate-uuid-1", "local-links-40-tracks", "88d94ecd-3b10-4a3f-9dfe-86d6aa9808bd"]
        for good_id in valid_ids:
            with self.subTest(good_id=good_id):
                self.assertTrue(is_valid_crate_id(good_id), f"ID '{good_id}' should be valid")

if __name__ == '__main__':
    unittest.main()
