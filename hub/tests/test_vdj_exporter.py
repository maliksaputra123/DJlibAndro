"""Tes unit plugin exporters/vdj (Fase P6: MyTag, M3U8/.vdjfolder relatif, Siapkan Stems, stems siap X/Y)."""

import json
import shutil
import struct
import tempfile
import unittest
from pathlib import Path
from xml.etree import ElementTree as ET

from libcore_py.audio_hash import compute_audio_hash
from libcore_py.cli import main as cli_main
from libcore_py.events import EventStore
from libcore_py.exporters.vdj import (
    export_crates_vdj,
    export_prepare_stems_m3u,
    format_mytag_comment,
    scan_stems_status,
    write_mytag,
)
from libcore_py.scope import write_default_scope


def _write_marker(root: Path) -> None:
    d = root / ".djlib"
    d.mkdir(parents=True, exist_ok=True)
    (d / "library.json").write_text(
        json.dumps(
            {
                "library_id": "11111111-2222-4333-8444-555555555555",
                "spec": 1,
                "created": "2026-12-17T18:30:00+07:00",
            }
        ),
        encoding="utf-8",
    )


def _make_minimal_wav(path: Path, with_isft: bool = True) -> None:
    fmt_chunk = struct.pack("<HHIIHH", 1, 1, 44100, 88200, 2, 16)
    pcm = b"\x00\x01" * 200
    body = bytearray(b"WAVE")
    body.extend(b"fmt " + struct.pack("<I", len(fmt_chunk)) + fmt_chunk)
    body.extend(b"data" + struct.pack("<I", len(pcm)) + pcm)
    if with_isft:
        isft = b"Lavf60.16.100\x00"
        info = b"INFO" + b"ISFT" + struct.pack("<I", len(isft)) + isft
        body.extend(b"LIST" + struct.pack("<I", len(info)) + info)
    path.write_bytes(b"RIFF" + struct.pack("<I", len(body)) + bytes(body))


def _make_minimal_mp3(path: Path) -> None:
    # 4 valid MPEG1 Layer3 128kbps 44.1kHz frames (417 bytes each)
    frame = b"\xff\xfb\x90\x00" + (b"\x55" * 413)
    path.write_bytes(frame * 4)


class TestVdjExporter(unittest.TestCase):
    def test_format_mytag_comment_preserves_existing_and_is_idempotent(self):
        orig = "https://open.spotify.com/track/abc"
        c1 = format_mytag_comment(orig, energy="Peak", vocal="Vocal", status="Ready")
        self.assertEqual(c1, "https://open.spotify.com/track/abc [DJHUB: E=Peak | V=Vocal | S=Ready]")

        # Update idempotently without duplicating [DJHUB: ...]
        c2 = format_mytag_comment(c1, energy="High", vocal=None, status="Tested")
        self.assertEqual(c2, "https://open.spotify.com/track/abc [DJHUB: E=High | S=Tested]")

        # Empty existing comment
        c3 = format_mytag_comment("", energy="Warmup", vocal="Instrumental", status="Untested")
        self.assertEqual(c3, "[DJHUB: E=Warmup | V=Instrumental | S=Untested]")

    def test_write_mytag_wav_preserves_isft_and_payload_hash_and_skips_bpm_key(self):
        with tempfile.TemporaryDirectory() as td:
            wav = Path(td) / "sample.wav"
            _make_minimal_wav(wav, with_isft=True)
            h_before = compute_audio_hash(wav)

            # dry-run tidak mengubah file
            raw_before = wav.read_bytes()
            r_dry = write_mytag(wav, genre="Tech House", energy="Peak", vocal="Vocal", status="Ready", dry_run=True)
            self.assertTrue(r_dry["ok"])
            self.assertEqual(wav.read_bytes(), raw_before)

            # apply
            r_app = write_mytag(wav, genre="Tech House", energy="Peak", vocal="Vocal", status="Ready", dry_run=False)
            self.assertTrue(r_app["ok"])
            self.assertEqual(compute_audio_hash(wav), h_before)

            raw_after = wav.read_bytes()
            # ISFT tetap utuh, IGNR dan ICMT tertulis di LIST/INFO
            self.assertIn(b"ISFT", raw_after)
            self.assertIn(b"Lavf60.16.100", raw_after)
            self.assertIn(b"IGNR", raw_after)
            self.assertIn(b"Tech House", raw_after)
            self.assertIn(b"ICMT", raw_after)
            self.assertIn(b"[DJHUB: E=Peak | V=Vocal | S=Ready]", raw_after)
            # BPM & Key tidak pernah ditulis
            self.assertNotIn(b"TBPM", raw_after)
            self.assertNotIn(b"TKEY", raw_after)

    def test_write_mytag_mp3_preserves_existing_bpm_and_key(self):
        from mutagen.id3 import TBPM, TKEY
        from mutagen.mp3 import MP3

        with tempfile.TemporaryDirectory() as td:
            mp3 = Path(td) / "track.mp3"
            _make_minimal_mp3(mp3)
            audio = MP3(str(mp3))
            audio.add_tags()
            audio.tags.add(TBPM(encoding=3, text=["128"]))
            audio.tags.add(TKEY(encoding=3, text=["Am"]))
            audio.save(v2_version=3)

            h_before = compute_audio_hash(mp3)
            r = write_mytag(mp3, genre="UK Garage", energy="High", vocal="Chop", status="Ready", dry_run=False)
            self.assertTrue(r["ok"])
            self.assertEqual(compute_audio_hash(mp3), h_before)

            check = MP3(str(mp3))
            self.assertEqual(str(check.tags["TCON"]), "UK Garage")
            self.assertEqual(str(check.tags["TBPM"]), "128")
            self.assertEqual(str(check.tags["TKEY"]), "Am")
            comms = [str(v) for k, v in check.tags.items() if k.startswith("COMM")]
            self.assertIn("[DJHUB: E=High | V=Chop | S=Ready]", comms)

    def test_export_crates_and_stems_dashboard_and_prepare_m3u(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td) / "lib"
            root.mkdir()
            _write_marker(root)
            write_default_scope(root)

            t1 = root / "FILE LAGU" / "Artist A - Track One.mp3"
            t2 = root / "FILE LAGU" / "Artist B - Track Two.wav"
            t1.parent.mkdir(parents=True, exist_ok=True)
            _make_minimal_mp3(t1)
            _make_minimal_wav(t2)

            store = EventStore(root, "pc_utama")
            store.append(
                "track.added",
                {
                    "id": "trk-1",
                    "path": "FILE LAGU/Artist A - Track One.mp3",
                    "audio_hash": compute_audio_hash(t1),
                    "source": {"type": "manual"},
                    "tags": {"GENRE": "UK Garage"},
                },
            )
            store.append(
                "track.added",
                {
                    "id": "trk-2",
                    "path": "FILE LAGU/Artist B - Track Two.wav",
                    "audio_hash": compute_audio_hash(t2),
                    "source": {"type": "manual"},
                    "tags": {"GENRE": "Tech House"},
                },
            )
            store.append("crate.set", {"crate_id": "cr-1", "name": "Peak Hour: Club"})
            store.append("crate.add", {"crate_id": "cr-1", "track_id": "trk-1"})
            store.append("crate.add", {"crate_id": "cr-1", "track_id": "trk-2"})

            # Simulasi 1 stem sudah siap di dalam subfolder hash gaya VDJ (_STEMS/FILE LAGU..1234-ABCD/)
            stem_sub = root / "_STEMS" / "FILE LAGU..1234-ABCD"
            stem_sub.mkdir(parents=True, exist_ok=True)
            (stem_sub / "Artist A - Track One.mp3.vdjstems").write_bytes(b"fake-vdjstems")

            # Cek dasbor stems siap X/Y
            st = scan_stems_status(root)
            self.assertEqual(st["ready"], 1)
            self.assertEqual(st["total"], 2)
            self.assertEqual(st["label"], "stems siap 1/2")
            self.assertEqual(st["missing_tracks"], ["FILE LAGU/Artist B - Track Two.wav"])

            # Dry-run export tidak membuat folder _CRATES
            exp_dry = export_crates_vdj(root, dry_run=True)
            self.assertTrue(exp_dry["dry_run"])
            self.assertFalse((root / "_CRATES").exists())

            # Apply export crates (Opsi A: .vdjfolder di _CRATES\, .m3u8 di _CRATES\m3u8\, Siapkan Stems di _CRATES\)
            exp_app = export_crates_vdj(root, dry_run=False)
            self.assertEqual(exp_app["crates_exported"], 1)
            vdj_file = root / "_CRATES" / "Peak Hour Club.vdjfolder"
            m3u_file = root / "_CRATES" / "m3u8" / "Peak Hour Club.m3u8"
            self.assertTrue(vdj_file.is_file())
            self.assertTrue(m3u_file.is_file())
            # Tidak ada file .m3u8 crate dobel di akar _CRATES\
            self.assertFalse((root / "_CRATES" / "Peak Hour Club.m3u8").exists())

            m3u_lines = m3u_file.read_text(encoding="utf-8").splitlines()
            self.assertEqual(m3u_lines[0], "#EXTM3U")
            self.assertIn("..\\..\\FILE LAGU\\Artist A - Track One.mp3", m3u_lines)
            self.assertIn("..\\..\\FILE LAGU\\Artist B - Track Two.wav", m3u_lines)
            # Pastikan relatif backslash murni (tanpa huruf drive absolut & tanpa slash campur) & file ada
            for ln in m3u_lines[1:]:
                self.assertNotIn(":\\", ln)
                self.assertNotIn("/", ln)
                self.assertTrue(ln.startswith("..\\..\\"))
                self.assertTrue((m3u_file.parent / ln).resolve().is_file())

            vf_root = ET.fromstring(vdj_file.read_text(encoding="utf-8"))
            self.assertEqual(vf_root.tag, "VirtualFolder")
            self.assertEqual(vf_root.attrib.get("noDuplicates"), "yes")
            songs = vf_root.findall("song")
            paths = [el.attrib["path"] for el in songs]
            self.assertEqual(
                paths,
                ["..\\FILE LAGU\\Artist A - Track One.mp3", "..\\FILE LAGU\\Artist B - Track Two.wav"],
            )
            for el in songs:
                self.assertNotIn("/", el.attrib["path"])
                self.assertNotIn(":\\", el.attrib["path"])
                self.assertGreater(int(el.attrib["size"]), 0)
                self.assertTrue((vdj_file.parent / el.attrib["path"]).resolve().is_file())

            # Siapkan Stems.m3u8 tetap di _CRATES\ (kedalaman 1: ..\FILE LAGU\...)
            prep = export_prepare_stems_m3u(root, dry_run=False)
            self.assertEqual(prep["tracks_to_prepare"], 1)
            self.assertEqual(prep["stems_label"], "stems siap 1/2")
            prep_lines = (root / "_CRATES" / "Siapkan Stems.m3u8").read_text(encoding="utf-8").splitlines()
            self.assertEqual(prep_lines, ["#EXTM3U", "..\\FILE LAGU\\Artist B - Track Two.wav"])

            # Uji kedalaman bersarang (_CRATES\sub -> .vdjfolder ..\..\ dan m3u8 ..\..\..\) tanpa slash campur
            nested_out = root / "_CRATES" / "sub"
            exp_nested = export_crates_vdj(root, out_dir=nested_out, dry_run=False)
            self.assertEqual(exp_nested["crates_exported"], 1)
            nested_vf = ET.fromstring((nested_out / "Peak Hour Club.vdjfolder").read_text(encoding="utf-8"))
            nested_paths = [el.attrib["path"] for el in nested_vf.findall("song")]
            self.assertEqual(
                nested_paths,
                ["..\\..\\FILE LAGU\\Artist A - Track One.mp3", "..\\..\\FILE LAGU\\Artist B - Track Two.wav"],
            )
            for np_str in nested_paths:
                self.assertNotIn("/", np_str)
                self.assertTrue((nested_out / np_str).resolve().is_file())

            nested_m3u = nested_out / "m3u8" / "Peak Hour Club.m3u8"
            nested_m3u_lines = nested_m3u.read_text(encoding="utf-8").splitlines()[1:]
            self.assertEqual(
                nested_m3u_lines,
                ["..\\..\\..\\FILE LAGU\\Artist A - Track One.mp3", "..\\..\\..\\FILE LAGU\\Artist B - Track Two.wav"],
            )
            for nm in nested_m3u_lines:
                self.assertNotIn("/", nm)
                self.assertTrue((nested_m3u.parent / nm).resolve().is_file())

            # Uji CLI stems-status dan export-vdj (dry-run)
            rc1 = cli_main(["--root", str(root), "stems-status"])
            rc2 = cli_main(["--root", str(root), "export-vdj"])
            self.assertEqual(rc1, 0)
            self.assertEqual(rc2, 0)


if __name__ == "__main__":
    unittest.main()
