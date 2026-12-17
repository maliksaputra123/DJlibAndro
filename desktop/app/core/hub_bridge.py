"""Read-only bridge from DJ Crate to the DJ Hub dashboard (P7, F8).

Imports `libcore_py` from the monorepo `hub/` folder (dev) or from the bundle (frozen).
Nothing here writes to the library.
"""

import os
import sys
from pathlib import Path
from typing import Any, Callable, Dict, Optional

DEFAULT_LIBRARY_ROOT = r"E:\MAIN\LIBRARY DJ"


def _ensure_hub_on_path() -> None:
    here = Path(__file__).resolve()
    hub_dir = here.parents[3] / "hub"  # desktop/app/core -> repo/hub
    if hub_dir.is_dir() and str(hub_dir) not in sys.path:
        sys.path.insert(0, str(hub_dir))


def find_library_root(preferred: Optional[str] = None) -> Optional[Path]:
    _ensure_hub_on_path()
    from libcore_py.marker import scan_drives_for_library

    for cand in (preferred, os.environ.get("DJLIB_ROOT"), DEFAULT_LIBRARY_ROOT):
        if cand and (Path(cand) / ".djlib" / "library.json").is_file():
            return Path(cand)
    found = scan_drives_for_library()
    return found[0] if found else None


class HubBridge:
    def __init__(
        self,
        root_finder: Callable[[], Optional[Path]] = find_library_root,
        builder: Optional[Callable[..., Dict[str, Any]]] = None,
    ) -> None:
        self._root_finder = root_finder
        self._builder = builder
        self._root: Optional[Path] = None

    def dashboard(self) -> Dict[str, Any]:
        try:
            if self._root is None or not (self._root / ".djlib" / "library.json").is_file():
                self._root = self._root_finder()
            if self._root is None:
                return {"success": False, "error": "Library drive not found. Plug in the library HDD and try again."}
            builder = self._builder
            if builder is None:
                _ensure_hub_on_path()
                from libcore_py.dashboard import build_dashboard

                builder = build_dashboard
            return {"success": True, "data": builder(self._root)}
        except Exception:
            return {"success": False, "error": "Could not read the library status. Try again in a moment."}
