"""Generate synthetic 120 BPM and 128 BPM test click tracks (2 minutes, downbeat accent).

Output directory: artifacts/testtracks/ (gitignored).
"""

from __future__ import annotations

from pathlib import Path
import numpy as np
import soundfile as sf


def make_click_track(bpm: float, duration_sec: float = 120.0, sr: int = 44100) -> np.ndarray:
    n_samples = int(duration_sec * sr)
    audio = np.zeros(n_samples, dtype=np.float32)

    beat_interval = 60.0 / bpm
    click_len = int(0.03 * sr)
    t_click = np.arange(click_len) / sr
    env = np.exp(-t_click * 90.0)

    downbeat_click = (0.8 * np.sin(2.0 * np.pi * 1200.0 * t_click) * env).astype(np.float32)
    normal_click = (0.5 * np.sin(2.0 * np.pi * 800.0 * t_click) * env).astype(np.float32)

    beat_idx = 0
    while True:
        pos = int(round(beat_idx * beat_interval * sr))
        if pos >= n_samples:
            break
        end = min(pos + click_len, n_samples)
        seg = downbeat_click if (beat_idx % 4 == 0) else normal_click
        audio[pos:end] += seg[: end - pos]
        beat_idx += 1

    # Add subtle low sine bed so Auto Cue ("skip silence") and audio meters register immediately
    t_all = np.arange(n_samples, dtype=np.float32) / sr
    bed = (0.04 * np.sin(2.0 * np.pi * 110.0 * t_all)).astype(np.float32)
    stereo = np.stack([audio + bed, audio + bed], axis=1)
    return np.clip(stereo, -0.98, 0.98)


def main() -> None:
    repo = Path(__file__).resolve().parent.parent
    out_dir = repo / "artifacts" / "testtracks"
    out_dir.mkdir(parents=True, exist_ok=True)

    for bpm in (120, 128):
        wav_path = out_dir / f"test_click_{bpm}bpm_2min.wav"
        data = make_click_track(float(bpm), duration_sec=120.0, sr=44100)
        sf.write(wav_path, data, 44100, subtype="PCM_16")
        print(f"Generated {wav_path} ({wav_path.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
