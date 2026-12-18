"""R2: cek siap-club per crate (hanya baca)."""

import tempfile
import unittest
from pathlib import Path

from libcore_py.club_check import club_check
from libcore_py.events import EventStore


def _add(ev: EventStore, root: Path, rel: str, data: bytes = b"x") -> str:
    p = root / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_bytes(data)
    tid = p.stem[:20]
    ev.append("track.added", {"id": tid, "path": rel, "audio_hash": "h" + tid,
                              "source": {"type": "manual"}, "tags": {}})
    return tid


class TestClubCheck(unittest.TestCase):
    def _lib(self, td: str):
        root = Path(td)
        ev = EventStore(root, "pc_utama")
        ids = {
            "mp3": _add(ev, root, "FILE LAGU/A - Ok.mp3"),
            "flac": _add(ev, root, "FILE LAGU/B - Lossless.flac"),
            "hi": _add(ev, root, "FILE LAGU/C - HiRes.wav"),
            "ogg": _add(ev, root, "FILE LAGU/D - Ogg.ogg"),
            "gone": _add(ev, root, "FILE LAGU/E - Gone.mp3"),
        }
        (root / "FILE LAGU/E - Gone.mp3").unlink()
        ev.append("crate.set", {"crate_id": "c1", "name": "Club Set"})
        for t in ids.values():
            ev.append("crate.add", {"crate_id": "c1", "track_id": t})
        ev.append("crate.set", {"crate_id": "c2", "name": "Safe"})
        ev.append("crate.add", {"crate_id": "c2", "track_id": ids["mp3"]})
        return root

    @staticmethod
    def _probe(p: Path) -> dict:
        if p.suffix == ".wav":
            return {"codec": "pcm_f32le", "sample_rate": 192000, "bits": 32, "float": True}
        # MP3 decodes to float planar in ffprobe: must not be flagged
        return {"codec": p.suffix[1:], "sample_rate": 44100, "bits": 16, "float": p.suffix == ".mp3"}

    def test_cdj3000_flags_format_rate_missing(self):
        with tempfile.TemporaryDirectory() as td:
            root = self._lib(td)
            res = club_check(root, probe=self._probe)
            self.assertFalse(res["ready"])
            c1 = next(c for c in res["crates"] if c["name"] == "Club Set")
            codes = {s["path"]: {i["code"] for i in s["issues"]} for s in c1["problems"]}
            self.assertEqual(codes["FILE LAGU/D - Ogg.ogg"], {"format"})
            self.assertEqual(codes["FILE LAGU/C - HiRes.wav"], {"sample_rate", "bit_depth"})
            self.assertEqual(codes["FILE LAGU/E - Gone.mp3"], {"missing"})
            self.assertNotIn("FILE LAGU/B - Lossless.flac", codes)  # FLAC fine on CDJ-3000
            self.assertTrue(next(c for c in res["crates"] if c["name"] == "Safe")["ready"])
            self.assertTrue((root / "FILE LAGU/D - Ogg.ogg").is_file())  # read-only

    def test_old_cdj_rejects_flac_and_crate_filter(self):
        with tempfile.TemporaryDirectory() as td:
            root = self._lib(td)
            res = club_check(root, target="old", crate="club set", probe=self._probe)
            self.assertEqual(res["crates_checked"], 1)
            codes = {s["path"]: {i["code"] for i in s["issues"]} for s in res["crates"][0]["problems"]}
            self.assertEqual(codes["FILE LAGU/B - Lossless.flac"], {"format"})

    def test_usb_filesystem_and_space(self):
        with tempfile.TemporaryDirectory() as td:
            root = self._lib(td)
            res = club_check(root, crate="Safe", usb=td, probe=self._probe, fs_probe=lambda p: "NTFS")
            self.assertFalse(res["usb"]["fs_ok"])
            self.assertTrue(res["usb"]["space_ok"])
            self.assertFalse(res["ready"])
            res = club_check(root, crate="Safe", usb=td, probe=self._probe, fs_probe=lambda p: "EXFAT")
            self.assertTrue(res["ready"])

    def test_all_songs_group(self):
        with tempfile.TemporaryDirectory() as td:
            root = self._lib(td)
            res = club_check(root, all_songs=True, probe=self._probe)
            self.assertEqual(res["crates_checked"], 1)
            self.assertEqual(res["crates"][0]["tracks"], 4)  # files on disk (Gone.mp3 deleted)
            res = club_check(root, folder=root / "FILE LAGU", probe=self._probe)
            self.assertEqual(res["crates"][0]["name"], "FILE LAGU")
            self.assertEqual(res["crates"][0]["bad"], 2)

    def test_unknown_target(self):
        with tempfile.TemporaryDirectory() as td:
            with self.assertRaises(ValueError):
                club_check(td, target="cdj9000")


if __name__ == "__main__":
    unittest.main()
