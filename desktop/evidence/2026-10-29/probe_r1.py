import os
import sys
import time
import json
import shutil

# Add desktop directory to sys.path
desktop_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
if desktop_dir not in sys.path:
    sys.path.insert(0, desktop_dir)

import webview
from app.core.store import CrateStore
from app.main import Api, get_web_dir

def run_r1():
    evidence_dir = os.path.dirname(os.path.abspath(__file__))
    temp_dir = os.path.join(evidence_dir, "temp_store")
    if os.path.exists(temp_dir):
        shutil.rmtree(temp_dir)
    os.makedirs(temp_dir, exist_ok=True)

    store = CrateStore(base_dir=temp_dir)

    # 1. Create extreme metadata fixture
    fixture = {
        "format": "djcrate",
        "schemaVersion": 1,
        "crate": {
            "id": "extreme-fixture-001",
            "name": "Extreme Metadata Test Crate"
        },
        "tracks": [
            {
                "scTrackId": 1001,
                "title": "Track 1 With Ultra-Long Custom Status",
                "artist": "Stress Test Sound Lab",
                "link": {"url": "https://soundcloud.com/track/1001", "host": "soundcloud.com", "status": "alive"},
                "tags": {
                    "genre": "Techno",
                    "energy": "Peak",
                    "vocal": "Female",
                    "status": "UltraExtremeCustomStatusExceeding40CharactersWithoutBreakingTableLayout"
                }
            },
            {
                "scTrackId": 1002,
                "title": "Track 2 With Combined Chips Exceeding 240px Width",
                "artist": "Experimental Ambient Modular Synthesizer Project",
                "link": {"url": "https://soundcloud.com/track/1002", "host": "soundcloud.com", "status": "alive"},
                "tags": {
                    "genre": "Progressive Psychedelic Underground Techno",
                    "energy": "Very High Peak Energy Level",
                    "vocal": "Extended Melodic Rap Spoken Word Vocals",
                    "status": "Proven"
                }
            },
            {
                "scTrackId": 1003,
                "title": "Track 3 With Null Tags Everywhere",
                "artist": "Minimalist Producer",
                "link": {"url": "https://soundcloud.com/track/1003", "host": "soundcloud.com", "status": "alive"},
                "tags": {
                    "genre": None,
                    "energy": None,
                    "vocal": None,
                    "status": None
                }
            },
            {
                "scTrackId": 1004,
                "title": "An Exceptionally Long Track Title That Extends Beyond Normal Display Boundaries To Test Ellipsis Truncation And Horizontal Overflow Resistance In WebView2 Desktop UI",
                "artist": "Very Long Artist Name Collaboration With Multiple Feature Artists And Remixer Credits",
                "link": {"url": "https://soundcloud.com/track/1004", "host": "soundcloud.com", "status": "alive"},
                "tags": {
                    "genre": "Afro House",
                    "energy": "Mid",
                    "vocal": "Male",
                    "status": "Flopped"
                }
            },
            {
                "scTrackId": 1005,
                "title": "Track 5 Standard Untested Track",
                "artist": "Standard Artist",
                "link": {"url": "https://soundcloud.com/track/1005", "host": "soundcloud.com", "status": "alive"},
                "tags": {
                    "genre": "Deep House",
                    "energy": "Low",
                    "vocal": "None",
                    "status": "Untested"
                }
            }
        ]
    }

    # Save to file & store
    fixture_path = os.path.join(evidence_dir, "extreme_metadata.djcrate")
    with open(fixture_path, "w", encoding="utf-8") as f:
        json.dump(fixture, f, indent=2)

    store.save_crate(fixture)
    print(f"[R1 SETUP] Saved extreme fixture to {fixture_path} and loaded into store.")

    web_dir = get_web_dir()
    index_path = os.path.abspath(os.path.join(web_dir, "index.html"))

    api = Api(store=store)
    window = webview.create_window(
        title="DJ Crate - Appendix A R1 Verification",
        url=f'file:///{index_path.replace(os.sep, "/")}',
        js_api=api,
        width=1080,
        height=720,
        min_size=(800, 500),
        background_color="#000000"
    )
    api.set_window(window)

    metrics_result = {}
    screenshot_path = os.path.join(evidence_dir, "app_window_v3.png")

    def on_gui_ready(win):
        time.sleep(2.0)

        # Select the crate if not auto-selected
        win.evaluate_js("""
            (function() {
                const items = document.querySelectorAll('.crate-item');
                if (items.length > 0) {
                    items[0].click();
                }
            })();
        """)
        time.sleep(1.0)

        # Evaluate DOM metrics
        js_probe = """
            (function() {
                const doc = document.documentElement;
                const scrollW = doc.scrollWidth;
                const clientW = doc.clientWidth;
                const hasNoHorizontalScroll = scrollW <= clientW;

                const chips = Array.from(document.querySelectorAll('.tag-chip'));
                const chipData = chips.map((c, i) => {
                    const style = window.getComputedStyle(c);
                    const rect = c.getBoundingClientRect();
                    return {
                        index: i,
                        title: c.getAttribute('title') || '',
                        text: c.innerText.trim(),
                        textOverflow: style.textOverflow,
                        overflow: style.overflow,
                        whiteSpace: style.whiteSpace,
                        width: rect.width,
                        color: style.color
                    };
                });

                const statusSpans = Array.from(document.querySelectorAll('[class*="tag-status-"]'));
                const statusColors = statusSpans.map(s => {
                    const style = window.getComputedStyle(s);
                    return {
                        className: s.className,
                        text: s.innerText.trim(),
                        color: style.color
                    };
                });

                const hasGreenStatus = statusColors.some(s => s.color === 'rgb(48, 209, 88)' || s.color === '#30D158');
                const hasRedStatus = statusColors.some(s => s.color === 'rgb(250, 36, 60)' || s.color === '#FA243C');

                return {
                    scrollWidth: scrollW,
                    clientWidth: clientW,
                    hasNoHorizontalScroll: hasNoHorizontalScroll,
                    chipCount: chips.length,
                    chips: chipData,
                    statusColors: statusColors,
                    hasGreenStatus: hasGreenStatus,
                    hasRedStatus: hasRedStatus
                };
            })();
        """
        metrics = win.evaluate_js(js_probe)
        metrics_result.update(metrics or {})

        # Save metrics JSON
        metrics_file = os.path.join(evidence_dir, "r1_metrics.json")
        with open(metrics_file, "w", encoding="utf-8") as f:
            json.dump(metrics_result, f, indent=2)
        print(f"[R1 METRICS] Saved DOM metrics to {metrics_file}")

        # Capture preview using CoreWebView2
        form = win.native
        if form:
            try:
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
                                size = os.path.getsize(screenshot_path)
                                print(f"[R1 SCREENSHOT] Saved window rendering to {screenshot_path} ({size} bytes)")
                                form.Close()

                        timer.Tick += EventHandler(check_done)
                        timer.Start()
                    except Exception as ex:
                        print(f"[R1 SCREENSHOT ERROR] In do_capture: {ex}")
                        form.Close()

                form.Invoke(Action(do_capture))
            except Exception as e:
                print(f"[R1 SCREENSHOT ERROR] Native invoke failed: {e}")
                win.destroy()
        else:
            print("[R1 SCREENSHOT ERROR] win.native is None")
            win.destroy()

    window.events.loaded += lambda: on_gui_ready(window)
    webview.start(gui='edgechromium', debug=False)

    # Print summary
    print("\n================================================================================")
    print("APPENDIX A - R1 DOM METRICS VERIFICATION")
    print("================================================================================")
    print(f"ScrollWidth: {metrics_result.get('scrollWidth')}, ClientWidth: {metrics_result.get('clientWidth')}")
    print(f"Zero Horizontal Scrollbar: {metrics_result.get('hasNoHorizontalScroll')}")
    print(f"Total Chips Evaluated: {metrics_result.get('chipCount')}")
    print(f"Status Uses Forbidden Green: {metrics_result.get('hasGreenStatus')}")
    print(f"Status Uses Forbidden Red: {metrics_result.get('hasRedStatus')}")

    all_chips_ellipsis = all(c.get('textOverflow') == 'ellipsis' for c in metrics_result.get('chips', []))
    all_chips_titled = all(len(c.get('title', '')) > 0 for c in metrics_result.get('chips', []))
    print(f"All Chips Have 'text-overflow: ellipsis': {all_chips_ellipsis}")
    print(f"All Chips Have Full 'title' Tooltip: {all_chips_titled}")

    r1_passed = (
        metrics_result.get('hasNoHorizontalScroll') is True and
        not metrics_result.get('hasGreenStatus') and
        not metrics_result.get('hasRedStatus') and
        all_chips_ellipsis and
        all_chips_titled and
        os.path.exists(screenshot_path) and
        os.path.getsize(screenshot_path) > 10000
    )
    print(f"R1 VERDICT: {'PASSED' if r1_passed else 'FAILED'}")
    print("================================================================================\n")

    # Cleanup temp store
    shutil.rmtree(temp_dir, ignore_errors=True)

if __name__ == "__main__":
    run_r1()
