import os
import json
import logging
import tempfile
import threading
from datetime import datetime, timezone
from typing import Optional, List, Dict, Any

from app.core.crate_file import (
    MAX_FILE_SIZE_BYTES,
    is_valid_crate_id,
    strip_control_chars,
)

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

    def _atomic_write_json(self, target_path: str, payload: Dict[str, Any]) -> None:
        """Atomically writes JSON using a unique temp file and os.replace."""
        parent_dir = os.path.dirname(target_path)
        os.makedirs(parent_dir, exist_ok=True)
        tmp_path: Optional[str] = None
        try:
            with tempfile.NamedTemporaryFile(
                mode="w",
                encoding="utf-8",
                dir=parent_dir,
                prefix=os.path.basename(target_path) + ".",
                suffix=".tmp",
                delete=False,
            ) as tmp_f:
                tmp_path = tmp_f.name
                json.dump(payload, tmp_f, indent=2, ensure_ascii=False)
                tmp_f.flush()
            os.replace(tmp_path, target_path)
            tmp_path = None
        finally:
            if tmp_path and os.path.exists(tmp_path):
                try:
                    os.remove(tmp_path)
                except OSError:
                    pass

    def _load_state(self) -> Dict[str, Any]:
        """Loads state.json safely, returning empty/sanitized state on corrupt or missing file."""
        with self._state_lock:
            if not os.path.isfile(self.state_file):
                return {"opened": {}}

            try:
                with open(self.state_file, "r", encoding="utf-8") as f:
                    data = json.load(f)
                if not isinstance(data, dict):
                    return {"opened": {}}
                raw_opened = data.get("opened")
                if not isinstance(raw_opened, dict):
                    return {"opened": {}}
                # Validate each nested crate opened-map entry is a dict
                clean_opened: Dict[str, Dict[str, Any]] = {}
                for cid, entries in raw_opened.items():
                    if is_valid_crate_id(cid) and isinstance(entries, dict):
                        clean_opened[str(cid)] = dict(entries)
                data["opened"] = clean_opened
                return data
            except Exception as e:
                logger.warning("Error reading state.json (%s), starting fresh", e)
                return {"opened": {}}

    def _save_state(self, state: Dict[str, Any]) -> None:
        """Atomically saves state.json using a unique temporary file and replace."""
        with self._state_lock:
            try:
                self._atomic_write_json(self.state_file, state)
            except Exception as e:
                logger.error("Failed to write state.json: %s", e)
                raise

    def save_crate(self, crate_data: Dict[str, Any]) -> Dict[str, Any]:
        """Saves or overwrites a crate file atomically in the crates directory."""
        if not isinstance(crate_data, dict):
            raise ValueError("Crate payload must be an object")
        crate_info = crate_data.get("crate")
        if not isinstance(crate_info, dict):
            raise ValueError("Crate is missing 'crate' metadata")
        raw_id = crate_info.get("id")
        if raw_id is None or raw_id == "":
            raise ValueError("Crate is missing an 'id'")
        dest_file = self._crate_path(raw_id)
        if not dest_file:
            raise ValueError(f"Invalid crate id: {raw_id}")

        with self._state_lock:
            self._atomic_write_json(dest_file, crate_data)

        return crate_data

    def rename_crate(self, crate_id: Any, new_name: str) -> bool:
        """Safely renames an existing crate after strict crate_id path validation."""
        file_path = self._crate_path(crate_id)
        if not file_path or not isinstance(new_name, str):
            return False
        cleaned_name = strip_control_chars(new_name).strip()
        if not cleaned_name:
            return False

        with self._state_lock:
            if not os.path.isfile(file_path) or os.path.islink(file_path):
                return False
            try:
                with open(file_path, "r", encoding="utf-8") as f:
                    crate_data = json.load(f)
                if not isinstance(crate_data, dict) or not isinstance(crate_data.get("crate"), dict):
                    return False
                crate_data["crate"]["name"] = cleaned_name
                self._atomic_write_json(file_path, crate_data)
                return True
            except Exception as e:
                logger.warning("Failed to rename crate %s: %s", crate_id, e)
                return False

    def list_crates(self) -> List[Dict[str, Any]]:
        """Lists all stored crates with summary metadata and opened progress."""
        with self._state_lock:
            if not os.path.isdir(self.crates_dir):
                return []

            state = self._load_state()
            opened_root = state.get("opened", {})

            crates_summary = []
            for filename in os.listdir(self.crates_dir):
                if not filename.endswith(".djcrate"):
                    continue
                expected_id = filename[:-8]
                if not is_valid_crate_id(expected_id):
                    continue
                file_path = self._crate_path(expected_id)
                if not file_path or os.path.islink(file_path) or not os.path.isfile(file_path):
                    continue
                try:
                    file_size = os.path.getsize(file_path)
                    if file_size > MAX_FILE_SIZE_BYTES:
                        logger.warning("Skipping oversized crate file %s", filename)
                        continue
                    with open(file_path, "r", encoding="utf-8") as f:
                        crate_data = json.load(f)
                    if not isinstance(crate_data, dict):
                        continue

                    crate_info = crate_data.get("crate")
                    if not isinstance(crate_info, dict):
                        continue
                    raw_id = crate_info.get("id")
                    crate_id = str(raw_id) if raw_id is not None else ""
                    if not is_valid_crate_id(crate_id) or crate_id != expected_id:
                        logger.warning("Skipping crate file with invalid/mismatched id %s", filename)
                        continue

                    raw_name = crate_info.get("name", "Untitled Crate")
                    crate_name = strip_control_chars(str(raw_name)) or "Untitled Crate"
                    tracks = crate_data.get("tracks")
                    if not isinstance(tracks, list):
                        continue

                    link_count = sum(
                        1 for t in tracks
                        if isinstance(t, dict) and isinstance(t.get("link"), dict) and t["link"].get("url")
                    )
                    crate_opened = opened_root.get(crate_id, {})
                    if not isinstance(crate_opened, dict):
                        crate_opened = {}
                    opened_count = sum(
                        1 for t in tracks
                        if isinstance(t, dict) and str(t.get("scTrackId")) in crate_opened
                    )

                    crates_summary.append({
                        "id": crate_id,
                        "name": crate_name,
                        "createdAt": crate_info.get("createdAt"),
                        "exportedAt": crate_info.get("exportedAt"),
                        "trackCount": len(tracks),
                        "linkCount": link_count,
                        "openedCount": opened_count,
                        "fileSize": file_size
                    })
                except Exception as e:
                    logger.warning("Could not read crate file %s: %s", filename, e)

            crates_summary.sort(
                key=lambda c: (c.get("exportedAt") or c.get("createdAt") or ""),
                reverse=True
            )
            return crates_summary

    def get_crate(self, crate_id: str) -> Optional[Dict[str, Any]]:
        """Reads a crate and augments its tracks with opened status."""
        file_path = self._crate_path(crate_id)
        if not file_path or os.path.islink(file_path) or not os.path.isfile(file_path):
            return None

        with self._state_lock:
            try:
                with open(file_path, "r", encoding="utf-8") as f:
                    crate_data = json.load(f)
                if not isinstance(crate_data, dict):
                    return None
            except Exception as e:
                logger.error("Failed to read crate %s: %s", crate_id, e)
                return None

            state = self._load_state()
            opened_map = state.get("opened", {}).get(str(crate_id), {})
            if not isinstance(opened_map, dict):
                opened_map = {}

            for track in crate_data.get("tracks", []):
                if isinstance(track, dict):
                    sc_id = str(track.get("scTrackId"))
                    track["isOpened"] = sc_id in opened_map
                    track["openedAt"] = opened_map.get(sc_id)

            return crate_data

    def delete_crate(self, crate_id: str) -> bool:
        """Deletes the crate file and removes its opened state."""
        file_path = self._crate_path(crate_id)
        if not file_path:
            return False

        with self._state_lock:
            deleted = False
            if os.path.isfile(file_path):
                try:
                    os.remove(file_path)
                    deleted = True
                except OSError as e:
                    logger.error("Error removing crate file %s: %s", file_path, e)

            state = self._load_state()
            if str(crate_id) in state.get("opened", {}):
                del state["opened"][str(crate_id)]
                self._save_state(state)
                deleted = True

            return deleted

    def mark_opened(self, crate_id: str, sc_track_id: Any, timestamp: Optional[str] = None) -> None:
        """Marks a track within a crate as opened."""
        if not self._crate_path(crate_id):
            return
        with self._state_lock:
            if not timestamp:
                timestamp = datetime.now(timezone.utc).isoformat()

            state = self._load_state()
            cid = str(crate_id)
            tid = str(sc_track_id)

            if cid not in state["opened"] or not isinstance(state["opened"][cid], dict):
                state["opened"][cid] = {}

            state["opened"][cid][tid] = timestamp
            self._save_state(state)
