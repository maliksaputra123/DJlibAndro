"""Autonomous test harness for djay Pro <-> Rekordbox 7 + DDJ-FLX4 parity (L0-L3).

Uses live OSC oracle (127.0.0.1:10000), static .djayMidiMapping parser,
plist read-only verification, and window-only screenshots.
Never fakes PASS: hardware-only items are marked UNVERIFIABLE.
"""
import argparse
import json
import os
import plistlib
import sys
import time

TESTS_DIR = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(os.path.dirname(TESTS_DIR))
TOOLS = os.path.join(REPO, "djay", "tools")
sys.path.insert(0, TOOLS)

import djay_ui
import osc_listen
import parse_mapping
from pywinauto.keyboard import send_keys

CASES_PATH = os.path.join(REPO, "djay", "tests", "cases.json")
RESULTS_DIR = os.path.join(REPO, "djay", "tests", "results")
SCREEN_DIR = os.path.join(REPO, "artifacts", "screens")
PLIST_PATH = os.path.expandvars(
    r"%LOCALAPPDATA%\Packages\59BEBC1A.djay_e3tqh12mt5rj6\LocalCache\Local\Algoriddim\djay\Preferences\com.algoriddim.djay-windows.plist"
)


def load_plist():
    with open(PLIST_PATH, "rb") as f:
        return plistlib.load(f)


def resolve_mapping_path():
    custom = os.path.join(os.path.expandvars("%USERPROFILE%"), "Music", "djay", "MIDI Mappings", "FLX4 RB7-Style.djayMidiMapping")
    if os.path.exists(custom):
        return custom
    return parse_mapping.find_builtin_flx4_mapping()


def run_osc_live_suite(oracle: osc_listen.DjayOSCOracle, main_win, l0_only: bool = False) -> dict:
    """Execute live keyboard-driven deck/mixer actions and verify via OSC."""
    ev = {}
    main_win.set_focus()
    time.sleep(0.4)
    import ctypes
    r = main_win.element_info.rectangle

    # Dismiss any "deck protected" modal dialog if present
    def handle_protected_dialog(action="Load"):
        for c in main_win.descendants(control_type="Button"):
            if (c.element_info.name or "").strip() == action:
                try:
                    c.invoke()
                except Exception:
                    c.click_input()
                time.sleep(0.4)
                return True
        return False

    handle_protected_dialog("Cancel")

    # Ensure full 2-Deck view is active (not Expanded Library mode)
    has_q = any((c.element_info.name or "").strip() == "Quantize" for c in main_win.descendants(control_type="Button"))
    if not has_q:
        mid_x_tmp = (r.left + r.right) // 2
        for c in main_win.descendants(control_type="Button"):
            aid = c.element_info.automation_id or ""
            br = c.element_info.rectangle
            if "TitleBarButton" in aid and br and abs(((br.left + br.right) // 2) - mid_x_tmp) < 60:
                try:
                    c.invoke()
                except Exception:
                    c.click_input()
                time.sleep(0.7)
                break

    # Ensure Deck 1 & 2 are paused before loading (important once Protect active deck = On in Q5!)
    # Check if already playing via quick OSC sample
    time.sleep(0.3)
    mid_x = (r.left + r.right) // 2

    def click_deck1_btn(name_match=None, aid_contains=None):
        for c in main_win.descendants(control_type="Button"):
            try:
                ei = c.element_info
                br = ei.rectangle
                if not br or br.left >= mid_x:
                    continue
                if name_match and (ei.name or "").strip() == name_match:
                    try:
                        c.invoke()
                    except Exception:
                        c.click_input()
                    return True
                if aid_contains and aid_contains in (ei.automation_id or ""):
                    try:
                        c.invoke()
                    except Exception:
                        c.click_input()
                    return True
            except Exception:
                continue
        return False

    q_btn = None
    cue_btn = None
    for c in main_win.descendants(control_type="Button"):
        br = c.element_info.rectangle
        if not br or br.left >= mid_x:
            continue
        nm = (c.element_info.name or "").strip()
        if nm == "Quantize":
            q_btn = br
        elif nm == "CUE":
            cue_btn = br

    def click_play_d1():
        if q_btn and cue_btn:
            px = (q_btn.left + q_btn.right) // 2
            py = (cue_btn.top + cue_btn.bottom) // 2
            ctypes.windll.user32.SetCursorPos(px, py)
            ctypes.windll.user32.mouse_event(2, 0, 0, 0, 0)
            ctypes.windll.user32.mouse_event(4, 0, 0, 0, 0)
            return True
        return False

    # Detect whether Deck 1 is playing via playback/time delta (OSC 'playing' only emits on change)
    def is_d1_playing():
        t1 = oracle.get("/djay/turntable1/playback/time", 0.0)
        time.sleep(0.25)
        t2 = oracle.get("/djay/turntable1/playback/time", 0.0)
        return (t2 - t1) > 0.05

    if is_d1_playing():
        click_play_d1()
        time.sleep(0.4)

    # L0-01: Focus library track list, load a playable track to Deck 1 and a different-BPM track to Deck 2
    cx = r.left + int((r.right - r.left) * 0.45)
    cy = r.top + int((r.bottom - r.top) * 0.84)
    ctypes.windll.user32.SetCursorPos(cx, cy)
    ctypes.windll.user32.mouse_event(2, 0, 0, 0, 0)
    ctypes.windll.user32.mouse_event(4, 0, 0, 0, 0)
    time.sleep(0.3)

    # Ensure Deck 1 loads a playable track (step down if current row is unplayable/missing)
    for _ in range(5):
        send_keys("^{LEFT}")
        time.sleep(0.7)
        handle_protected_dialog("Load")
        time.sleep(0.6)
        snap = oracle.snapshot()
        if snap.get("/djay/turntable1/song/loaded") == 1.0 or snap.get("/djay/turntable1/song/bpm"):
            break
        send_keys("{DOWN}")
        time.sleep(0.25)

    d1_bpm_init = oracle.get("/djay/turntable1/playback/bpm") or oracle.get("/djay/turntable1/song/bpm")

    # Ensure Deck 2 loads a playable track (preferring a different BPM from Deck 1 for non-tautological Sync test)
    for _ in range(6):
        send_keys("{DOWN}")
        time.sleep(0.25)
        send_keys("^{RIGHT}")
        time.sleep(0.7)
        handle_protected_dialog("Load")
        time.sleep(0.6)
        snap = oracle.snapshot()
        d2_bpm_try = snap.get("/djay/turntable2/playback/bpm") or snap.get("/djay/turntable2/song/bpm")
        if (snap.get("/djay/turntable2/song/loaded") == 1.0 or d2_bpm_try) and (
            not d1_bpm_init or not d2_bpm_try or abs(float(d1_bpm_init) - float(d2_bpm_try)) >= 0.5
        ):
            break

    snap = oracle.snapshot()
    d1_loaded = snap.get("/djay/turntable1/song/loaded")
    d2_loaded = snap.get("/djay/turntable2/song/loaded")
    d1_title = snap.get("/djay/turntable1/song/title")
    d2_title = snap.get("/djay/turntable2/song/title")
    d1_bpm = snap.get("/djay/turntable1/song/bpm") or snap.get("/djay/turntable1/playback/bpm")
    d2_bpm = snap.get("/djay/turntable2/song/bpm") or snap.get("/djay/turntable2/playback/bpm")
    d1_ok = (d1_loaded == 1 or bool(d1_title) or (d1_bpm is not None and d1_bpm > 0))
    d2_ok = (d2_loaded == 1 or bool(d2_title) or (d2_bpm is not None and d2_bpm > 0))

    ev["L0-01"] = {
        "status": "PASS" if (d1_ok and d2_ok) else "FAIL",
        "evidence": {"d1_loaded": d1_loaded, "d2_loaded": d2_loaded, "d1_title": d1_title, "d2_title": d2_title, "d1_bpm": d1_bpm, "d2_bpm": d2_bpm},
    }

    # L0-02: Play/Pause Deck 1
    p_init = 1.0 if is_d1_playing() else 0.0
    if p_init == 1.0:
        click_play_d1()
        time.sleep(0.5)
    t_paused1 = oracle.get("/djay/turntable1/playback/time", 0.0)
    time.sleep(0.4)
    t_paused2 = oracle.get("/djay/turntable1/playback/time", 0.0)
    click_play_d1()  # play
    time.sleep(1.0)
    t_playing = oracle.get("/djay/turntable1/playback/time", 0.0)
    playing_flag = oracle.get("/djay/turntable1/playback/playing")
    ev["L0-02"] = {
        "status": "PASS" if (abs(t_paused2 - t_paused1) < 0.05 and t_playing > t_paused2 + 0.3) else "FAIL",
        "evidence": {"p_init": p_init, "t_paused1": t_paused1, "t_paused2": t_paused2, "t_playing": t_playing, "playing_flag": playing_flag},
    }

    # L0-03: CDJ Back Cue — while Deck 1 is PLAYING, click CUE -> jumps to Start Cue & pauses
    t_pre_cue = oracle.get("/djay/turntable1/playback/time", 0.0)
    click_deck1_btn(name_match="CUE")
    time.sleep(0.5)
    t_post_cue = oracle.get("/djay/turntable1/playback/time", 0.0)
    p_post_cue = oracle.get("/djay/turntable1/playback/playing")
    ev["L0-03"] = {
        "status": "PASS" if (p_post_cue == 0.0 and (abs(t_post_cue - t_pre_cue) > 0.02 or t_post_cue <= 0.1)) else "FAIL",
        "evidence": {"t_pre_cue": t_pre_cue, "t_post_cue": t_post_cue, "p_post_cue": p_post_cue},
    }

    # L0-04: Crossfader Left / Middle / Right
    send_keys("^+{LEFT}")
    time.sleep(0.4)
    cf_left = oracle.get("/djay/mixer/crossfader")
    send_keys("^+{RIGHT}")
    time.sleep(0.4)
    cf_right = oracle.get("/djay/mixer/crossfader")
    send_keys("^+{UP}")
    time.sleep(0.4)
    cf_mid = oracle.get("/djay/mixer/crossfader")
    ev["L0-04"] = {
        "status": "PASS" if (cf_left is not None and cf_right is not None and cf_mid is not None and cf_left < 0.1 and cf_right > 0.9 and 0.4 <= cf_mid <= 0.6) else "FAIL",
        "evidence": {"cf_left": cf_left, "cf_mid": cf_mid, "cf_right": cf_right},
    }

    # L0-05: Auto Loop on/off via UIA LoopButton
    click_deck1_btn(name_match="Loop")
    time.sleep(0.5)
    loop_on = oracle.get("/djay/turntable1/loop/active")
    loop_beats = oracle.get("/djay/turntable1/loop/beats")
    click_deck1_btn(name_match="Loop")
    time.sleep(0.4)
    loop_off = oracle.get("/djay/turntable1/loop/active")
    ev["L0-05"] = {
        "status": "PASS" if (loop_on == 1 and loop_off == 0) else "FAIL",
        "evidence": {"loop_on": loop_on, "loop_beats": loop_beats, "loop_off": loop_off},
    }

    # L0-06: FX 1 toggle via UIA FX On / Off button
    fx_before = oracle.get("/djay/turntable1/fx/1/active", 0)
    click_deck1_btn(name_match="FX On / Off")
    time.sleep(0.5)
    fx_toggled = oracle.get("/djay/turntable1/fx/1/active")
    click_deck1_btn(name_match="FX On / Off")
    time.sleep(0.4)
    fx_after = oracle.get("/djay/turntable1/fx/1/active")
    ev["L0-06"] = {
        "status": "PASS" if (fx_toggled is not None and fx_toggled != fx_before and fx_after == fx_before) else "FAIL",
        "evidence": {"fx_before": fx_before, "fx_toggled": fx_toggled, "fx_after": fx_after},
    }

    if not l0_only:
        # L3-01: Sync Deck 1 to Deck 2 via UIA SyncButtonDesktop (non-tautological: require different BPMs before Sync!)
        b1_pre = oracle.get("/djay/turntable1/playback/bpm") or oracle.get("/djay/turntable1/song/bpm")
        b2_pre = oracle.get("/djay/turntable2/playback/bpm") or oracle.get("/djay/turntable2/song/bpm")
        if b1_pre and b2_pre and abs(float(b1_pre) - float(b2_pre)) < 0.5:
            # Focus library list and load a different-BPM track onto Deck 2
            ctypes.windll.user32.SetCursorPos(cx, cy)
            ctypes.windll.user32.mouse_event(2, 0, 0, 0, 0)
            ctypes.windll.user32.mouse_event(4, 0, 0, 0, 0)
            time.sleep(0.2)
            for _ in range(8):
                send_keys("{DOWN}")
                time.sleep(0.2)
                send_keys("^{RIGHT}")
                time.sleep(0.7)
                handle_protected_dialog("Load")
                time.sleep(0.6)
                b2_try = oracle.get("/djay/turntable2/playback/bpm") or oracle.get("/djay/turntable2/song/bpm")
                if b2_try and abs(float(b1_pre) - float(b2_try)) >= 0.5:
                    b2_pre = b2_try
                    break
        # Click Sync on Deck 1 and verify Deck 1 BPM converges to Deck 2 BPM
        click_deck1_btn(aid_contains="SyncButtonDesktop")
        time.sleep(0.7)
        b1_post = oracle.get("/djay/turntable1/playback/bpm") or oracle.get("/djay/turntable1/song/bpm")
        b2_post = oracle.get("/djay/turntable2/playback/bpm") or oracle.get("/djay/turntable2/song/bpm")
        # If Sync was already toggled on and turned off, toggle once more
        if b1_post and b2_post and abs(float(b1_post) - float(b2_post)) >= 0.25:
            click_deck1_btn(aid_contains="SyncButtonDesktop")
            time.sleep(0.7)
            b1_post = oracle.get("/djay/turntable1/playback/bpm") or oracle.get("/djay/turntable1/song/bpm")
            b2_post = oracle.get("/djay/turntable2/playback/bpm") or oracle.get("/djay/turntable2/song/bpm")
        bpm_differed = bool(b1_pre and b2_pre and abs(float(b1_pre) - float(b2_pre)) >= 0.5)
        bpm_matched = bool(b1_post and b2_post and abs(float(b1_post) - float(b2_post)) < 0.25)
        ev["L3-01"] = {
            "status": "PASS" if (bpm_differed and bpm_matched) else "FAIL",
            "evidence": {
                "d1_bpm_before": b1_pre,
                "d2_bpm_before": b2_pre,
                "d1_bpm_after": b1_post,
                "d2_bpm_after": b2_post,
                "bpm_differed_before_sync": bpm_differed,
            },
        }

        # L3-02: Skip forward Deck 1 via UIA Skip Forward button
        t0 = oracle.get("/djay/turntable1/playback/time", 0.0)
        click_deck1_btn(name_match="Skip Forward")
        time.sleep(0.5)
        t1 = oracle.get("/djay/turntable1/playback/time", 0.0)
        click_deck1_btn(name_match="CUE")  # return to cue
        time.sleep(0.3)
        ev["L3-02"] = {
            "status": "PASS" if (t1 > t0 + 0.2) else "FAIL",
            "evidence": {"t_before_skip": t0, "t_after_skip": t1},
        }

    return ev


def main():
    ap = argparse.ArgumentParser(description="Run djay Pro FLX4 parity test suite")
    ap.add_argument("--l0-only", action="store_true", help="Run L0 health check only")
    ap.add_argument("--run-id", default=None, help="Custom run ID")
    args = ap.parse_args()

    run_id = args.run_id or time.strftime("%Y%m%d_%H%M%S")
    with open(CASES_PATH, encoding="utf-8") as f:
        cases = json.load(f)["cases"]
    if args.l0_only:
        cases = [c for c in cases if c["level"] == "L0"]

    main_win = djay_ui.get_main_window()
    if not main_win:
        print("ERROR: djay Pro window not found!")
        sys.exit(2)

    mapping_path = resolve_mapping_path()
    parsed = parse_mapping.parse_mapping_file(mapping_path)
    controls = parsed["controls"]
    plist_data = load_plist()

    # Start OSC listener
    oracle = osc_listen.DjayOSCOracle(log_name=f"run_{run_id}.jsonl")
    oracle.start()
    time.sleep(0.4)
    osc_results = run_osc_live_suite(oracle, main_win, l0_only=args.l0_only)
    osc_total_msgs = oracle.count()
    oracle.stop()

    screen_name = f"test_{run_id}.png"
    djay_ui.capture_window(main_win.handle, os.path.join(SCREEN_DIR, screen_name))

    results = []
    counts = {"PASS": 0, "FAIL": 0, "UNVERIFIABLE": 0, "DEVIATION_OK": 0}

    for case in cases:
        cid = case["id"]
        m = case["method"]
        rec = {"id": cid, "level": case["level"], "control": case["control"], "method": m}

        if m == "osc_live":
            r = osc_results.get(cid, {"status": "FAIL", "evidence": {"error": "not_executed"}})
            rec["status"] = r["status"]
            rec["evidence"] = r["evidence"]

        elif m == "static_mapping":
            if cid == "L0-07":
                need = ["turntable1.scratchingMove", "turntable1.pitchBendMove", "turntable1.highEQ", "turntable1.midEQ", "turntable1.lowEQ", "mixer.lineVolume1", "turntable1.filter"]
                kps = {c["keyPath"] for c in controls}
                missing = [x for x in need if x not in kps]
                rec["status"] = "PASS" if not missing else "FAIL"
                rec["evidence"] = {"mapping": os.path.basename(mapping_path), "checked": len(need), "missing": missing}
            else:
                matches = [
                    c for c in controls
                    if c["keyPath"] == case["expect_keypath"]
                    and c["midiChannel"] == case["expect_ch"]
                    and c["midiData"] == case["expect_d1"]
                ]
                rec["status"] = "PASS" if matches else "FAIL"
                rec["evidence"] = {"mapping": os.path.basename(mapping_path), "matches": len(matches), "expect": case["expect_keypath"]}

        elif m == "static_multi":
            kps = {c["keyPath"] for c in controls}
            missing = [x for x in case["expect_keypaths"] if x not in kps]
            rec["status"] = "PASS" if not missing else "FAIL"
            rec["evidence"] = {"mapping": os.path.basename(mapping_path), "checked": len(case["expect_keypaths"]), "missing": missing}

        elif m == "static_pad_block":
            base = case["base_d1"]
            norm_hits = [c for c in controls if c["midiChannel"] == 7 and c["midiData"] is not None and base <= c["midiData"] < base + 8 and c["keyPath"].startswith(case["normal_prefix"])]
            shift_hits = []
            if case.get("shift_prefix"):
                shift_hits = [c for c in controls if c["midiChannel"] == 8 and c["midiData"] is not None and base <= c["midiData"] < base + 8 and c["keyPath"].startswith(case["shift_prefix"])]
            ok = len(norm_hits) >= 8 and (not case.get("shift_prefix") or len(shift_hits) >= 8)
            rec["status"] = "PASS" if ok else "FAIL"
            rec["evidence"] = {"normal_pads_found": len(norm_hits), "shift_pads_found": len(shift_hits)}

        elif m == "d1_check":
            val = plist_data.get("GlobalPadModeToReplaceWithNeuralMix")
            has_unmixer = any(c["keyPath"] == "turntable1.padModeUnmixer" and c["midiChannel"] == 0 and c["midiData"] == 32 for c in controls)
            rec["status"] = "DEVIATION_OK" if (val == 10 and has_unmixer) else "FAIL"
            rec["evidence"] = {"GlobalPadModeToReplaceWithNeuralMix": val, "has_padModeUnmixer_0x20": has_unmixer}

        elif m == "d1_pads_check":
            val = plist_data.get("GlobalPadModeToReplaceWithNeuralMix")
            expected_norm = {
                32: "turntable1.instantFx4",
                33: "turntable1.unmixerGenericChannel4Active",
                34: "turntable1.unmixerGenericChannel3Active",
                35: "turntable1.unmixerGenericChannel1Active",
                36: "turntable1.instantFx8",
                37: "turntable1.padFxRouting.routingGenericChannel4",
                38: "turntable1.padFxRouting.routingGenericChannel3",
                39: "turntable1.padFxRouting.routingGenericChannel1",
            }
            expected_shift = {
                34: "turntable1.unmixerGenericChannel2Active",
                38: "turntable1.padFxRouting.routingGenericChannel2",
            }
            norm_map = {
                c["midiData"]: c["keyPath"]
                for c in controls
                if c["midiChannel"] == 7 and (c.get("raw") or {}).get("condition") == "GlobalPadModeToReplaceWithNeuralMix == 10" and 32 <= (c["midiData"] or -1) < 40
            }
            shift_map = {
                c["midiData"]: c["keyPath"]
                for c in controls
                if c["midiChannel"] == 8 and (c.get("raw") or {}).get("condition") == "GlobalPadModeToReplaceWithNeuralMix == 10" and 32 <= (c["midiData"] or -1) < 40
            }
            norm_ok = all(norm_map.get(k) == v for k, v in expected_norm.items())
            shift_ok = all(shift_map.get(k) == v for k, v in expected_shift.items())
            rec["status"] = "DEVIATION_OK" if (val == 10 and norm_ok and shift_ok) else "FAIL"
            rec["evidence"] = {
                "GlobalPadModeToReplaceWithNeuralMix": val,
                "stem_ultimate_normal_ok": norm_ok,
                "stem_ultimate_shift_bass_ok": shift_ok,
                "normal_pads": norm_map,
            }

        elif m == "tempo_slider_check":
            matches = [
                c for c in controls
                if c["keyPath"] == case["expect_keypath"]
                and c["midiChannel"] == case["expect_ch"]
                and c["midiData"] == case["expect_d1"]
            ]
            trange = plist_data.get("DJTempoSliderRange")
            inverted = bool(plist_data.get("DJTempoSliderInverted", False))
            range_ok = (trange is not None and abs(float(trange) - float(case["expect_range"])) < 0.005)
            dir_ok = (not inverted)
            rec["status"] = "PASS" if (matches and range_ok and dir_ok) else "FAIL"
            rec["evidence"] = {
                "mapping": os.path.basename(mapping_path),
                "midi_matches": len(matches),
                "DJTempoSliderRange": trange,
                "DJTempoSliderInverted": inverted,
            }

        elif m == "plist_check":
            actual = plist_data.get(case["plist_key"])
            rec["status"] = "PASS" if actual == case["expect_val"] else "FAIL"
            rec["evidence"] = {"key": case["plist_key"], "actual": actual, "expected": case["expect_val"]}

        elif m == "hardware_only":
            rec["status"] = "UNVERIFIABLE"
            rec["evidence"] = {"reason": "Requires physical DDJ-FLX4 touch/audio/LED observation (checklist akhir)"}

        counts[rec["status"]] += 1
        results.append(rec)

    report = {
        "run_id": run_id,
        "timestamp": time.strftime("%Y-%m-%dT%H:%M:%S"),
        "l0_only": args.l0_only,
        "mapping_used": os.path.basename(mapping_path),
        "osc_messages_captured": osc_total_msgs,
        "screenshot": screen_name,
        "summary": counts,
        "total_cases": len(results),
        "results": results,
    }
    os.makedirs(RESULTS_DIR, exist_ok=True)
    out_path = os.path.join(RESULTS_DIR, f"{run_id}.json")
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(report, f, indent=2)

    print(f"Run {run_id}: total={len(results)} | {counts} | osc_msgs={osc_total_msgs} | saved={out_path}")
    for r in results:
        if r["status"] == "FAIL":
            print(f"  FAIL {r['id']} ({r['control']}): {r['evidence']}")
    sys.exit(0 if counts["FAIL"] == 0 else 1)


if __name__ == "__main__":
    main()
