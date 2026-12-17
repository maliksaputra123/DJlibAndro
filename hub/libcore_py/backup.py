"""AMD-008: Perintah hub backup-audio (robocopy /E, dilarang /MIR & /PURGE, + SHA-256)."""

import os
import subprocess
from pathlib import Path
from typing import Any

from .audio_hash import compute_file_sha256

# Folder akar yang TIDAK di-backup (spec S2): turunan/ekspor yang bisa dibuat ulang,
# file setengah jadi di _MASUK, database VirtualDJ, dan metadata Syncthing.
EXCLUDED_ROOT_DIRS = ("_STEMS", "_CRATES", "_MASUK", "VirtualDJ", ".stfolder", ".stversions")


def backup_audio(src_root: str | Path, dst_dir: str | Path) -> dict[str, Any]:
    """Salin tambah-saja (robocopy /E, TANPA /MIR dan TANPA /PURGE) + verifikasi SHA-256."""
    src = Path(src_root).resolve()
    dst = Path(dst_dir).resolve()
    if not src.is_dir():
        raise FileNotFoundError(f"Sumber backup tidak ditemukan: {src}")
    dst.mkdir(parents=True, exist_ok=True)

    cmd = ["robocopy", str(src), str(dst), "/E", "/R:2", "/W:2", "/NP", "/NFL", "/NDL",
           "/XD", *[str(src / d) for d in EXCLUDED_ROOT_DIRS]]
    # Guard keras: dilarang keras /MIR atau /PURGE
    assert "/MIR" not in cmd and "/PURGE" not in cmd
    rc = subprocess.run(cmd, capture_output=True, text=True)
    if rc.returncode > 7:
        raise RuntimeError(f"robocopy gagal dengan exit code {rc.returncode}: {rc.stdout[-300:]}")

    total = 0
    matched = 0
    mismatches: list[str] = []
    for cur, dirs, files in os.walk(src):
        if Path(cur) == src:
            dirs[:] = [d for d in dirs if d not in EXCLUDED_ROOT_DIRS]
        for fn in files:
            sp = Path(cur) / fn
            rel = sp.relative_to(src)
            dp = dst / rel
            total += 1
            if not dp.is_file():
                mismatches.append(f"MISSING:{rel.as_posix()}")
            elif compute_file_sha256(sp) == compute_file_sha256(dp):
                matched += 1
            else:
                mismatches.append(f"HASH_DIFF:{rel.as_posix()}")

    return {
        "robocopy_exit_code": rc.returncode,
        "total_files": total,
        "sha256_matched": matched,
        "mismatches": mismatches,
        "ok": len(mismatches) == 0 and matched == total,
    }
