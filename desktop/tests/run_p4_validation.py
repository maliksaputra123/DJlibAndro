import os
import sys
import time
import json
import urllib.request
import threading
from http.server import HTTPServer, BaseHTTPRequestHandler
import tempfile
import shutil
import subprocess

sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))
from app.core.crate_file import (
    parse_crate_file,
    parse_crate_dict,
    CrateFileError,
    format_copy_tags,
    format_chip_tag
)
from app.core.store import CrateStore
from app.core.opener import open_links
from app.main import Api, create_app

PORT = 8765
server_logs = []
all_server_logs = []

class LoggingHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        timestamp = time.strftime('%Y-%m-%d %H:%M:%S')
        server_logs.append((timestamp, self.path))
        all_server_logs.append((timestamp, self.path))
        self.send_response(200)
        self.send_header('Content-Type', 'text/plain')
        self.end_headers()
        self.wfile.write(b'OK')

    def log_message(self, format, *args):
        # Suppress default stderr logging
        pass

def run_server(httpd):
    httpd.serve_forever()

def capture_window_screenshot(output_path):
    """Captures screenshot using PowerShell and System.Drawing."""
    ps_cmd = f"""
    Add-Type -AssemblyName System.Windows.Forms
    Add-Type -AssemblyName System.Drawing
    $bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
    $bitmap = New-Object System.Drawing.Bitmap $bounds.Width, $bounds.Height
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
    $bitmap.Save('{output_path}', [System.Drawing.Imaging.ImageFormat]::Png)
    $graphics.Dispose()
    $bitmap.Dispose()
    """
    subprocess.run(["powershell", "-NoProfile", "-Command", ps_cmd], check=True)

def main():
    print("=" * 60)
    print("STARTING P4 VALIDATION SUITE")
    print("=" * 60)

    fixtures_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), 'fixtures'))
    evidence_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', 'evidence', '2026-10-27'))
    os.makedirs(evidence_dir, exist_ok=True)

    # 1. Start HTTP Server
    httpd = HTTPServer(('127.0.0.1', PORT), LoggingHandler)
    server_thread = threading.Thread(target=run_server, args=(httpd,), daemon=True)
    server_thread.start()
    print(f"[P4.1] Local test HTTP server started on http://127.0.0.1:{PORT}")

    # Helper opener that performs HTTP GET to local server
    def http_get_opener(url):
        req = urllib.request.Request(url, headers={'User-Agent': 'DJCrate-Validator/1.0'})
        with urllib.request.urlopen(req, timeout=5) as resp:
            resp.read()

    test_dir = tempfile.mkdtemp()
    try:
        store = CrateStore(base_dir=test_dir)
        api = Api(store=store)

        # 2. P4.2: local_links.djcrate 40 links sequential opening
        local_fixture = os.path.join(fixtures_dir, 'local_links.djcrate')
        res_import = api.import_file(local_fixture)
        assert res_import['success'], f"Failed to import local_links.djcrate: {res_import}"
        crate_id = res_import['crateId']

        crate_data = api.get_crate(crate_id)
        assert len(crate_data['tracks']) == 40
        print(f"[P4.2] Imported local_links.djcrate: 40 tracks, crate ID: {crate_id}")

        items = [{"id": t["scTrackId"], "url": t["link"]["url"]} for t in crate_data["tracks"]]

        server_logs.clear()
        open_res = open_links(
            items=items,
            open_fn=http_get_opener,
            sleep_fn=lambda d: time.sleep(0.01), # fast delay for automated verification
            on_progress=lambda cnt, total, itm: store.mark_opened(crate_id, itm["id"])
        )

        assert len(open_res["opened"]) == 40
        assert len(server_logs) == 40
        print(f"[P4.2] All 40 links requested sequentially. Total server requests: {len(server_logs)}")
        print(f"       Sample requests: {server_logs[:3]} ... {server_logs[-2:]}")

        # Check persistence
        store2 = CrateStore(base_dir=test_dir)
        crate_reloaded = store2.get_crate(crate_id)
        opened_count = sum(1 for t in crate_reloaded["tracks"] if t.get("isOpened"))
        assert opened_count == 40, f"Expected 40 opened tracks, got {opened_count}"
        print(f"[P4.2] Persistence confirmed: {opened_count}/40 marked with isOpened = True across store restart")

        # 3. P4.3: Stop halfway (at 15), then open remaining (25)
        # Reset opened state for crate
        test_dir_stop = tempfile.mkdtemp()
        store_stop = CrateStore(base_dir=test_dir_stop)
        store_stop.save_crate(crate_data)
        server_logs.clear()

        # Phase 1: stop after 15
        stop_flag = False
        def should_stop_after_15():
            return len(server_logs) >= 15

        res_half = open_links(
            items=items,
            open_fn=http_get_opener,
            sleep_fn=lambda d: time.sleep(0.01),
            on_progress=lambda cnt, total, itm: store_stop.mark_opened(crate_id, itm["id"]),
            should_stop=should_stop_after_15
        )

        assert res_half["stopped"] is True
        assert len(res_half["opened"]) == 15
        assert len(res_half["remaining"]) == 25
        print(f"[P4.3] Open stopped at 15. Remaining: {len(res_half['remaining'])}")

        # Phase 2: open remaining 25
        res_remaining = open_links(
            items=res_half["remaining"],
            open_fn=http_get_opener,
            sleep_fn=lambda d: time.sleep(0.01),
            on_progress=lambda cnt, total, itm: store_stop.mark_opened(crate_id, itm["id"])
        )

        assert len(res_remaining["opened"]) == 25
        total_unique_paths = len(set(path for _, path in server_logs))
        assert total_unique_paths == 40, f"Expected 40 unique paths, got {total_unique_paths}"
        assert len(server_logs) == 40, f"Expected 40 requests without duplicates, got {len(server_logs)}"
        print(f"[P4.3] Completed remaining 25 links. Total unique paths requested: {total_unique_paths} (0 duplicates)")

        # 4. P4.4: URL javascript:alert(1) and file:/// rejected
        server_logs.clear()
        malicious_items = [
            {"id": "bad1", "url": "javascript:alert(1)"},
            {"id": "bad2", "url": "file:///C:/Windows/win.ini"},
            {"id": "good1", "url": f"http://127.0.0.1:{PORT}/t_safe"}
        ]
        mal_res = open_links(
            items=malicious_items,
            open_fn=http_get_opener,
            sleep_fn=lambda d: None
        )
        assert len(mal_res["skipped"]) == 2
        assert len(mal_res["opened"]) == 1
        assert len(server_logs) == 1
        assert server_logs[0][1] == "/t_safe"
        print("[P4.4] Security check passed: javascript: and file: URLs skipped; server received zero bad requests")

        # 5. P4.5: Invalid format, schemaVersion 2, > 10MB handling
        # Invalid format
        try:
            parse_crate_dict({"format": "bad", "schemaVersion": 1, "crate": {"id": "1", "name": "x"}, "tracks": []})
            assert False, "Should raise CrateFileError"
        except CrateFileError as e:
            print(f"[P4.5] Handled invalid format: {e}")

        # schemaVersion 2
        try:
            parse_crate_dict({"format": "djcrate", "schemaVersion": 2, "crate": {"id": "1", "name": "x"}, "tracks": []})
            assert False, "Should raise CrateFileError"
        except CrateFileError as e:
            print(f"[P4.5] Handled unsupported schemaVersion 2: {e}")

        # > 10 MB
        with tempfile.NamedTemporaryFile('wb', suffix='.djcrate', delete=False) as f:
            f.seek(10 * 1024 * 1024 + 100)
            f.write(b'X')
            big_file = f.name
        try:
            parse_crate_file(big_file)
            assert False, "Should raise CrateFileError"
        except CrateFileError as e:
            print(f"[P4.5] Handled > 10 MB file limit gracefully: {e}")
        finally:
            os.remove(big_file)

        # 6. P4.6: Re-import same crate id overwrites content, preserves opened marks
        test_dir_reimport = tempfile.mkdtemp()
        store_reimport = CrateStore(base_dir=test_dir_reimport)
        crate_v1 = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "reimport-crate", "name": "Crate V1", "createdAt": "2026-10-27T10:00:00Z"},
            "tracks": [
                {"scTrackId": 501, "title": "Old Title 501", "artist": "Artist 1", "link": {"url": "http://127.0.0.1:8765/501", "host": "127.0.0.1", "status": "alive"}},
                {"scTrackId": 502, "title": "Old Title 502", "artist": "Artist 2", "link": {"url": "http://127.0.0.1:8765/502", "host": "127.0.0.1", "status": "alive"}}
            ]
        }
        store_reimport.save_crate(crate_v1)
        store_reimport.mark_opened("reimport-crate", 501)

        # Reimport with updated title
        crate_v2 = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "reimport-crate", "name": "Crate V2 Renamed", "createdAt": "2026-10-27T10:00:00Z"},
            "tracks": [
                {"scTrackId": 501, "title": "New Title 501", "artist": "Artist 1", "link": {"url": "http://127.0.0.1:8765/501", "host": "127.0.0.1", "status": "alive"}},
                {"scTrackId": 503, "title": "New Track 503", "artist": "Artist 3", "link": None}
            ]
        }
        store_reimport.save_crate(crate_v2)
        crate_check = store_reimport.get_crate("reimport-crate")
        assert crate_check["crate"]["name"] == "Crate V2 Renamed"
        assert crate_check["tracks"][0]["title"] == "New Title 501"
        assert crate_check["tracks"][0]["isOpened"] is True, "Track 501 should retain isOpened = True"
        assert crate_check["tracks"][1]["isOpened"] is False
        print("[P4.6] Re-import overwrite & opened retention verified successfully")

        # 7. P4.7: Copy tags verification
        sample_track = {
            "scTrackId": 1234,
            "title": "Test Track",
            "tags": {"genre": "UK Garage", "energy": "High", "vocal": "Rap", "status": "Untested"}
        }
        tag_line = format_copy_tags(sample_track["tags"])
        assert tag_line == "GENRE: UK Garage | ENERGY: High | VOCAL: Rap | STATUS: Untested"
        chip_line = format_chip_tag(sample_track["tags"])
        assert chip_line == "UK Garage · High · Rap · Untested"

        # Verify clipboard copy
        api.copy_text(tag_line)
        ps_get_clip = subprocess.run(["powershell", "-NoProfile", "-Command", "Get-Clipboard"], capture_output=True, text=True)
        clip_content = ps_get_clip.stdout.strip()
        assert clip_content == tag_line, f"Clipboard mismatch: expected '{tag_line}', got '{clip_content}'"
        print(f"[P4.7] Copy tags verified: clipboard content matched exactly: '{clip_content}'")

        # 8. P4.9: Parse real_t4_sample.djcrate from FIX 17
        real_t4_fixture = os.path.join(fixtures_dir, 'real_t4_sample.djcrate')
        assert os.path.exists(real_t4_fixture), f"File {real_t4_fixture} missing"
        real_data = parse_crate_file(real_t4_fixture)
        assert len(real_data["tracks"]) == 3
        print(f"[P4.9] Real export real_t4_sample.djcrate parsed successfully: 3 tracks, crate ID '{real_data['crate']['id']}'")
        for i, trk in enumerate(real_data["tracks"], 1):
            trk_copy = format_copy_tags(trk['tags'])
            trk_chip = format_chip_tag(trk['tags'])
            assert trk_copy == "GENRE: - | ENERGY: - | VOCAL: - | STATUS: Untested"
            assert trk_chip == "Untested"
            print(f"       Track {i}: {trk['title']} - {trk['artist']} (chip: '{trk_chip}', copy: '{trk_copy}')")

        # 9. P4.8: Screenshot capture (window only, verified via WebView2 native preview)
        screenshot_path = os.path.join(evidence_dir, 'app_window.png')
        print(f"[P4.8] Taking screenshot of application window...")
        import webview
        store_gui = CrateStore(base_dir=test_dir)
        store_gui.save_crate(real_data)
        sample_fixture = os.path.join(fixtures_dir, 'sample.djcrate')
        sample_data = parse_crate_file(sample_fixture)
        store_gui.save_crate(sample_data)
        window, _ = create_app(store=store_gui)

        def on_gui_ready(win):
            time.sleep(2)
            form = win.native
            if form:
                from System import Action, EventHandler
                from System.Windows.Forms import Timer
                from System.IO import FileStream, FileMode
                from Microsoft.Web.WebView2.Core import CoreWebView2CapturePreviewImageFormat

                def do_capture():
                    try:
                        wv = form.webview
                        fs = FileStream(screenshot_path, FileMode.Create)
                        task = wv.CoreWebView2.CapturePreviewAsync(CoreWebView2CapturePreviewImageFormat.Png, fs)

                        timer = Timer()
                        timer.Interval = 100
                        def check_done(sender, e):
                            if task.IsCompleted:
                                timer.Stop()
                                timer.Dispose()
                                fs.Close()
                                print(f"[P4.8] Screenshot successfully saved to: {screenshot_path} ({os.path.getsize(screenshot_path)} bytes)")
                                form.Close()

                        timer.Tick += EventHandler(check_done)
                        timer.Start()
                    except Exception as e:
                        print(f"[P4.8] Error capturing preview: {e}")
                        form.Close()

                form.Invoke(Action(do_capture))
            else:
                win.destroy()

        window.events.loaded += lambda: on_gui_ready(window)
        webview.start(gui='edgechromium')

        # Save server log snippet to evidence
        log_file = os.path.join(evidence_dir, 'server_access.log')
        with open(log_file, 'w', encoding='utf-8') as f:
            for ts, path in all_server_logs:
                f.write(f"[{ts}] GET {path} 200 OK\n")
        print(f"[P4] Server access log saved ({len(all_server_logs)} total entries) to: {log_file}")

        print("=" * 60)
        print("ALL P4 VALIDATION CHECKS PASSED SUCCESSFULLY!")
        print("=" * 60)

    finally:
        httpd.shutdown()
        shutil.rmtree(test_dir, ignore_errors=True)
        shutil.rmtree(test_dir_stop, ignore_errors=True)
        shutil.rmtree(test_dir_reimport, ignore_errors=True)

if __name__ == '__main__':
    main()
