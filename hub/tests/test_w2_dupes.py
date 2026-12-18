"""Gelombang 2: deteksi lagu dobel lewat sidik audio (hanya laporan)."""
import random
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from libcore_py import dupes


def _fp(seed, n=600):
    rnd = random.Random(seed)
    return [rnd.getrandbits(32) for _ in range(n)]


def _noisy(fp, flips, seed=1):
    rnd = random.Random(seed)
    out = []
    for v in fp:
        for _ in range(flips):
            v ^= 1 << rnd.randrange(32)
        out.append(v)
    return out


class SimilarityTest(unittest.TestCase):
    def test_identical_is_one(self):
        a = _fp(1)
        self.assertEqual(dupes.similarity(a, list(a)), 1.0)

    def test_unrelated_is_about_half(self):
        s = dupes.similarity(_fp(1), _fp(2))
        self.assertLess(s, 0.7)

    def test_shifted_and_noisy_still_matches(self):
        a = _fp(3)
        b = _noisy(a[5:], flips=2)   # geser 5 frame + 2 bit beda per frame (~94 %)
        self.assertGreater(dupes.similarity(a, b), 0.9)

    def test_empty(self):
        self.assertEqual(dupes.similarity([], [1, 2]), 0.0)


class FindDuplicatesTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
        base = _fp(10)
        self.fps = {
            "Song A.wav": {"duration": 200.0, "fp": base},
            "Song A (copy).mp3": {"duration": 200.4, "fp": _noisy(base[2:], 2)},
            "Song B.mp3": {"duration": 201.0, "fp": _fp(11)},
            "Long Edit.mp3": {"duration": 260.0, "fp": base},  # durasi jauh beda: bukan dobel
        }
        sizes = {"Song A.wav": 35_000_000, "Song A (copy).mp3": 8_000_000, "Song B.mp3": 8_000_000, "Long Edit.mp3": 9_000_000}
        self.files = []
        for name, size in sizes.items():
            p = self.root / name
            p.write_bytes(b"\0" * 16)
            self.files.append(p)
        self.sizes = sizes

    def tearDown(self):
        self.tmp.cleanup()

    def _run(self):
        def fake_fp(path, fpcalc, length=dupes.FP_LENGTH):
            return self.fps[Path(path).name]

        real_stat = Path.stat

        def fake_stat(p, *a, **k):
            st = real_stat(p, *a, **k)
            if p.name in self.sizes:
                return mock.Mock(st_size=self.sizes[p.name], st_mtime=st.st_mtime)
            return st

        with mock.patch.object(dupes, "raw_fingerprint", side_effect=fake_fp) as m, \
                mock.patch.object(Path, "stat", fake_stat):
            res = dupes.find_duplicates(self.root, fpcalc="fpcalc", files=self.files,
                                        cache_path=self.root / "cache.json", workers=1)
        return res, m

    def test_groups_same_song_and_suggests_lossless(self):
        res, _ = self._run()
        self.assertTrue(res["ok"])
        self.assertEqual(len(res["groups"]), 1)
        g = res["groups"][0]
        self.assertEqual(sorted(f["path"] for f in g["files"]), ["Song A (copy).mp3", "Song A.wav"])
        self.assertEqual(g["keep_suggestion"], "Song A.wav")

    def test_never_touches_files_and_uses_cache(self):
        res, m = self._run()
        self.assertEqual(m.call_count, 4)
        for p in self.files:
            self.assertTrue(p.exists())
        res2, m2 = self._run()
        self.assertEqual(m2.call_count, 0)
        self.assertEqual(res2["fingerprinted_now"], 0)
        self.assertEqual(len(res2["groups"]), 1)

    def test_missing_fpcalc(self):
        with mock.patch.object(dupes, "find_fpcalc", return_value=None):
            res = dupes.find_duplicates(self.root, files=self.files, cache_path=self.root / "c.json")
        self.assertFalse(res["ok"])


if __name__ == "__main__":
    unittest.main()
