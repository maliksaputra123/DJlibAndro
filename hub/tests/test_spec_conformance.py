"""Uji kesesuaian libcore_py terhadap 00_PUSAT_PANDUAN\\spec\\fixtures\\*.json."""

import json
import unittest
from pathlib import Path

from libcore_py.audio_hash import UnsupportedAudioFormatError, compute_audio_hash
from libcore_py.exporters.vdj import format_mytag_comment
from libcore_py.hlc import HLC, parse_hlc
from libcore_py.naming import format_filename_s4
from libcore_py.reconciler import reconcile_events

FIXTURES_DIR = Path(__file__).resolve().parents[2] / "00_PUSAT_PANDUAN" / "spec" / "fixtures"


class TestSpecConformance(unittest.TestCase):
    def test_payload_hash_amd009_fixtures(self):
        ph_dir = FIXTURES_DIR / "payload-hash"
        exp = json.loads((ph_dir / "expected.json").read_text(encoding="utf-8"))
        for fn, expected_hash in exp["files"].items():
            got = compute_audio_hash(ph_dir / fn)
            self.assertEqual(got, expected_hash, msg=fn)
            self.assertTrue(got.startswith("p1:"), msg=fn)
        for a, b in exp["same_hash_pairs"]:
            self.assertEqual(compute_audio_hash(ph_dir / a), compute_audio_hash(ph_dir / b), msg=f"{a}=={b}")
        for a, b in exp["different_hash_pairs"]:
            self.assertNotEqual(compute_audio_hash(ph_dir / a), compute_audio_hash(ph_dir / b), msg=f"{a}!={b}")
        for ufn in exp["unsupported_files"]:
            with self.assertRaises(UnsupportedAudioFormatError):
                compute_audio_hash(ph_dir / ufn)
    def test_naming_s4_fixtures(self):
        data = json.loads((FIXTURES_DIR / "naming-cases.json").read_text(encoding="utf-8"))
        for c in data["cases"]:
            inp = c["input"]
            got = format_filename_s4(
                inp["artist"], inp["title"], inp["mix"], inp["ext"], inp["audio_hash"], inp["existing"]
            )
            if "expected" in c:
                self.assertEqual(got, c["expected"], msg=c["name"])
            else:
                self.assertLessEqual(len(got), c["expected_max_len"], msg=c["name"])
                self.assertTrue(got.endswith(c["expected_suffix"]), msg=c["name"])

    def test_hlc_s9_fixtures(self):
        data = json.loads((FIXTURES_DIR / "hlc-cases.json").read_text(encoding="utf-8"))
        for c in data["cases"]:
            if "expected_next_ts" in c:
                st = c["local_state"]
                clock = HLC(device_id=st["dev"], last_ms=st["ms"], counter=st["counter"])
                nxt, warn = clock.receive(c["remote_ts"], now_ms=c["local_ms"])
                self.assertEqual(nxt, c["expected_next_ts"], msg=c["name"])
                self.assertEqual(warn, c["expected_drift_warning"], msg=c["name"])
            else:
                a, b = c["compare_a"], c["compare_b"]
                winner = a if parse_hlc(a) > parse_hlc(b) else b
                self.assertEqual(winner, c["expected_winner"], msg=c["name"])

    def test_merge_s5_fixtures(self):
        data = json.loads((FIXTURES_DIR / "merge-cases.json").read_text(encoding="utf-8"))
        for c in data["cases"]:
            state = reconcile_events(c["events"])
            if "expected_tags" in c:
                got_tags = {tid: tr["tags"] for tid, tr in state["tracks"].items()}
                self.assertEqual(got_tags, c["expected_tags"], msg=c["name"])
            if "expected_crates" in c:
                got_crates = {cid: cr["tracks"] for cid, cr in state["crates"].items()}
                self.assertEqual(got_crates, c["expected_crates"], msg=c["name"])

    def test_comment_mytag_s8_fixtures(self):
        data = json.loads((FIXTURES_DIR / "comment-mytag-cases.json").read_text(encoding="utf-8"))
        for c in data["cases"]:
            inp = c["input"]
            got1 = format_mytag_comment(
                inp["existing_comment"],
                energy=inp.get("energy"),
                vocal=inp.get("vocal"),
                status=inp.get("status"),
            )
            self.assertEqual(got1, c["expected"], msg=c["name"])
            # Uji idempoten: jalankan ulang pada hasil pertama harus identik tanpa duplikat segmen
            got2 = format_mytag_comment(
                got1,
                energy=inp.get("energy"),
                vocal=inp.get("vocal"),
                status=inp.get("status"),
            )
            self.assertEqual(got2, c["expected"], msg=f"{c['name']} (idempotent 2nd pass)")

    def test_unknown_event_type_ignored_forward_compat(self):
        events = [
            {
                "v": 1,
                "id": "01JFA100000000000000000099",
                "ts": "1797486399000-0000-pc_utama",
                "dev": "pc_utama",
                "type": "future.unknown_event_v99",
                "payload": {"anything": True},
            }
        ]
        state = reconcile_events(events)
        self.assertEqual(state["tracks"], {})
        self.assertEqual(state["crates"], {})


if __name__ == "__main__":
    unittest.main()
