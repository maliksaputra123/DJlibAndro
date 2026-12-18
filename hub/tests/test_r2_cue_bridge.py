"""R2b: hot cue djay (ANLZ PCO2 di USB) -> tag Serato Markers2 di MP3 untuk VirtualDJ."""

import base64
import struct
import tempfile
import unittest
from pathlib import Path

from libcore_py.audio_hash import compute_audio_hash
from libcore_py.cue_bridge import bridge_cues, read_anlz_ext, serato_markers2


def _mp3(path: Path, fill: bytes = b"\x55") -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes((b"\xff\xfb\x90\x00" + fill * 413) * 4)


def _anlz(path: Path, usb_path: str, cues: list[tuple[int, int, str]]) -> None:
    def tag(name: bytes, header_rest: bytes, body: bytes) -> bytes:
        hl = 12 + len(header_rest)
        return name + struct.pack(">II", hl, hl + len(body)) + header_rest + body

    p = (usb_path + "\x00").encode("utf-16-be")
    ppth = tag(b"PPTH", struct.pack(">I", len(p)), p)
    entries = b""
    for hot, ms, name in cues:
        n = (name + "\x00").encode("utf-16-be")
        rest = struct.pack(">I", hot) + b"\x00" * 4 + struct.pack(">I", ms) + b"\xff" * 4 + b"\x00" * 12 + struct.pack(">I", len(n))
        hl = 12 + len(rest) - 0
        entries += b"PCP2" + struct.pack(">II", 16, 12 + len(rest) + len(n)) + rest + n
    pco2 = tag(b"PCO2", struct.pack(">I", 1) + struct.pack(">I", len(cues)), entries)
    body = ppth + pco2
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b"PMAI" + struct.pack(">II", 28, 28 + len(body)) + b"\x00" * 16 + body)


class TestCueBridge(unittest.TestCase):
    def test_reads_anlz_and_writes_serato_tag_without_touching_audio(self):
        from mutagen.id3 import ID3

        with tempfile.TemporaryDirectory() as td:
            t = Path(td)
            _mp3(t / "usb" / "Contents" / "A" / "song-x1.mp3")  # djay copy, same audio
            _anlz(t / "usb" / "PIONEER" / "USBANLZ" / "P001" / "0001" / "ANLZ0000.EXT",
                  "/Contents/A/song-x1.mp3", [(1, 56, "Intro"), (6, 139183, "Drop")])
            info = read_anlz_ext(t / "usb" / "PIONEER" / "USBANLZ" / "P001" / "0001" / "ANLZ0000.EXT")
            self.assertEqual(info["usb_path"], "/Contents/A/song-x1.mp3")
            self.assertEqual(info["cues"], [{"index": 0, "ms": 56, "name": "Intro"}, {"index": 5, "ms": 139183, "name": "Drop"}])

            lib = t / "lib" / "Song.mp3"
            _mp3(lib)
            other = t / "lib" / "Other.mp3"
            _mp3(other, b"\x66")
            before = compute_audio_hash(lib)

            dry = bridge_cues(t / "usb", [lib, other])
            self.assertEqual([a["action"] for a in dry["actions"]], ["would_write", "no_djay_cues"])
            self.assertFalse(ID3(lib).getall("GEOB") if lib.read_bytes()[:3] == b"ID3" else [])

            res = bridge_cues(t / "usb", [lib, other], dry_run=False)
            self.assertEqual(res["actions"][0]["action"], "written")
            self.assertEqual(compute_audio_hash(lib), before)  # audio untouched
            geob = ID3(lib).getall("GEOB:Serato Markers2")[0].data
            raw = geob[2:geob.index(b"\x00", 2)].replace(b"\n", b"")
            dec = base64.b64decode(raw + b"=" * (-len(raw) % 4))
            self.assertIn(b"CUE\x00", dec)
            self.assertIn(struct.pack(">I", 139183) + b"\x00", dec)
            self.assertIn(b"Drop\x00", dec)
            self.assertEqual(list(t.glob("lib/.*")), [])  # no temp left

            again = bridge_cues(t / "usb", [lib], dry_run=False)
            self.assertEqual(again["actions"][0]["action"], "skip_has_cues")  # never overwrites by default

    def test_markers2_min_size(self):
        self.assertEqual(len(serato_markers2([{"index": 0, "ms": 0, "name": "A"}])), 470)


if __name__ == "__main__":
    unittest.main()
