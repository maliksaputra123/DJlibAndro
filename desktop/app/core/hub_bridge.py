"""Bridge from DJ Crate to DJ Hub (P7 dashboard, A1 control center).

Imports `libcore_py` from the monorepo `hub/` folder (dev) or from the bundle (frozen).
Read-only, except actions the user presses explicitly: start a background service,
export crates for VirtualDJ (writes only to `_CRATES`, one-way), and open a folder.
Paths are always derived here, never taken from the web page.
"""

import json
import os
import subprocess
import sys
from pathlib import Path
from typing import Any, Callable, Dict, Optional

DEFAULT_LIBRARY_ROOT = r"E:\MAIN\LIBRARY DJ"
DEFAULT_BACKUP_DIR = r"C:\backup\audio"
DEFAULT_REPORT_DIR = r"C:\backup\laporan-mingguan"

# Folders the "Open" buttons may show, relative to the library root.
PLACES = {
    "library": "",
    "drop": "_MASUK/manual",
    "new": "FILE LAGU/_BARU",
    "crates": "_CRATES",
    "quarantine": "_KARANTINA",
}


def _ensure_hub_on_path() -> None:
    here = Path(__file__).resolve()
    hub_dir = here.parents[3] / "hub"  # desktop/app/core -> repo/hub
    if hub_dir.is_dir() and str(hub_dir) not in sys.path:
        sys.path.insert(0, str(hub_dir))


def default_prefs_path() -> Path:
    appdata = os.environ.get("APPDATA") or os.path.expanduser("~")
    return Path(appdata) / "djcrate" / "settings.json"


def load_prefs(path: Optional[Path] = None) -> Dict[str, Any]:
    p = path or default_prefs_path()
    try:
        data = json.loads(p.read_text(encoding="utf-8"))
        return data if isinstance(data, dict) else {}
    except (OSError, ValueError):
        return {}


def save_prefs(prefs: Dict[str, Any], path: Optional[Path] = None) -> None:
    p = path or default_prefs_path()
    p.parent.mkdir(parents=True, exist_ok=True)
    tmp = p.with_suffix(".tmp")
    tmp.write_text(json.dumps(prefs, indent=2), encoding="utf-8")
    os.replace(tmp, p)


def is_library(path: Optional[str]) -> bool:
    return bool(path) and (Path(path) / ".djlib" / "library.json").is_file()


def find_library_root(preferred: Optional[str] = None) -> Optional[Path]:
    _ensure_hub_on_path()
    from libcore_py.marker import scan_drives_for_library

    for cand in (preferred, load_prefs().get("library_root"), os.environ.get("DJLIB_ROOT"), DEFAULT_LIBRARY_ROOT):
        if is_library(cand):
            return Path(cand)
    found = scan_drives_for_library()
    return found[0] if found else None


def weekly_script_path() -> Optional[Path]:
    here = Path(__file__).resolve()
    candidates = [here.parents[3] / "hub" / "scripts" / "cek-mingguan.ps1"]
    if getattr(sys, "frozen", False):
        candidates.insert(0, Path(sys.executable).parent / "scripts" / "cek-mingguan.ps1")
    for c in candidates:
        if c.is_file():
            return c
    return None


def _default_open(path: str) -> None:
    os.startfile(path)  # type: ignore[attr-defined]  # Windows only


def _default_launch(cmd: list) -> None:
    subprocess.Popen(cmd, creationflags=getattr(subprocess, "CREATE_NEW_CONSOLE", 0))


class HubBridge:
    def __init__(
        self,
        root_finder: Callable[[], Optional[Path]] = find_library_root,
        builder: Optional[Callable[..., Dict[str, Any]]] = None,
        doctor: Optional[Callable[..., Dict[str, Any]]] = None,
        opener: Callable[[str], None] = _default_open,
        launcher: Callable[[list], None] = _default_launch,
        prefs_path: Optional[Path] = None,
    ) -> None:
        self._root_finder = root_finder
        self._builder = builder
        self._doctor = doctor
        self._opener = opener
        self._launcher = launcher
        self._prefs_path = prefs_path
        self._root: Optional[Path] = None

    # ---------------------------------------------------------------- helpers
    def _resolve_root(self) -> Optional[Path]:
        if self._root is None or not is_library(str(self._root)):
            self._root = self._root_finder()
        return self._root

    def _build(self, root: Path) -> Dict[str, Any]:
        builder = self._builder
        if builder is None:
            _ensure_hub_on_path()
            from libcore_py.dashboard import build_dashboard

            builder = build_dashboard
        return builder(root)

    # ---------------------------------------------------------------- read
    def dashboard(self) -> Dict[str, Any]:
        try:
            root = self._resolve_root()
            if root is None:
                return {"success": False, "error": "Library drive not found. Plug in the library HDD and try again."}
            return {"success": True, "data": self._build(root)}
        except Exception:
            return {"success": False, "error": "Could not read the library status. Try again in a moment."}

    def overview(self) -> Dict[str, Any]:
        """Dashboard + setup check in one call. Works without a library (setup check explains why)."""
        try:
            root = self._resolve_root()
            dash = self._build(root) if root is not None else None
            doctor = self._doctor
            if doctor is None:
                _ensure_hub_on_path()
                from libcore_py.doctor import run_doctor

                doctor = run_doctor
            doc = doctor(root, dashboard=dash) if root is not None else doctor(None)
            out: Dict[str, Any] = {"success": dash is not None, "doctor": doc}
            if dash is not None:
                out["data"] = dash
            else:
                out["error"] = "Library drive not found. Plug in the library HDD, or choose the library folder."
            return out
        except Exception:
            return {"success": False, "error": "Could not read the library status. Try again in a moment."}

    def settings(self) -> Dict[str, Any]:
        root = self._resolve_root()
        prefs = load_prefs(self._prefs_path)
        return {
            "library_root": str(root) if root else "",
            "library_root_saved": prefs.get("library_root", ""),
            "backup_dir": DEFAULT_BACKUP_DIR,
            "report_dir": DEFAULT_REPORT_DIR,
            "weekly_script": bool(weekly_script_path()),
        }

    # ---------------------------------------------------------------- actions
    def set_library_root(self, path: Optional[str]) -> Dict[str, Any]:
        if not path or not isinstance(path, str) or "\x00" in path:
            return {"success": False, "error": "No folder chosen"}
        if not is_library(path):
            return {
                "success": False,
                "error": "This folder is not a DJ library (it has no .djlib folder). Choose the library's top folder.",
            }
        prefs = load_prefs(self._prefs_path)
        prefs["library_root"] = str(Path(path))
        save_prefs(prefs, self._prefs_path)
        self._root = Path(path)
        return {"success": True, "library_root": str(Path(path))}

    def start_service(self, name: str) -> Dict[str, Any]:
        try:
            _ensure_hub_on_path()
            from libcore_py.services import SERVICES, start_service

            if name not in SERVICES:
                return {"success": False, "error": "Unknown service"}
            res = start_service(name)
            if not res.get("ok"):
                return {"success": False, "error": res.get("error", "Could not start the service")}
            return {"success": True, "already_running": bool(res.get("already_running"))}
        except Exception:
            return {"success": False, "error": "Could not start the service"}

    def open_place(self, kind: str) -> Dict[str, Any]:
        if kind == "report":
            reports = sorted(Path(DEFAULT_REPORT_DIR).glob("*.json")) if Path(DEFAULT_REPORT_DIR).is_dir() else []
            if not reports:
                return {"success": False, "error": "No weekly report yet"}
            target = reports[-1]
        else:
            if kind not in PLACES:
                return {"success": False, "error": "Unknown folder"}
            root = self._resolve_root()
            if root is None:
                return {"success": False, "error": "Library drive not found"}
            target = root / Path(*PLACES[kind].split("/")) if PLACES[kind] else root
            if not target.exists():
                if kind == "drop":
                    target.mkdir(parents=True, exist_ok=True)
                else:
                    return {"success": False, "error": "That folder does not exist yet"}
        try:
            self._opener(str(target))
            return {"success": True}
        except Exception:
            return {"success": False, "error": "Could not open the folder"}

    def export_crates(self) -> Dict[str, Any]:
        try:
            root = self._resolve_root()
            if root is None:
                return {"success": False, "error": "Library drive not found"}
            _ensure_hub_on_path()
            from libcore_py.exporters.vdj import export_crates_vdj, export_prepare_stems_m3u

            crates = export_crates_vdj(root, "pc_utama", dry_run=False)
            stems = export_prepare_stems_m3u(root, "pc_utama", dry_run=False)
            count = int(crates.get("crates_exported", 0) or 0)
            return {
                "success": bool(crates.get("ok", True)),
                "crates": count,
                "stems_to_prepare": stems.get("tracks_to_prepare", 0),
            }
        except Exception:
            return {"success": False, "error": "Could not export crates"}

    def reveal_slskd_key(self) -> Dict[str, Any]:
        """Only on an explicit click: the user's own slskd key, to type into the phone once. Never logged."""
        try:
            _ensure_hub_on_path()
            from libcore_py.soulseek_worker import load_local_slskd_api_key

            key = load_local_slskd_api_key()
            if not key:
                return {"success": False, "error": "No slskd API key is set on this PC"}
            return {"success": True, "key": key}
        except Exception:
            return {"success": False, "error": "Could not read the slskd settings"}

    def find_duplicates(self) -> Dict[str, Any]:
        """Sound-based duplicate scan (fpcalc). Report only: nothing is moved or deleted."""
        try:
            root = self._resolve_root()
            if root is None:
                return {"success": False, "error": "Library drive not found"}
            _ensure_hub_on_path()
            from libcore_py.dupes import find_duplicates

            res = find_duplicates(root)
            if not res.get("ok"):
                return {"success": False, "error": "Audio fingerprint tool (fpcalc) not found in _TOOLS\\bin"}
            groups = []
            for g in res.get("groups", []):
                groups.append({
                    "similarity": g.get("similarity"),
                    "keep": g.get("keep_suggestion"),
                    "files": [
                        {"path": f["path"], "ext": f.get("ext", ""), "kbps": f.get("bitrate_kbps"),
                         "duration": f.get("duration"), "size": f.get("size")}
                        for f in g.get("files", [])
                    ],
                })
            return {"success": True, "scanned": res.get("scanned", 0), "groups": groups}
        except Exception:
            return {"success": False, "error": "Could not scan for duplicates"}

    def club_check(self, target: str = "cdj3000") -> Dict[str, Any]:
        """Club-ready check against CDJ limits. Read only. Crates when the Hub has them, else every song."""
        try:
            root = self._resolve_root()
            if root is None:
                return {"success": False, "error": "Library drive not found"}
            _ensure_hub_on_path()
            from libcore_py.club_check import TARGETS, club_check

            target = str(target) if str(target) in TARGETS else "cdj3000"
            res = club_check(root, target=target)
            if not any(c["tracks"] for c in res["crates"]):
                res = club_check(root, target=target, all_songs=True)
            problems = []
            for c in res["crates"]:
                for p in c["problems"]:
                    problems.append({"crate": c["name"], "path": p["path"],
                                     "issues": [i["text"] for i in p["issues"]],
                                     "bad": any(i["level"] == "bad" for i in p["issues"])})
            return {
                "success": True, "target": res["target_label"], "ready": res["ready"],
                "songs": sum(c["tracks"] for c in res["crates"]),
                "groups": [{"name": c["name"], "tracks": c["tracks"], "bad": c["bad"], "warn": c["warn"]} for c in res["crates"]],
                "problems": problems[:50], "more": max(0, len(problems) - 50),
            }
        except Exception:
            return {"success": False, "error": "Could not run the club check"}

    def djay_cues(self) -> Dict[str, Any]:
        """Put djay hot cues into the song files (Serato tag that VirtualDJ reads). Old Serato cues are kept."""
        try:
            root = self._resolve_root()
            if root is None:
                return {"success": False, "error": "Library drive not found"}
            _ensure_hub_on_path()
            from libcore_py.cue_bridge import sync_djay_cues

            res = sync_djay_cues(root, dry_run=False)
            return {
                "success": True, "written": res["written"], "up_to_date": res["up_to_date"],
                "kept": res["skip_foreign_cues"], "errors": res["errors"], "tracks": res["tracks"],
                "skipped_format": sum(1 for a in res["actions"] if a["action"] == "skip_format"),
            }
        except Exception:
            return {"success": False, "error": "Could not read the djay library"}

    def reveal_file(self, rel_path: str) -> Dict[str, Any]:
        """Show one library file in Explorer. Only paths inside the library are accepted."""
        root = self._resolve_root()
        if root is None:
            return {"success": False, "error": "Library drive not found"}
        try:
            target = (root / str(rel_path)).resolve()
            target.relative_to(root.resolve())
        except (ValueError, OSError):
            return {"success": False, "error": "File is outside the library"}
        if not target.is_file():
            return {"success": False, "error": "File not found"}
        try:
            self._launcher(["explorer.exe", "/select,", str(target)])
            return {"success": True}
        except Exception:
            return {"success": False, "error": "Could not open Explorer"}

    def run_weekly_check(self) -> Dict[str, Any]:
        script = weekly_script_path()
        if script is None:
            return {"success": False, "error": "Weekly check script not found"}
        root = self._resolve_root()
        cmd = ["powershell.exe", "-NoExit", "-ExecutionPolicy", "Bypass", "-File", str(script)]
        if root is not None:
            cmd += ["-Root", str(root)]
        try:
            self._launcher(cmd)
            return {"success": True}
        except Exception:
            return {"success": False, "error": "Could not start the weekly check"}
