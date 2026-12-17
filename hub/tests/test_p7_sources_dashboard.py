"""Tes unit P7: tautan SoundCloud -> katalog (link-sources) dan data dasbor Hub."""

import json
import tempfile
import unittest
from pathlib import Path

from libcore_py.dashboard import build_dashboard, sync_section
from libcore_py.events import EventStore
from libcore_py.sources import link_sources, match_url, slug_tokens


def _write_marker(root: Path) -> None:
    d = root / ".djlib"
    d.mkdir(parents=True, exist_ok=True)
    (d / "library.json").write_text(
        json.dumps({"library_id": "11111111-2222-4333-8444-555555555555", "spec": 1,
                    "created": "2026-12-17T18:30:00+07:00"}),
        encoding="utf-8",
    )


def _add_track(store: EventStore, tid: str, artist: str, title: str, source: str = "browser") -> None:
    store.append("track.added", {
        "id": tid, "path": f"FILE LAGU/_BARU/{artist} - {title}.mp3", "audio_hash": f"p1:{tid}",
        "source": {"type": source}, "tags": {"artist": artist, "title": title},
    })


class TestSlugMatching(unittest.TestCase):
    def test_slug_tokens(self):
        title, user = slug_tokens("https://soundcloud.com/fisher-music/losing-it-extended-mix?si=abc")
        self.assertEqual(title, {"losing", "it"})
        self.assertEqual(user, {"fisher", "music"})

    def test_match_unique_and_ambiguous(self):
        tracks = {
            "a": {"status": "active", "path": "x/Fisher - Losing It.mp3", "tags": {"artist": "Fisher", "title": "Losing It"}},
            "b": {"status": "active", "path": "x/Chris Lake - Losing It (Remix).mp3", "tags": {"artist": "Chris Lake", "title": "Losing It (Remix)"}},
            "c": {"status": "removed", "path": "x/Fisher - Stop It.mp3", "tags": {"artist": "Fisher", "title": "Stop It"}},
        }
        # Dua lagu punya "losing it"; nama pengunggah 'fisher' mempersempit jadi satu.
        self.assertEqual(match_url("https://soundcloud.com/fisher/losing-it", tracks), ("a", "matched"))
        self.assertEqual(match_url("https://soundcloud.com/someone/losing-it", tracks), (None, "ambiguous"))
        # Lagu yang sudah dihapus tidak dicocokkan.
        self.assertEqual(match_url("https://soundcloud.com/fisher/stop-it", tracks), (None, "no_match"))
        self.assertEqual(match_url("https://soundcloud.com/fisher/it", tracks), (None, "slug_too_short"))


class TestLinkSources(unittest.TestCase):
    def test_link_dry_run_apply_idempotent(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_marker(root)
            pc = EventStore(root, "pc_utama")
            _add_track(pc, "t1", "Fisher", "Losing It")
            hp = EventStore(root, "poco_x8_pro")
            hp.append("source.linked", {"soundcloud_url": "https://soundcloud.com/fisher/losing-it",
                                        "link_status": "unchecked"})
            hp.append("source.linked", {"soundcloud_url": "https://soundcloud.com/x/unknown-song-here",
                                        "link_status": "dead"})

            dry = link_sources(root, "pc_utama", dry_run=True)
            self.assertEqual(dry["linked"], 1)
            self.assertFalse(any('"source.linked"' in l for l in (root / "_HUB/events/pc_utama.jsonl").read_text().splitlines()))

            real = link_sources(root, "pc_utama", dry_run=False)
            self.assertEqual(real["linked"], 1)
            lines = [json.loads(l) for l in (root / "_HUB/events/pc_utama.jsonl").read_text().splitlines()]
            ev = [e for e in lines if e["type"] == "source.linked"][0]
            # Status "unchecked" lama (di luar enum spec) dinormalkan ke "unknown".
            self.assertEqual(ev["payload"], {"id": "t1", "soundcloud_url": "https://soundcloud.com/fisher/losing-it",
                                             "link_status": "unknown"})

            again = link_sources(root, "pc_utama", dry_run=False)
            self.assertEqual(again["linked"], 0)
            self.assertEqual(again["already_linked"], 1)


class TestDashboard(unittest.TestCase):
    def test_dashboard_sections(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_marker(root)
            (root / "_HUB").mkdir(exist_ok=True)
            (root / "_HUB" / "devices.json").write_text(json.dumps({"schema": 1, "devices": [
                {"device_id": "pc_utama", "name": "PC Rumah Malik", "platform": "windows"}]}), encoding="utf-8")
            pc = EventStore(root, "pc_utama")
            _add_track(pc, "t1", "Fisher", "Losing It")
            _add_track(pc, "t2", "Fisher", "Losing It Copy")
            pc.append("dup.suspected", {"ids": ["t1", "t2"], "reason": "exact_audio_hash_match"})
            hp = EventStore(root, "poco_x8_pro")
            hp.append("download.requested", {"request_id": "r1", "query": "Bicep Glue", "requested_by": "poco_x8_pro"})
            (root / "_MASUK" / "browser").mkdir(parents=True)
            (root / "_MASUK" / "browser" / "a.mp3").write_bytes(b"x")
            (root / "_MASUK" / "browser" / "a.mp3.crdownload").write_bytes(b"x")
            (root / "_KARANTINA" / "rusak").mkdir(parents=True)
            (root / "_KARANTINA" / "rusak" / "bad.mp3").write_bytes(b"x")

            d = build_dashboard(root, use_syncthing=False, volume_probe=lambda r: {"health": "Healthy"})
            self.assertEqual(d["queue"]["masuk_files"], 1)
            self.assertEqual(d["queue"]["by_source"]["browser"], 1)
            self.assertEqual(d["queue"]["soulseek_pending_queries"], ["Bicep Glue"])
            self.assertEqual(d["quarantine"]["karantina_total"], 1)
            self.assertEqual(len(d["quarantine"]["duplicates"]), 1)
            self.assertEqual(d["library"]["tracks_active"], 2)
            self.assertFalse(d["disk"]["warning"] and d["disk"]["free_pct"] >= 10)
            self.assertEqual(d["recent_events"][0]["type"], "download.requested")
            devs = {x["device_id"]: x for x in d["devices"]}
            self.assertTrue(devs["pc_utama"]["registered"])
            self.assertFalse(devs["poco_x8_pro"]["registered"])
            self.assertEqual(devs["poco_x8_pro"]["events"], 1)
            self.assertIn("stems siap", d["stems"]["label"])
            self.assertEqual(d["sync"]["ok"], False)

    def test_sync_section_with_fake_syncthing(self):
        replies = {
            "/rest/db/status": {"state": "idle", "needFiles": 0, "globalFiles": 500},
            "/rest/stats/folder": {"dj-library-main": {"lastScan": "2026-12-17T20:00:00+07:00",
                                                       "lastFile": {"filename": "FILE LAGU/a.mp3"}}},
            "/rest/stats/device": {"PEER": {"lastSeen": "2026-12-17T20:01:00+07:00"}},
            "/rest/system/connections": {"connections": {"PEER": {"connected": True}}},
            "/rest/config/devices": [{"deviceID": "ME", "name": "pc"}, {"deviceID": "PEER", "name": "Poco"}],
            "/rest/system/status": {"myID": "ME"},
        }

        def fake_get(url, key):
            self.assertEqual(key, "SECRETKEY123")
            return replies[url.split("8384", 1)[1].split("?", 1)[0]]

        s = sync_section("SECRETKEY123", http_get=fake_get)
        self.assertTrue(s["in_sync"])
        self.assertEqual(s["peers"], [{"name": "Poco", "connected": True, "last_seen": "2026-12-17T20:01:00+07:00"}])
        self.assertNotIn("SECRETKEY123", json.dumps(s))
        self.assertFalse(sync_section(None)["ok"])


if __name__ == "__main__":
    unittest.main()
