import os
import json
import logging
import threading
from datetime import datetime, timezone
from typing import Optional, List, Dict, Any

from app.core.crate_file import is_valid_crate_id

logger = logging.getLogger(__name__)

class CrateStore:
    """Manages local crate storage and opened tracks state."""

    def __init__(self, base_dir: Optional[str] = None):
        if base_dir:
            self.base_dir = os.path.abspath(base_dir)
        else:
            appdata = os.environ.get("APPDATA") or os.path.expanduser("~")
            self.base_dir = os.path.join(appdata, "djcrate")

        self.crates_dir = os.path.join(self.base_dir, "crates")
        self.state_file = os.path.join(self.base_dir, "state.json")
        self._state_lock = threading.RLock()

        os.makedirs(self.crates_dir, exist_ok=True)

    def _crate_path(self, crate_id: Any) -> Optional[str]:
        """Validates crate_id and ensures target path is strictly within crates_dir."""
        if not is_valid_crate_id(crate_id):
            return None
        cid = str(crate_id)
        crates_abs = os.path.abspath(self.crates_dir)
        target = os.path.abspath(os.path.join(crates_abs, f"{cid}.djcrate"))
        try:
            if os.path.commonpath([crates_abs, target]) != crates_abs or target == crates_abs:
                return None
        except Exception:
            return None
        return target

    def _load_state(self) -> Dict[str, Any]:
        """Loads state.json safely, returning empty state on corrupt or missing file."""
        with self._state_lock:
            if not os.path.exists(self.state_file):
                return {"opened": {}}

            try:
                with open(self.state_file, "r", encoding="utf-8") as f:
                    data = json.load(f)
                if not isinstance(data, dict):
                    return {"opened": {}}
                if "opened" not in data or not isinstance(data["opened"], dict):
                    data["opened"] = {}
                return data
            except Exception as e:
                logger.warning("Error reading state.json (%s), starting fresh", e)
                return {"opened": {}}

    def _save_state(self, state: Dict[str, Any]) -> None:
        """Atomically saves state.json using a temporary file and replace."""
        with self._state_lock:
            os.makedirs(os.path.dirname(self.state_file), exist_ok=True)
            tmp_file = self.state_file + ".tmp"
            try:
                with open(tmp_file, "w", encoding="utf-8") as f:
                    json.dump(state, f, indent=2, ensure_ascii=False)
                os.replace(tmp_file, self.state_file)
            except Exception as e:
                logger.error("Failed to write state.json: %s", e)
                if os.path.exists(tmp_file):
                    try:
                        os.remove(tmp_file)
                    except OSError:
                        pass
                raise

    def save_crate(self, crate_data: Dict[str, Any]) -> Dict[str, Any]:
        """Saves or overwrites a crate file atomically in the crates directory."""
        crate_info = crate_data.get("crate", {})
        raw_id = crate_info.get("id")
        if raw_id is None or raw_id == "":
            raise ValueError("Crate is missing an 'id'")
        dest_file = self._crate_path(raw_id)
        if not dest_file:
            raise ValueError(f"Invalid crate id: {raw_id}")

        tmp_file = dest_file + ".tmp"

        with open(tmp_file, "w", encoding="utf-8") as f:
            json.dump(crate_data, f, indent=2, ensure_ascii=False)
        os.replace(tmp_file, dest_file)

        return crate_data

    def list_crates(self) -> List[Dict[str, Any]]:
        """Lists all stored crates with summary metadata and opened progress."""
        if not os.path.exists(self.crates_dir):
            return []

        state = self._load_state()
        opened_root = state.get("opened", {})

        crates_summary = []
        for filename in os.listdir(self.crates_dir):
            if not filename.endswith(".djcrate"):
                continue
            file_path = os.path.join(self.crates_dir, filename)
            try:
                with open(file_path, "r", encoding="utf-8") as f:
                    crate_data = json.load(f)

                crate_info = crate_data.get("crate", {})
                crate_id = str(crate_info.get("id", filename[:-8]))
                crate_name = str(crate_info.get("name", "Untitled Crate"))
                tracks = crate_data.get("tracks", [])

                link_count = sum(1 for t in tracks if t.get("link") and t["link"].get("url"))
                crate_opened = opened_root.get(crate_id, {})
                opened_count = sum(1 for t in tracks if str(t.get("scTrackId")) in crate_opened)

                crates_summary.append({
                    "id": crate_id,
                    "name": crate_name,
                    "createdAt": crate_info.get("createdAt"),
                    "exportedAt": crate_info.get("exportedAt"),
                    "trackCount": len(tracks),
                    "linkCount": link_count,
                    "openedCount": opened_count,
                    "fileSize": os.path.getsize(file_path)
                })
            except Exception as e:
                logger.warning("Could not read crate file %s: %s", filename, e)

        # Sort by exportedAt or createdAt descending
        crates_summary.sort(
            key=lambda c: (c.get("exportedAt") or c.get("createdAt") or ""),
            reverse=True
        )
        return crates_summary

    def get_crate(self, crate_id: str) -> Optional[Dict[str, Any]]:
        """Reads a crate and augments its tracks with opened status."""
        file_path = self._crate_path(crate_id)
        if not file_path or not os.path.isfile(file_path):
            return None

        try:
            with open(file_path, "r", encoding="utf-8") as f:
                crate_data = json.load(f)
        except Exception as e:
            logger.error("Failed to read crate %s: %s", crate_id, e)
            return None

        state = self._load_state()
        opened_map = state.get("opened", {}).get(str(crate_id), {})

        # Augment tracks
        for track in crate_data.get("tracks", []):
            sc_id = str(track.get("scTrackId"))
            track["isOpened"] = sc_id in opened_map
            track["openedAt"] = opened_map.get(sc_id)

        return crate_data

    def delete_crate(self, crate_id: str) -> bool:
        """Deletes the crate file and removes its opened state."""
        file_path = self._crate_path(crate_id)
        if not file_path:
            return False

        deleted = False
        if os.path.isfile(file_path):
            try:
                os.remove(file_path)
                deleted = True
            except OSError as e:
                logger.error("Error removing crate file %s: %s", file_path, e)

        # Remove from state
        with self._state_lock:
            state = self._load_state()
            if str(crate_id) in state.get("opened", {}):
                del state["opened"][str(crate_id)]
                self._save_state(state)
                deleted = True

        return deleted

    def mark_opened(self, crate_id: str, sc_track_id: Any, timestamp: Optional[str] = None) -> None:
        """Marks a track within a crate as opened."""
        with self._state_lock:
            if not timestamp:
                timestamp = datetime.now(timezone.utc).isoformat()

            state = self._load_state()
            cid = str(crate_id)
            tid = str(sc_track_id)

            if cid not in state["opened"]:
                state["opened"][cid] = {}

            state["opened"][cid][tid] = timestamp
            self._save_state(state)
