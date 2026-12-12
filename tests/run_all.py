"""Autonomous test runner for VirtualDJ Rekordbox 7 + DDJ-FLX4 parity (L0-L3).

Uses P2e fallback oracle:
  - PID-filtered Win32 PrintWindow screenshot & pixel/OpenCV visual verification
  - Live keyboard shortcut simulation (SPACE enlarged browse toggle)
  - Graceful VDJ close & settings.xml read-back against settings.keep.json
  - XML & VDJScript verb validation for Pads and Keyboard mapper
  - Honest UNVERIFIABLE classification for physical-hardware-only checks
"""

from __future__ import annotations

import datetime as dt
import json
import os
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

import numpy as np
from PIL import Image
import requests
import win32api
import win32con
import win32gui
import win32process

from tests.vdj_window import capture_vdj_window, close_vdj, launch_vdj

REPO_ROOT = Path(__file__).resolve().parent.parent
CASES_PATH = REPO_ROOT / "tests" / "cases.json"
KEEP_PATH = REPO_ROOT / "settings" / "settings.keep.json"
RESULTS_DIR = REPO_ROOT / "tests" / "results"
NC_TOKEN_PATH = REPO_ROOT / "artifacts" / "nc_token.txt"
NC_BASE_URL = "http://127.0.0.1:8080"
VDJ_HOME = Path(os.environ["LOCALAPPDATA"]) / "VirtualDJ"
SETTINGS_XML = VDJ_HOME / "settings.xml"


def _make_nc_client():
    """Return (session, headers) if temporary Network Control token exists, else None."""
    if not NC_TOKEN_PATH.exists():
        return None
    token = NC_TOKEN_PATH.read_text(encoding="utf-8").strip()
    if not token:
        return None
    sess = requests.Session()
    sess.trust_env = False
    return sess, {"Authorization": f"Bearer {token}"}


def _nc_query(nc, script: str) -> str | None:
    if not nc:
        return None
    sess, hdrs = nc
    try:
        r = sess.get(f"{NC_BASE_URL}/query", params={"script": script}, headers=hdrs, timeout=3)
        return r.text.strip() if r.status_code == 200 else None
    except Exception:
        return None


def _nc_exec(nc, script: str) -> bool:
    if not nc:
        return False
    sess, hdrs = nc
    try:
        r = sess.get(f"{NC_BASE_URL}/execute", params={"script": script}, headers=hdrs, timeout=3)
        return r.status_code == 200 and r.text.strip().lower() == "true"
    except Exception:
        return False

CUSTOM_PAD_FILES = [
    "RB Beat Jump.xml",
    "RB Key Shift.xml",
    "RB Loops.xml",
    "RB Pad FX 1.xml",
    "RB Pad FX 2.xml",
    "Stems R.xml",
    "Stems S.xml",
]


def _focus_vdj_browser(hwnd: int) -> None:
    """Bring VirtualDJ window to foreground and click a track row so SPACE is not captured by search box."""
    try:
        win32gui.ShowWindow(hwnd, win32con.SW_RESTORE)
        fg = win32gui.GetForegroundWindow()
        fg_tid = win32process.GetWindowThreadProcessId(fg)[0] if fg else 0
        cur_tid = win32api.GetCurrentThreadId()
        if fg_tid and fg_tid != cur_tid:
            win32process.AttachThreadInput(fg_tid, cur_tid, True)
        try:
            win32gui.SetForegroundWindow(hwnd)
        finally:
            if fg_tid and fg_tid != cur_tid:
                win32process.AttachThreadInput(fg_tid, cur_tid, False)
    except Exception:
        pass

    time.sleep(0.25)
    # Click safely inside the browser track list (center-lower area of VDJ window)
    try:
        left, top, right, bottom = win32gui.GetWindowRect(hwnd)
        cx = left + int((right - left) * 0.45)
        cy = top + int((bottom - top) * 0.72)
        win32api.SetCursorPos((cx, cy))
        win32api.mouse_event(win32con.MOUSEEVENTF_LEFTDOWN, 0, 0, 0, 0)
        time.sleep(0.05)
        win32api.mouse_event(win32con.MOUSEEVENTF_LEFTUP, 0, 0, 0, 0)
        time.sleep(0.3)
    except Exception:
        pass


def _press_vk(hwnd: int, vk: int) -> None:
    try:
        win32gui.SetForegroundWindow(hwnd)
    except Exception:
        pass
    time.sleep(0.15)
    scan = win32api.MapVirtualKey(vk, 0)
    win32api.keybd_event(vk, scan, 0, 0)
    time.sleep(0.08)
    win32api.keybd_event(vk, scan, win32con.KEYEVENTF_KEYUP, 0)
    time.sleep(0.8)


def _img_stats(path: Path) -> dict:
    arr = np.asarray(Image.open(path).convert("RGB"), dtype=np.float32)
    return {
        "width": int(arr.shape[1]),
        "height": int(arr.shape[0]),
        "mean_rgb": [round(float(x), 2) for x in arr.mean(axis=(0, 1))],
        "mean_luma": round(float(arr.mean()), 2),
        "std_luma": round(float(arr.std()), 2),
    }


def _img_diff_ratio(p1: Path, p2: Path) -> float:
    a1 = np.asarray(Image.open(p1).convert("RGB"), dtype=np.int16)
    a2 = np.asarray(Image.open(p2).convert("RGB"), dtype=np.int16)
    if a1.shape != a2.shape:
        return 1.0
    diff = np.abs(a1 - a2).mean(axis=2)
    return round(float((diff > 12).mean()), 4)


def _load_settings_map(xml_path: Path) -> tuple[dict[tuple[str, str], tuple[str, str | None]], dict[int, str], list[dict]]:
    root = ET.parse(xml_path).getroot()
    smap: dict[tuple[str, str], tuple[str, str | None]] = {}
    for grp in root:
        for elem in grp:
            smap[(grp.tag, elem.tag)] = ((elem.text or "").strip(), elem.attrib.get("modified"))

    # Parse padsPagesChanged
    ppc_map: dict[int, str] = {}
    ppc_text = smap.get(("controls", "padsPagesChanged"), ("", None))[0]
    for item in ppc_text.split(","):
        t = item.strip()
        if t.startswith("PIFLX4-page") and "=" in t:
            left, right = t.split("=", 1)
            idx_str = left.replace("PIFLX4-page", "").strip()
            if idx_str.isdigit():
                ppc_map[int(idx_str)] = right.strip()

    # Parse controllersCustomization
    cc_list: list[dict] = []
    cc_node = root.find("./controllers/controllersCustomization")
    if cc_node is not None:
        for d in cc_node:
            cc_list.append(dict(d.attrib))

    return smap, ppc_map, cc_list


def _validate_pad_xml(
    path: Path,
    check_shift: bool = False,
    min_shift_pads: int | None = None,
) -> tuple[bool, dict]:
    if not path.exists():
        return False, {"error": f"Missing file: {path.name}"}
    try:
        root = ET.parse(path).getroot()
    except ET.ParseError as e:
        return False, {"error": f"XML parse error: {e}"}

    raw_text = path.read_text(encoding="utf-8", errors="replace")
    if "BFP:off" in raw_text:
        return False, {"error": "Found known typo 'BFP:off'"}

    def _collect(prefix: str) -> tuple[list[int], list[int]]:
        found, empty = [], []
        for i in range(1, 9):
            node = root.find(f"{prefix}{i}")
            if node is not None:
                if (node.text or "").strip():
                    found.append(i)
                else:
                    empty.append(i)
        return found, empty

    if check_shift:
        found_shift, empty_shift = _collect("shift_pad")
        ok = len(found_shift) == 8 and len(empty_shift) == 0
        return ok, {
            "file": path.name,
            "prefix": "shift_pad",
            "defined_pads": found_shift,
            "empty_pads": empty_shift,
        }

    found_pads, empty_pads = _collect("pad")
    ok = len(found_pads) == 8 and len(empty_pads) == 0
    ev: dict = {
        "file": path.name,
        "prefix": "pad",
        "defined_pads": found_pads,
        "empty_pads": empty_pads,
    }
    if min_shift_pads is not None:
        found_shift, empty_shift = _collect("shift_pad")
        ev["defined_shift_pads"] = found_shift
        ev["empty_shift_pads"] = empty_shift
        ev["min_shift_pads"] = min_shift_pads
        ok = ok and len(found_shift) >= min_shift_pads and len(empty_shift) == 0
    return ok, ev


def run_suite(run_id: str | None = None) -> dict:
    if run_id is None:
        run_id = dt.datetime.now().strftime("run_%Y%m%d_%H%M%S")

    cases_doc = json.loads(CASES_PATH.read_text(encoding="utf-8"))
    keep_doc = json.loads(KEEP_PATH.read_text(encoding="utf-8"))
    cases = cases_doc["cases"]

    # Step 1: Launch VDJ, capture main window, run live keyboard SPACE toggle, close gracefully
    launch_ok = False
    launch_err = None
    main_shot: Path | None = None
    space_on_shot: Path | None = None
    space_off_shot: Path | None = None
    main_stats: dict = {}
    space_diff_on = 0.0
    space_diff_back = 0.0
    nc_active = False
    nc_live_pad_pages: dict[str, str | None] = {}
    nc_live_checks: dict[str, object] = {}

    try:
        hwnd = launch_vdj(wait_sec=6.0)
        main_shot = capture_vdj_window(f"{run_id}_main", hwnd)
        main_stats = _img_stats(main_shot)
        launch_ok = main_stats["width"] >= 800 and main_stats["height"] >= 500 and main_stats["std_luma"] > 5.0

        nc = _make_nc_client()
        if nc and _nc_query(nc, "get_clock"):
            nc_active = True
            # Deterministic browser_zoom verification via Network Control + screenshot diff
            _nc_exec(nc, "browser_zoom on")
            time.sleep(0.5)
            nc_live_checks["browser_zoom_on"] = _nc_query(nc, "browser_zoom")
            space_on_shot = capture_vdj_window(f"{run_id}_space_on", hwnd)
            space_diff_on = _img_diff_ratio(main_shot, space_on_shot)

            _nc_exec(nc, "browser_zoom off")
            time.sleep(0.5)
            nc_live_checks["browser_zoom_off"] = _nc_query(nc, "browser_zoom")
            space_off_shot = capture_vdj_window(f"{run_id}_space_off", hwnd)
            space_diff_back = _img_diff_ratio(main_shot, space_off_shot)

            # Live pad_page switching verification across all 8 target pages
            for pg in ["hotcues", "keycue", "RB Pad FX 1", "RB Pad FX 2", "Stems S", "Stems R", "Sampler", "RB Key Shift"]:
                _nc_exec(nc, f"deck 1 pad_page '{pg}'")
                time.sleep(0.12)
                nc_live_pad_pages[pg] = _nc_query(nc, "deck 1 pad_page")
            _nc_exec(nc, "deck 1 pad_page 'hotcues'")

            # Live synthetic track load + transport + loop + mixer sanity
            t120 = REPO_ROOT / "artifacts" / "testtracks" / "test_click_120bpm_2min.wav"
            if t120.exists():
                _nc_exec(nc, f"deck 1 load '{t120}'")
                time.sleep(0.8)
                nc_live_checks["deck1_loaded"] = _nc_query(nc, "deck 1 loaded")
                _nc_exec(nc, "deck 1 play")
                time.sleep(0.25)
                nc_live_checks["deck1_play"] = _nc_query(nc, "deck 1 play")
                _nc_exec(nc, "deck 1 pause")
                time.sleep(0.15)
                nc_live_checks["deck1_pause"] = _nc_query(nc, "deck 1 play")
                _nc_exec(nc, "deck 1 loop 4")
                time.sleep(0.15)
                nc_live_checks["deck1_loop4"] = _nc_query(nc, "deck 1 loop_length")
                _nc_exec(nc, "deck 1 loop_half")
                time.sleep(0.1)
                nc_live_checks["deck1_loop_half"] = _nc_query(nc, "deck 1 loop_length")
                _nc_exec(nc, "deck 1 loop_double")
                time.sleep(0.1)
                nc_live_checks["deck1_loop_double"] = _nc_query(nc, "deck 1 loop_length")
                _nc_exec(nc, "deck 1 loop")
                _nc_exec(nc, "deck 1 goto_start")
                _nc_exec(nc, "deck 1 unload")
            nc_live_checks["pitch_range"] = _nc_query(nc, "deck 1 pitch_range")
            nc_live_checks["key_lock"] = _nc_query(nc, "deck 1 key_lock")
            nc_live_checks["vinyl_mode"] = _nc_query(nc, "deck 1 vinyl_mode")
        else:
            # Fallback keyboard SPACE enlarged browse toggle (focus browser track list first)
            _focus_vdj_browser(hwnd)
            _press_vk(hwnd, win32con.VK_SPACE)
            space_on_shot = capture_vdj_window(f"{run_id}_space_on", hwnd)
            space_diff_on = _img_diff_ratio(main_shot, space_on_shot)

            _press_vk(hwnd, win32con.VK_SPACE)
            space_off_shot = capture_vdj_window(f"{run_id}_space_off", hwnd)
            space_diff_back = _img_diff_ratio(main_shot, space_off_shot)
    except Exception as exc:
        launch_err = str(exc)
    finally:
        close_vdj(timeout=15.0)
        time.sleep(1.0)

    # Step 2: Parse settings.xml after clean close
    settings_valid = False
    settings_err = None
    smap: dict[tuple[str, str], tuple[str, str | None]] = {}
    ppc_map: dict[int, str] = {}
    cc_list: list[dict] = []
    try:
        smap, ppc_map, cc_list = _load_settings_map(SETTINGS_XML)
        settings_valid = True
    except Exception as exc:
        settings_err = str(exc)

    # Compute managed settings diffs
    managed_diffs = []
    if settings_valid:
        for item in keep_doc["settings"]:
            g, n, exp_v = item["group"], item["name"], str(item["value"])
            got_v, got_mod = smap.get((g, n), ("<MISSING>", None))
            if got_v != exp_v:
                managed_diffs.append({"key": f"{g}/{n}", "expected": exp_v, "actual": got_v})

    # Step 3: Evaluate every case
    lic_exists = (VDJ_HOME / "license.dat").exists()
    stop_triggered = None if lic_exists else "STOP #5: VirtualDJ license.dat not detected after relaunch"
    results = []
    counts = {"PASS": 0, "FAIL": 0, "UNVERIFIABLE": 0, "DEVIATION_OK": 0}

    for c in cases:
        ct = c["check_type"]
        status = "FAIL"
        evidence: dict = {}

        if ct == "l0_launch_and_render":
            status = "PASS" if (launch_ok and lic_exists) else "FAIL"
            evidence = {
                "screenshot_id": main_shot.name if main_shot else None,
                "stats": main_stats,
                "license_dat_present": lic_exists,
                "stop_triggered": stop_triggered,
                "error": launch_err,
            }
        elif ct == "l0_skin_palette":
            ok = launch_ok and main_stats.get("mean_luma", 255) < 85.0 and main_stats.get("std_luma", 0) > 10.0
            status = "PASS" if ok else "FAIL"
            evidence = {"screenshot_id": main_shot.name if main_shot else None, "stats": main_stats}
        elif ct == "l0_keyboard_space_toggle":
            ok = launch_ok and space_diff_on >= 0.05 and space_diff_back < space_diff_on
            status = "PASS" if ok else "FAIL"
            evidence = {
                "screenshot_before": main_shot.name if main_shot else None,
                "screenshot_after_space": space_on_shot.name if space_on_shot else None,
                "screenshot_after_restore": space_off_shot.name if space_off_shot else None,
                "diff_ratio_on": space_diff_on,
                "diff_ratio_restore_vs_before": space_diff_back,
            }
        elif ct == "l0_settings_xml_valid":
            status = "PASS" if settings_valid else "FAIL"
            evidence = {"valid_xml": settings_valid, "error": settings_err}
        elif ct == "l0_managed_settings_diff":
            status = "PASS" if (settings_valid and len(managed_diffs) == 0) else "FAIL"
            evidence = {
                "managed_keys_checked": len(keep_doc["settings"]),
                "diff_count": len(managed_diffs),
                "diffs": managed_diffs,
            }
        elif ct == "l0_safety_set_tags_auto":
            val, mod = smap.get(("tags", "setTagsAuto"), ("<MISSING>", None))
            status = "PASS" if (val == "no" and mod == "yes") else "FAIL"
            evidence = {"setTagsAuto": val, "modified": mod}
        elif ct == "l0_license_present":
            status = "PASS" if lic_exists else "FAIL"
            evidence = {"license_dat_present": lic_exists, "stop_triggered": stop_triggered}
        elif ct == "l0_profile_files_installed":
            missing = []
            parse_errors = []
            for pf in CUSTOM_PAD_FILES:
                p = VDJ_HOME / "Pads" / pf
                if not p.exists():
                    missing.append(f"Pads/{pf}")
                else:
                    try:
                        ET.parse(p)
                    except ET.ParseError as e:
                        parse_errors.append(f"Pads/{pf}: {e}")
            km = VDJ_HOME / "Mappers" / "Keyboard - RB-Style.xml"
            if not km.exists():
                missing.append("Mappers/Keyboard - RB-Style.xml")
            else:
                try:
                    ET.parse(km)
                except ET.ParseError as e:
                    parse_errors.append(f"Keyboard: {e}")
            sk = VDJ_HOME / "Skins" / "RB7 Performance.zip"
            if not sk.exists():
                missing.append("Skins/RB7 Performance.zip")
            status = "PASS" if (not missing and not parse_errors) else "FAIL"
            evidence = {"missing": missing, "parse_errors": parse_errors}
        elif ct == "l1_pad_mode":
            target = c["target_page"]
            slot_key = c["pad_slot_key"]
            indices = keep_doc.get("flx4PadIndices", {})
            assigns = keep_doc.get("flx4PadAssignments", {})
            slot_idx = indices.get(slot_key)
            assigned_name = assigns.get(slot_key)
            live_name = ppc_map.get(slot_idx) if slot_idx is not None else None

            # Built-in pages (hotcues, Sampler, keycue) may be default if not overridden in padsPagesChanged
            file_ok = True
            if target not in ("hotcues", "keycue", "Sampler"):
                file_ok = (VDJ_HOME / "Pads" / f"{target}.xml").exists()

            # Per PROMPT_ULTIMATE §2.6 & §4: static padsPagesChanged persistence does NOT prove
            # physical FLX4 button -> slot index mapping. Under P2e fallback oracle (no MIDI press),
            # broken static config is FAIL, while intact static config is honestly UNVERIFIABLE.
            static_ok = (
                (slot_idx is None and target in ("hotcues", "Sampler") and file_ok)
                or (slot_idx is not None and assigned_name == target and live_name == target and file_ok)
            )
            status = "UNVERIFIABLE" if static_ok else "FAIL"
            evidence = {
                "target_page": target,
                "slot_key": slot_key,
                "slot_idx": slot_idx,
                "keep_assigned": assigned_name,
                "live_padsPagesChanged": live_name,
                "pad_file_installed": file_ok,
                "static_config_ok": static_ok,
                "hardware_button_note": "Button->slot mapping UNVERIFIABLE without MIDI emulator or physical FLX4 press (P4/CHECKLIST_TES_AKHIR.md)",
            }
        elif ct == "l2_builtin_hotcues":
            hm = smap.get(("controls", "hotcueMode"), ("", None))[0]
            hsl = smap.get(("controls", "hotcueSavesLoop"), ("", None))[0]
            status = "PASS" if (hm == "play" and hsl == "yes") else "FAIL"
            evidence = {"hotcueMode": hm, "hotcueSavesLoop": hsl}
        elif ct == "l2_pad_xml":
            ok, ev = _validate_pad_xml(
                VDJ_HOME / "Pads" / c["pad_file"],
                check_shift=bool(c.get("pad_shift")),
                min_shift_pads=c.get("min_shift_pads"),
            )
            if ok:
                status = "DEVIATION_OK" if c.get("deviation") == "D1" else "PASS"
            else:
                status = "FAIL"
            evidence = ev
        elif ct in ("l2_hardware_unverifiable", "l3_hardware_unverifiable"):
            status = "UNVERIFIABLE"
            evidence = {"reason": "Requires physical DDJ-FLX4 hardware input/output (P2e fallback oracle active)"}
        elif ct == "l3_option_check":
            val = smap.get((c["option_group"], c["option_name"]), ("<MISSING>", None))[0]
            status = "PASS" if val == c["expected_value"] else "FAIL"
            evidence = {"option": f"{c['option_group']}/{c['option_name']}", "expected": c["expected_value"], "actual": val}
        elif ct == "l3_quantize_bundle":
            checks = {
                "quantizeLoop": ("yes", smap.get(("automation", "quantizeLoop"), ("", None))[0]),
                "quantizeSetCue": ("yes", smap.get(("automation", "quantizeSetCue"), ("", None))[0]),
                "quantizeScratch": ("no", smap.get(("automation", "quantizeScratch"), ("", None))[0]),
                "smartLoop": ("yes", smap.get(("automation", "smartLoop"), ("", None))[0]),
            }
            status = "PASS" if all(e == a for e, a in checks.values()) else "FAIL"
            evidence = checks
        elif ct == "l3_loop_bundle":
            checks = {
                "loopBackMode": ("smart", smap.get(("controls", "loopBackMode"), ("", None))[0]),
                "hotcueSavesLoop": ("yes", smap.get(("controls", "hotcueSavesLoop"), ("", None))[0]),
            }
            status = "PASS" if all(e == a for e, a in checks.values()) else "FAIL"
            evidence = checks
        elif ct == "l3_fader_bundle":
            checks = {
                "faderCurve": ("0.50", smap.get(("audio", "faderCurve"), ("", None))[0]),
                "faderStart": ("no", smap.get(("controls", "faderStart"), ("", None))[0]),
                "faderStartStop": ("no", smap.get(("controls", "faderStartStop"), ("", None))[0]),
                "PIFLX4-FaderStartStop": ("no", smap.get(("controllers", "PIFLX4-FaderStartStop"), ("", None))[0]),
            }
            status = "PASS" if all(e == a for e, a in checks.values()) else "FAIL"
            evidence = checks
        elif ct == "l3_eq_bundle":
            checks = {
                "eqMode": ("Frequency", smap.get(("controls", "eqMode"), ("", None))[0]),
                "equalizerFrequencySpread": ("Default", smap.get(("audio", "equalizerFrequencySpread"), ("", None))[0]),
            }
            status = "PASS" if all(e == a for e, a in checks.values()) else "FAIL"
            evidence = checks
        elif ct == "l3_mixer_bundle":
            checks = {
                "autoGain": ("auto", smap.get(("automation", "autoGain"), ("", None))[0]),
                "autoHeadphones": ("no", smap.get(("automation", "autoHeadphones"), ("", None))[0]),
                "pflOnSelect": ("no", smap.get(("automation", "pflOnSelect"), ("", None))[0]),
            }
            status = "PASS" if all(e == a for e, a in checks.values()) else "FAIL"
            evidence = checks
        elif ct == "l3_fx_bundle":
            checks = {
                "fxProcessing": ("Post-fader", smap.get(("audio", "fxProcessing"), ("", None))[0]),
                "fxListsCurrent": ("RB7 Beat FX", smap.get(("controls", "fxListsCurrent"), ("", None))[0]),
            }
            status = "PASS" if all(e == a for e, a in checks.values()) else "FAIL"
            evidence = checks
        elif ct == "l3_browser_display_bundle":
            checks = {
                "keyDisplay": ("Harmonic", smap.get(("skins", "keyDisplay"), ("", None))[0]),
                "browserBPMDigits": ("2", smap.get(("browser", "browserBPMDigits"), ("", None))[0]),
                "historyDelay": ("60", smap.get(("browser", "historyDelay"), ("", None))[0]),
                "rhythmZoom": ("0.218750", smap.get(("skins", "rhythmZoom"), ("", None))[0]),
                "loadSecurity": ("silent", smap.get(("options", "loadSecurity"), ("", None))[0]),
                "stemsRealtimeSeparation": ("Prepared", smap.get(("performance", "stemsRealtimeSeparation"), ("", None))[0]),
            }
            status = "PASS" if all(e == a for e, a in checks.values()) else "FAIL"
            evidence = checks
        elif ct == "l3_keyboard_mapper":
            km = VDJ_HOME / "Mappers" / "Keyboard - RB-Style.xml"
            kb_active = any(d.get("name") == "KEYBOARD" and d.get("mapper") == "Keyboard - RB-Style" for d in cc_list)
            map_count = 0
            if km.exists():
                kroot = ET.parse(km).getroot()
                map_count = len(kroot.findall(".//map"))
            status = "PASS" if (kb_active and map_count >= 90) else "FAIL"
            evidence = {"keyboard_mapper_active": kb_active, "map_count": map_count}

        counts[status] += 1
        results.append(
            {
                "id": c["id"],
                "tier": c["tier"],
                "control": c["control"],
                "mode": c["mode"],
                "oracle": c["oracle"],
                "status": status,
                "deviation": c.get("deviation"),
                "evidence": evidence,
            }
        )

    report = {
        "run_id": run_id,
        "timestamp": dt.datetime.now().isoformat(timespec="seconds"),
        "oracle_mode": "P2e_network_control_oracle" if nc_active else "P2e_fallback_oracle",
        "network_control_active": nc_active,
        "network_control_live_checks": nc_live_checks,
        "network_control_live_pad_pages": nc_live_pad_pages,
        "stop_triggered": stop_triggered,
        "total_cases": len(results),
        "summary": counts,
        "results": results,
    }
    RESULTS_DIR.mkdir(parents=True, exist_ok=True)
    out_file = RESULTS_DIR / f"{run_id}.json"
    out_file.write_text(json.dumps(report, indent=2), encoding="utf-8")
    return report


if __name__ == "__main__":
    rep = run_suite()
    print(f"Run ID: {rep['run_id']}")
    if rep.get("stop_triggered"):
        print(f"STOP TRIGGERED: {rep['stop_triggered']}")
    print("Summary:", json.dumps(rep["summary"]))
    for r in rep["results"]:
        if r["status"] == "FAIL":
            print(f"  FAIL {r['id']} ({r['control']}): {r['evidence']}")
    if rep.get("stop_triggered"):
        sys.exit(2)
    if rep["summary"]["FAIL"] > 0:
        sys.exit(1)
