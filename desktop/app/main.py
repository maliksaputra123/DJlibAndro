import os
import sys
import time
import json
import logging
import threading
import webbrowser
import subprocess
from typing import Optional, Dict, Any, List

import webview

from app import VERSION
from app.core.crate_file import parse_crate_file, CrateFileError, is_safe_http_url
from app.core.store import CrateStore
from app.core.opener import open_links

logger = logging.getLogger(__name__)

class Api:
    """JS-Python bridge API exposed to the frontend."""

    def __init__(
        self,
        store: Optional[CrateStore] = None,
        open_fn: Optional[Any] = None,
        sleep_fn: Optional[Any] = None
    ):
        self.store = store or CrateStore()
        self._open_fn = open_fn
        self._sleep_fn = sleep_fn
        self._window = None
        self._stop_requested = False
        self._is_opening = False
        self._opening_lock = threading.Lock()
        self._worker: Optional[threading.Thread] = None

    def get_version(self) -> str:
        """Returns the application version."""
        return VERSION

    def set_window(self, window):
        self._window = window

    def pick_file(self) -> Optional[str]:
        """Opens a native file picker dialog for .djcrate files."""
        if not self._window:
            return None
        file_types = ('DJ Crate files (*.djcrate)', 'All files (*.*)')
        try:
            result = self._window.create_file_dialog(
                webview.OPEN_DIALOG,
                allow_multiple=False,
                file_types=file_types
            )
            if result and len(result) > 0:
                return result[0]
        except Exception as e:
            logger.error("Error creating file dialog: %s", e)
        return None

    def import_file(self, file_path: str) -> Dict[str, Any]:
        """Parses and imports a .djcrate file from the given path."""
        try:
            if not file_path or not isinstance(file_path, str):
                return {"success": False, "error": "Invalid file path"}

            crate_data = parse_crate_file(file_path)
            self.store.save_crate(crate_data)
            return {
                "success": True,
                "crateId": crate_data["crate"]["id"]
            }
        except CrateFileError as e:
            return {"success": False, "error": str(e)}
        except Exception:
            logger.exception("Unexpected error importing crate")
            return {"success": False, "error": "Import failed: could not save the crate"}

    def import_content(self, content_str: str) -> Dict[str, Any]:
        """Parses and imports a .djcrate JSON string directly (e.g. from drag & drop)."""
        try:
            if not content_str or not isinstance(content_str, str):
                return {"success": False, "error": "Invalid content"}
            if len(content_str.encode('utf-8')) > 10 * 1024 * 1024:
                return {"success": False, "error": "Content exceeds 10 MB limit"}
            try:
                data = json.loads(content_str)
            except json.JSONDecodeError as e:
                return {"success": False, "error": f"Invalid JSON in crate file: {e}"}
            from app.core.crate_file import parse_crate_dict
            crate_data = parse_crate_dict(data)
            self.store.save_crate(crate_data)
            return {
                "success": True,
                "crateId": crate_data["crate"]["id"]
            }
        except CrateFileError as e:
            return {"success": False, "error": str(e)}
        except Exception:
            logger.exception("Unexpected error importing content")
            return {"success": False, "error": "Import failed: could not save the crate"}

    def list_crates(self) -> List[Dict[str, Any]]:
        """Lists all imported crates."""
        try:
            return self.store.list_crates()
        except Exception as e:
            logger.error("Error listing crates: %s", e)
            return []

    def get_crate(self, crate_id: str) -> Optional[Dict[str, Any]]:
        """Retrieves details of a single crate by ID."""
        try:
            return self.store.get_crate(crate_id)
        except Exception as e:
            logger.error("Error getting crate %s: %s", crate_id, e)
            return None

    def delete_crate(self, crate_id: str) -> Dict[str, Any]:
        """Deletes a crate by ID."""
        try:
            success = self.store.delete_crate(crate_id)
            return {"success": success}
        except Exception as e:
            logger.error("Error deleting crate %s: %s", crate_id, e)
            return {"success": False, "error": str(e)}

    def open_link(self, crate_id: str, sc_track_id: Any) -> Dict[str, Any]:
        """Opens a single track link in the default browser."""
        try:
            crate = self.store.get_crate(crate_id)
            if not crate:
                return {"success": False, "error": "Crate not found"}

            target_track = None
            for t in crate.get("tracks", []):
                if str(t.get("scTrackId")) == str(sc_track_id):
                    target_track = t
                    break

            if not target_track:
                return {"success": False, "error": "Track not found"}

            link = target_track.get("link")
            if not link or not isinstance(link, dict):
                return {"success": False, "error": "Track has no download link"}

            url = link.get("url")
            if not is_safe_http_url(url):
                return {"success": False, "error": "Invalid or unsafe URL"}

            opener = self._open_fn or webbrowser.open_new_tab
            opened_res = opener(url)
            if opened_res is False:
                return {"success": False, "error": "Could not open the browser"}

            self.store.mark_opened(crate_id, sc_track_id)
            return {"success": True, "trackId": sc_track_id}
        except Exception as e:
            logger.error("Error opening link for track %s: %s", sc_track_id, e)
            return {"success": False, "error": str(e)}

    def open_all(self, crate_id: str) -> Dict[str, Any]:
        """Starts background worker to open all un-opened links sequentially."""
        with self._opening_lock:
            if self._is_opening:
                return {"started": False, "error": "Batch open is already in progress"}

            crate = self.store.get_crate(crate_id)
            if not crate:
                return {"started": False, "error": "Crate not found"}

            unopened_items = []
            for track in crate.get("tracks", []):
                sc_id = track.get("scTrackId")
                link = track.get("link")
                is_opened = track.get("isOpened", False)
                if not is_opened and link and isinstance(link, dict):
                    url = link.get("url")
                    if is_safe_http_url(url):
                        unopened_items.append({
                            "id": sc_id,
                            "url": url
                        })

            if not unopened_items:
                return {"started": False, "count": 0, "message": "No unopened links to process"}

            self._stop_requested = False
            self._is_opening = True

            self._worker = threading.Thread(
                target=self._run_open_all,
                args=(crate_id, unopened_items),
                daemon=True
            )
            self._worker.start()

            return {"started": True, "count": len(unopened_items)}

    def _run_open_all(self, crate_id: str, items: List[Dict[str, Any]]) -> None:
        """Sequential link opening worker thread."""
        total_count = len(items)

        def on_progress(opened_count, total, current_item):
            track_id = str(current_item["id"])
            self.store.mark_opened(crate_id, track_id)
            if self._window:
                js = (
                    f"if (window.onLinkOpened) window.onLinkOpened("
                    f"{json.dumps(crate_id)}, {json.dumps(track_id)}, {opened_count}, {total_count});"
                )
                try:
                    self._window.evaluate_js(js)
                except Exception as e:
                    logger.debug("Failed evaluate_js on onLinkOpened: %s", e)

        stopped = False
        remaining_count = 0
        failed_count = 0
        try:
            res = open_links(
                items=items,
                open_fn=self._open_fn or webbrowser.open_new_tab,
                sleep_fn=self._sleep_fn or time.sleep,
                on_progress=on_progress,
                should_stop=lambda: self._stop_requested,
                delay=0.3
            )
            stopped = res["stopped"]
            remaining_count = len(res["remaining"])
            failed_count = len(res["failed"])
        except Exception as e:
            logger.exception("Error in open_all worker thread")
            stopped = True
            remaining_count = 0
            failed_count = 0
        finally:
            with self._opening_lock:
                self._is_opening = False
            if self._window:
                stopped_str = "true" if stopped else "false"
                js = (
                    f"if (window.onOpenAllFinished) window.onOpenAllFinished("
                    f"{json.dumps(crate_id)}, {stopped_str}, {remaining_count}, {failed_count});"
                )
                try:
                    self._window.evaluate_js(js)
                except Exception as e:
                    logger.debug("Failed evaluate_js on onOpenAllFinished: %s", e)

    def stop_open(self) -> Dict[str, Any]:
        """Signals the background open worker to stop."""
        self._stop_requested = True
        return {"stopped": True}

    def copy_text(self, text: str) -> Dict[str, Any]:
        """Copies text to the system clipboard using Windows clip."""
        try:
            if not isinstance(text, str):
                text = str(text)
            # CREATE_NO_WINDOW flag: 0x08000000
            subprocess.run(
                ["clip"],
                input=text.encode("utf-16le"),
                check=True,
                creationflags=0x08000000
            )
            return {"success": True}
        except Exception as e:
            logger.error("Failed to copy to clipboard: %s", e)
            return {"success": False, "error": str(e)}

def get_web_dir() -> str:
    """Returns absolute path to the web assets directory, handling PyInstaller frozen mode."""
    if getattr(sys, 'frozen', False):
        meipass = getattr(sys, '_MEIPASS', None)
        if meipass and os.path.exists(os.path.join(meipass, 'web')):
            return os.path.join(meipass, 'web')
        exe_dir = os.path.dirname(sys.executable)
        if os.path.exists(os.path.join(exe_dir, 'web')):
            return os.path.join(exe_dir, 'web')

    base_dir = os.path.dirname(os.path.abspath(__file__))
    return os.path.abspath(os.path.join(base_dir, '..', 'web'))

def create_app(store: Optional[CrateStore] = None):
    """Creates the pywebview window and configures the API bridge."""
    web_dir = get_web_dir()
    index_path = os.path.abspath(os.path.join(web_dir, 'index.html'))

    api = Api(store=store)
    window = webview.create_window(
        title='DJ Crate',
        url=f'file:///{index_path.replace(os.sep, "/")}',
        js_api=api,
        width=1080,
        height=720,
        min_size=(800, 500),
        background_color='#000000'
    )
    api.set_window(window)
    return window, api

def main():
    window, api = create_app()
    webview.start(gui='edgechromium', debug=False)

if __name__ == '__main__':
    main()
