"""AMD-007 & AMD-008: Konfigurasi cakupan katalog (_HUB/config/scope.json)."""

import json
from dataclasses import dataclass
from pathlib import Path

DEFAULT_INCLUDE = ["FILE LAGU", "HIPHOP SERATO"]
DEFAULT_EXCLUDE = [
    "Sampler",
    "Recording",
    "ARTWORK",
    "FILE BACKUP LIBRARY",
    "test bajakan terbaik",
]
DEFAULT_PLACE_DIR = "FILE LAGU/_BARU"


@dataclass(frozen=True)
class ScopeConfig:
    include: tuple[str, ...]
    exclude: tuple[str, ...]
    place_dir: str

    def is_in_scope(self, rel_path: str) -> bool:
        """Cek apakah path relatif (pemisah '/') termasuk dalam cakupan katalog."""
        norm = rel_path.replace("\\", "/").lstrip("/")
        if not norm:
            return False
        top = norm.split("/", 1)[0]
        if top.startswith("_") or top.startswith("."):
            return False
        top_low = top.lower()
        if any(top_low == ex.lower() for ex in self.exclude):
            return False
        return any(top_low == inc.lower() for inc in self.include)


def load_scope(root: str | Path) -> ScopeConfig:
    scope_file = Path(root) / "_HUB" / "config" / "scope.json"
    if not scope_file.is_file():
        return ScopeConfig(
            include=tuple(DEFAULT_INCLUDE),
            exclude=tuple(DEFAULT_EXCLUDE),
            place_dir=DEFAULT_PLACE_DIR,
        )
    data = json.loads(scope_file.read_text(encoding="utf-8"))
    return ScopeConfig(
        include=tuple(data.get("include", DEFAULT_INCLUDE)),
        exclude=tuple(data.get("exclude", DEFAULT_EXCLUDE)),
        place_dir=str(data.get("place_dir", DEFAULT_PLACE_DIR)).replace("\\", "/").strip("/"),
    )


def write_default_scope(root: str | Path) -> Path:
    cfg_dir = Path(root) / "_HUB" / "config"
    cfg_dir.mkdir(parents=True, exist_ok=True)
    scope_file = cfg_dir / "scope.json"
    payload = {
        "schema": 1,
        "include": DEFAULT_INCLUDE,
        "exclude": DEFAULT_EXCLUDE,
        "place_dir": DEFAULT_PLACE_DIR,
    }
    tmp = scope_file.with_suffix(".json.tmp")
    tmp.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")
    tmp.replace(scope_file)
    return scope_file
