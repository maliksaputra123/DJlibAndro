import json
import os
import re
import shutil
import sys
import tempfile
import unittest
from html.parser import HTMLParser

from app.core.crate_file import CrateFileError, parse_crate_dict, parse_crate_file
from app.core.store import CrateStore
from app.main import (
    Api,
    SingleInstanceGuard,
    check_webview2_runtime,
    get_web_dir,
    launch_webview_with_guard,
)


class _MetaCspParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.csp_contents = []

    def handle_starttag(self, tag, attrs):
        if tag.lower() == "meta":
            attr_map = {k.lower(): v for k, v in attrs if k}
            if attr_map.get("http-equiv", "").lower() == "content-security-policy":
                self.csp_contents.append(attr_map.get("content", ""))


class TestSecurityW7(unittest.TestCase):
    def setUp(self):
        self.test_dir = tempfile.mkdtemp()
        self.store = CrateStore(base_dir=self.test_dir)
        self.api = Api(store=self.store)
        self.fixtures_dir = os.path.join(os.path.dirname(__file__), "fixtures")
        self.hostile_path = os.path.join(self.fixtures_dir, "hostile.djcrate")

    def tearDown(self):
        shutil.rmtree(self.test_dir, ignore_errors=True)

    def test_index_html_has_restrictive_csp_meta(self):
        index_path = os.path.join(get_web_dir(), "index.html")
        with open(index_path, "r", encoding="utf-8") as f:
            html_src = f.read()

        parser = _MetaCspParser()
        parser.feed(html_src)
        self.assertTrue(parser.csp_contents, "index.html must define Content-Security-Policy meta tag")
        csp = parser.csp_contents[0]
        self.assertIn("default-src 'self'", csp)
        self.assertIn("script-src 'self'", csp)
        self.assertNotIn("'unsafe-inline'", csp)
        self.assertNotIn("'unsafe-eval'", csp)
        self.assertIn("connect-src 'none'", csp)
        self.assertIn("object-src 'none'", csp)
        self.assertIn("base-uri 'none'", csp)

    def test_deep_nested_json_rejected_with_crate_file_error(self):
        # 500-deep nested array string
        deep_json = '{"format":"djcrate","schemaVersion":1,"crate":{"id":"d1","name":"D"},"tracks":[],"extra":' + ("[" * 500) + "1" + ("]" * 500) + "}"
        res = self.api.import_content(deep_json)
        self.assertFalse(res["success"])
        self.assertIn("depth", res["error"].lower())

    def test_hostile_fixture_with_10000_char_title_control_chars_and_xss_sanitized(self):
        with open(self.hostile_path, "r", encoding="utf-8") as f:
            raw_obj = json.load(f)
        # Expand second track title to full 10,000 characters
        raw_obj["tracks"][1]["title"] = "X" * 10000
        bom_payload = "\ufeff" + json.dumps(raw_obj)

        tmp_file = os.path.join(self.test_dir, "hostile_10k_bom.djcrate")
        with open(tmp_file, "w", encoding="utf-8") as f:
            f.write(bom_payload)

        parsed = parse_crate_file(tmp_file)
        self.assertEqual(len(parsed["tracks"]), 2)  # duplicate dup-id ignored
        t0 = parsed["tracks"][0]
        self.assertIsNone(t0["artworkUrl"])
        self.assertIsNone(t0["permalinkUrl"])
        self.assertIsNone(t0["link"])
        # Control chars & bidi override stripped, printable XSS text kept inert
        self.assertNotIn("\x00", t0["artist"])
        self.assertNotIn("\x07", t0["artist"])
        self.assertNotIn("\x1b", t0["artist"])
        self.assertNotIn("\u202e", t0["artist"])
        self.assertEqual(len(parsed["tracks"][1]["title"]), 10000)

    def test_store_path_safety_import_rename_list_and_corrupt_nested_state(self):
        valid_crate = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "safe-crate-1", "name": "Safe"},
            "tracks": []
        }
        self.store.save_crate(valid_crate)

        # import_file rejects null bytes and directories
        res_dir = self.api.import_file(self.test_dir)
        self.assertFalse(res_dir["success"])
        res_nul = self.api.import_file("bad\x00path.djcrate")
        self.assertFalse(res_nul["success"])

        # rename_crate enforces path safety on invalid IDs
        for bad_id in ["../../evil", "..\\evil", "CON", "NUL", ".hidden", "a:b", ""]:
            self.assertFalse(self.store.rename_crate(bad_id, "New Name"))

        # Valid rename strips control chars and persists atomically
        self.assertTrue(self.store.rename_crate("safe-crate-1", "Renamed\x00Crate"))
        got = self.store.get_crate("safe-crate-1")
        self.assertEqual(got["crate"]["name"], "RenamedCrate")

        # Rogue/corrupt/oversized/traversal files placed directly in crates_dir do not crash list_crates
        rogue_bad_id = os.path.join(self.store.crates_dir, "rogue.djcrate")
        with open(rogue_bad_id, "w", encoding="utf-8") as f:
            json.dump({"crate": {"id": "../../evil", "name": "Evil"}}, f)
        rogue_corrupt = os.path.join(self.store.crates_dir, "broken.djcrate")
        with open(rogue_corrupt, "w", encoding="utf-8") as f:
            f.write("{corrupt json")
        os.makedirs(os.path.join(self.store.crates_dir, "dir.djcrate"), exist_ok=True)

        listed = self.store.list_crates()
        self.assertEqual([c["id"] for c in listed], ["safe-crate-1"])

        # Corrupt nested state.json (crate value is list instead of dict) recovers safely
        with open(self.store.state_file, "w", encoding="utf-8") as f:
            json.dump({"opened": {"safe-crate-1": ["not-a-dict"], "other": "bad"}}, f)

        c = self.store.get_crate("safe-crate-1")
        self.assertIsNotNone(c)
        self.store.mark_opened("safe-crate-1", 42)
        self.assertIn("42", self.store._load_state()["opened"]["safe-crate-1"])

    def test_single_instance_guard_blocks_second_instance(self):
        guard1 = SingleInstanceGuard(mutex_name="DJCrateTestMutex_W7", lock_dir=self.test_dir)
        self.assertTrue(guard1.acquire())
        try:
            guard2 = SingleInstanceGuard(mutex_name="DJCrateTestMutex_W7", lock_dir=self.test_dir)
            self.assertFalse(guard2.acquire())
            guard2.release()
        finally:
            guard1.release()

        guard3 = SingleInstanceGuard(mutex_name="DJCrateTestMutex_W7", lock_dir=self.test_dir)
        self.assertTrue(guard3.acquire())
        guard3.release()

    def test_missing_webview2_runtime_shows_friendly_error(self):
        errors = []
        ok = launch_webview_with_guard(
            runtime_check_fn=lambda: False,
            error_dialog_fn=lambda title, msg: errors.append((title, msg)),
            start_fn=lambda: self.fail("webview.start must not run when WebView2 runtime is missing")
        )
        self.assertFalse(ok)
        self.assertEqual(len(errors), 1)
        self.assertIn("webview2", errors[0][1].lower())

    @unittest.skipUnless(sys.platform == "win32", "WebView2 live check runs on Windows")
    def test_live_webview2_hostile_fixture_renders_inert_text_and_zero_api_calls(self):
        import webview

        with open(self.hostile_path, "r", encoding="utf-8") as f:
            hostile = json.load(f)
        hostile["tracks"][1]["title"] = "Z" * 10000

        safe = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": "safe-crate-1", "name": "Safe Control Crate"},
            "tracks": [
                {
                    "scTrackId": i,
                    "title": f"Track {i}",
                    "artist": "DJ Control",
                    "link": {"url": f"https://example.com/{i}.mp3", "kind": "download_button", "host": "example.com", "status": "alive"},
                    "tags": {"genre": "House", "energy": "Peak", "vocal": "Dub", "status": "Proven"}
                }
                for i in range(1, 31)
            ]
        }

        class SpyApi(Api):
            def __init__(self, store):
                super().__init__(store=store)
                self.mutations = []

            def delete_crate(self, crate_id):
                self.mutations.append(("delete_crate", crate_id))
                return super().delete_crate(crate_id)

            def open_link(self, crate_id, sc_track_id):
                self.mutations.append(("open_link", crate_id, sc_track_id))
                return {"success": False, "error": "spy"}

            def open_all(self, crate_id):
                self.mutations.append(("open_all", crate_id))
                return {"started": False, "error": "spy"}

        spy = SpyApi(self.store)
        res_hostile = spy.import_content(json.dumps(hostile))
        self.assertTrue(res_hostile.get("success"))
        res_safe = spy.import_content(json.dumps(safe))
        self.assertTrue(res_safe.get("success"))
        web_dir = get_web_dir()
        index_path = os.path.abspath(os.path.join(web_dir, "index.html"))
        win = webview.create_window(
            title="DJ Crate W7 Security Test",
            url=f"file:///{index_path.replace(os.sep, '/')}",
            js_api=spy,
            width=960,
            height=640,
            hidden=True
        )
        spy.set_window(win)

        probe_out = {}

        def driver(window):
            import time
            deadline = time.time() + 8.0
            while time.time() < deadline:
                found = window.evaluate_js("""
                    (function() {
                        const items = Array.from(document.querySelectorAll('.crate-item'));
                        const hostileItem = items.find(el => (el.textContent || '').includes('<img src=x'));
                        if (hostileItem) { hostileItem.click(); return true; }
                        return false;
                    })();
                """)
                if found:
                    break
                time.sleep(0.25)

            deadline2 = time.time() + 5.0
            while time.time() < deadline2:
                snap = window.evaluate_js("""
                    (function() {
                        const titleText = (document.getElementById('crate-title') || {}).textContent || '';
                        const rowCount = document.querySelectorAll('.track-row').length;
                        return {
                            loaded: titleText.includes('<img src=x') && rowCount === 2,
                            crateCount: document.querySelectorAll('.crate-item').length,
                            hasCsp: !!document.querySelector('meta[http-equiv="Content-Security-Policy"]'),
                            xssVar: typeof window.__xss === 'undefined' ? null : window.__xss,
                            imgCount: document.querySelectorAll('img[onerror]').length,
                            svgCount: document.querySelectorAll('svg').length,
                            extraScripts: Array.from(document.querySelectorAll('script')).filter(s => !(s.src || '').endsWith('app.js')).length,
                            titleText: titleText,
                            rowTitle0: (document.querySelector('.track-title') || {}).textContent || '',
                            rowCount: rowCount
                        };
                    })();
                """)
                probe_out["xss_check"] = snap
                if snap and snap.get("loaded"):
                    break
                time.sleep(0.2)
            time.sleep(0.4)
            probe_out["after_wait_xss"] = window.evaluate_js("typeof window.__xss === 'undefined' ? null : window.__xss")

            # Confirm Open-All > 25 asks confirmation and aborts when canceled
            probe_out["confirm_check"] = window.evaluate_js("""
                (function() {
                    const items = Array.from(document.querySelectorAll('.crate-item'));
                    const safeItem = items.find(el => (el.textContent || '').includes('Safe Control Crate'));
                    if (safeItem) { safeItem.click(); return true; }
                    return false;
                })();
            """)
            deadline3 = time.time() + 5.0
            while time.time() < deadline3:
                ready = window.evaluate_js("""
                    (document.getElementById('crate-title') || {}).textContent === 'Safe Control Crate'
                        && document.querySelectorAll('.track-row').length === 30
                """)
                if ready:
                    break
                time.sleep(0.2)
            probe_out["confirm_dialog"] = window.evaluate_js("""
                (function() {
                    let confirmMsg = null;
                    window.confirm = function(msg) { confirmMsg = msg; return false; };
                    document.getElementById('btn-open-all').click();
                    return { confirmMsg: confirmMsg };
                })();
            """)
            time.sleep(0.3)
            window.destroy()

        webview.start(driver, win, gui="edgechromium", debug=False)

        self.assertEqual(spy.mutations, [], f"Hostile fixture triggered Api calls: {spy.mutations}")
        xss = probe_out.get("xss_check") or {}
        self.assertTrue(xss.get("hasCsp"))
        self.assertIsNone(xss.get("xssVar"))
        self.assertIsNone(probe_out.get("after_wait_xss"))
        self.assertEqual(xss.get("imgCount"), 0)
        self.assertEqual(xss.get("svgCount"), 0)
        self.assertEqual(xss.get("extraScripts"), 0)
        self.assertIn("<img src=x onerror=", xss.get("titleText", ""))
        self.assertEqual(xss.get("rowCount"), 2)
        confirm_msg = (probe_out.get("confirm_dialog") or {}).get("confirmMsg") or ""
        self.assertIn("30", confirm_msg)

    def test_crate_title_css_wraps_long_spaceless_names(self):
        style_path = os.path.join(get_web_dir(), "style.css")
        with open(style_path, "r", encoding="utf-8") as f:
            css_src = f.read()
        self.assertRegex(
            css_src,
            r"\.crate-title\s*\{[^}]*overflow-wrap:\s*anywhere",
        )
