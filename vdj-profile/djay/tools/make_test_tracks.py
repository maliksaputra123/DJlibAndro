"""Generate deterministic 2-minute WAV click test tracks (120 BPM & 128 BPM) with downbeat accents."""
import os
import numpy as np
import soundfile as sf

REPO = r"C:\08_VIBECODE_PROJECT\rekorbox to virtual dj"
OUT_DIR = os.path.join(REPO, "artifacts", "testtracks")


def make_click_track(bpm: float, duration_sec: float = 120.0, sr: int = 44100) -> np.ndarray:
    n_samples = int(duration_sec * sr)
    audio = np.zeros((n_samples, 2), dtype=np.float32)
    beat_sec = 60.0 / bpm
    click_len = int(0.03 * sr)
    t = np.arange(click_len) / sr
    env = np.exp(-t * 80.0)
    downbeat = (0.6 * np.sin(2 * np.pi * 1000.0 * t) * env).astype(np.float32)
    upbeat = (0.35 * np.sin(2 * np.pi * 660.0 * t) * env).astype(np.float32)

    beat_idx = 0
    while True:
        pos = int(round(beat_idx * beat_sec * sr))
        if pos + click_len >= n_samples:
            break
        click = downbeat if (beat_idx % 4 == 0) else upbeat
        audio[pos:pos + click_len, 0] += click
        audio[pos:pos + click_len, 1] += click
        beat_idx += 1
    return audio


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    for bpm in (120, 128):
        path = os.path.join(OUT_DIR, f"djay_test_{bpm}bpm_2min.wav")
        data = make_click_track(float(bpm))
        sf.write(path, data, 44100, subtype="PCM_16")
        print(f"Generated {path} ({os.path.getsize(path)} bytes)")


if __name__ == "__main__":
    main()
