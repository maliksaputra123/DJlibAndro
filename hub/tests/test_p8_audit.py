import json
import tempfile
import unittest
from pathlib import Path

from libcore_py.audio_hash import compute_audio_hash
from libcore_py.audit import audit_library
from libcore_py.events import EventStore


def _wav(path: Path, payload: bytes) -> None:
    import struct
    path.parent.mkdir(parents=True, exist_ok=True)
    fmt = struct.pack("<HHIIHH", 1, 1, 8000, 16000, 2, 16)
    body = b"WAVE" + b"fmt " + struct.pack("<I", len(fmt)) + fmt + b"data" + struct.pack("<I", len(payload)) + payload
    path.write_bytes(b"RIFF" + struct.pack("<I", len(body)) + body)


class TestAudit(unittest.TestCase):
    def test_audit_reports_missing_changed_unreadable_and_backup_gaps(self):
        with tempfile.TemporaryDirectory() as td, tempfile.TemporaryDirectory() as tb:
            root, bak = Path(td), Path(tb)
            ok = root / "FILE LAGU" / "A - Ok.wav"
            _wav(ok, b"\x01\x02" * 50)
            gone = root / "FILE LAGU" / "B - Gone.wav"
            _wav(gone, b"\x03\x04" * 50)
            ev = EventStore(root, "pc_utama")
            for p in (ok, gone):
                ev.append("track.added", {"id": p.stem, "path": p.relative_to(root).as_posix(),
                                          "audio_hash": compute_audio_hash(p), "source": {"type": "manual"}, "tags": {}})
            gone.unlink()
            (root / "FILE LAGU" / "C - Broken.wav").write_bytes(b"not audio")
            (root / "_KARANTINA").mkdir()
            (root / "_KARANTINA" / "x.wav").write_bytes(b"")  # outside scope: ignored
            _wav(bak / "FILE LAGU" / "A - Ok.wav", b"\x01\x02" * 50)

            res = audit_library(root, bak)
            self.assertFalse(res["ok"])
            self.assertEqual(res["catalog"]["missing"], ["FILE LAGU/B - Gone.wav"])
            self.assertEqual(res["files"]["audio_in_scope"], 2)
            self.assertEqual(res["files"]["unreadable"], ["FILE LAGU/C - Broken.wav"])
            self.assertEqual(res["backup"]["missing_files"], ["FILE LAGU/C - Broken.wav"])
            self.assertTrue(ok.is_file())  # read-only

    def test_audit_clean_library_is_ok(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _wav(root / "FILE LAGU" / "A - Ok.wav", b"\x05" * 64)
            res = audit_library(root)
            self.assertTrue(res["ok"], json.dumps(res))
            self.assertFalse(res["backup"]["checked"])


if __name__ == "__main__":
    unittest.main()
