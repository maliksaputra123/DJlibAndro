"""Portable Settings applier for djay Pro (Windows) via UI Automation.

Reads djay/settings.desired.json, captures a before-snapshot, applies settings via UIA
(with read-back verification and window-only screenshots), or compares only with --dry-run.
"""
import argparse
import json
import os
import sys
import time

DJAY_DIR = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(DJAY_DIR)
TOOLS = os.path.join(DJAY_DIR, "tools")
sys.path.insert(0, TOOLS)

import djay_ui
from dump_settings_uia import ensure_drawer_open, get_drawer
from pywinauto.keyboard import send_keys

DESIRED_PATH = os.path.join(REPO, "djay", "settings.desired.json")
SNAP_DIR = os.path.join(REPO, "djay", "snapshots")
SCREEN_DIR = os.path.join(REPO, "artifacts", "screens")


def go_to_settings_root(w):
    ensure_drawer_open(w)
    for _ in range(5):
        drawer = get_drawer(w)
        # Check the first TitleLabel in the drawer
        title = None
        for c in drawer.descendants(control_type="Text"):
            if "TitleLabel" in (c.element_info.automation_id or ""):
                title = (c.element_info.name or "").strip()
                break
        if title == "Settings":
            return
        backed = False
        for c in drawer.descendants(control_type="Button"):
            if (c.element_info.name or "") == "\ue72b":
                c.invoke()
                time.sleep(0.5)
                backed = True
                break
        if not backed:
            # Close and reopen drawer cleanly
            close_drawer(w)
            ensure_drawer_open(w)
            return


def open_path(w, path_list):
    go_to_settings_root(w)
    for step in path_list:
        drawer = get_drawer(w)
        cands = []
        for c in drawer.descendants(control_type="ListItem"):
            if (c.element_info.name or "").strip() == step:
                r = c.element_info.rectangle
                cands.append((r.top if r else 9999, c))
        if not cands:
            raise RuntimeError(f"Settings section '{step}' not found for path {path_list}")
        cands.sort(key=lambda x: x[0])
        try:
            cands[0][1].invoke()
        except Exception:
            cands[0][1].click_input()
        time.sleep(0.6)


def close_drawer(w):
    drawer = get_drawer(w)
    if not drawer:
        return
    for c in drawer.descendants(control_type="Button"):
        if (c.element_info.name or "").strip() == "Close":
            c.invoke()
            time.sleep(0.3)
            return


def find_control_in_drawer(drawer, label: str, ctrl_type: str, after_heading: str = None):
    """Find the UIA control immediately following the Text label (optionally after a heading)."""
    descs = list(drawer.descendants())
    heading_seen = (after_heading is None)
    label_seen = False

    want_types = {
        "checkbox": ("CheckBox",),
        "combobox": ("ComboBox",),
        "combobox_nearest_12": ("ComboBox",),
        "edit_seconds": ("Spinner", "Edit"),
    }[ctrl_type]

    for c in descs:
        try:
            ei = c.element_info
            ct = ei.control_type
            nm = (ei.name or "").strip()
            aid = ei.automation_id or ""
        except Exception:
            continue

        # Stop before leaking into background root Settings list
        if ct == "Text" and nm == "Settings" and "TitleLabel" in aid:
            break

        if not heading_seen:
            if ct == "Text" and nm == after_heading:
                heading_seen = True
            continue

        if not label_seen:
            if ct == "Text" and nm == label:
                label_seen = True
            continue

        if ct in want_types:
            return c
    return None


def read_control_value(ctrl, ctrl_type: str):
    if ctrl_type == "checkbox":
        return ctrl.get_toggle_state()
    if ctrl_type in ("combobox", "combobox_nearest_12"):
        return (ctrl.element_info.name or "").strip()
    if ctrl_type == "edit_seconds":
        # If ctrl is Spinner, read its child Edit or RangeValue
        if ctrl.element_info.control_type == "Spinner":
            for ch in ctrl.descendants(control_type="Edit"):
                v = str(ch.get_value() or "").strip()
                if v:
                    return v
            try:
                return f"{int(ctrl.iface_range_value.CurrentValue)} seconds"
            except Exception:
                pass
        return str(ctrl.get_value() or "").strip()
    return None


def scroll_control_into_view(drawer, ctrl):
    """Scroll the Settings drawer down/up via mouse wheel if ctrl is outside drawer viewport."""
    import ctypes
    dr = drawer.element_info.rectangle
    cx = (dr.left + dr.right) // 2
    cy = (dr.top + dr.bottom) // 2
    for _ in range(12):
        cr = ctrl.element_info.rectangle
        if cr.top >= dr.top + 60 and cr.bottom <= dr.bottom - 20:
            return
        delta = -360 if cr.bottom > dr.bottom - 20 else 360
        ctypes.windll.user32.SetCursorPos(cx, cy)
        ctypes.windll.user32.mouse_event(0x0800, 0, 0, delta, 0)  # MOUSEEVENTF_WHEEL
        time.sleep(0.2)


def set_combobox(w, drawer, ctrl, target_candidates):
    """Click QML ComboBox to open popup and click the matching ListItem."""
    scroll_control_into_view(drawer, ctrl)
    ctrl.click_input()
    time.sleep(0.5)

    available = {}
    for c in w.descendants(control_type="ListItem"):
        try:
            nm = (c.element_info.name or "").strip()
            r = c.element_info.rectangle
            # Skip off-screen or zero-size items
            if nm and r and (r.right - r.left) > 10 and (r.bottom - r.top) > 10:
                if nm not in available:
                    available[nm] = c
        except Exception:
            continue

    chosen = None
    for cand in target_candidates:
        if cand in available:
            chosen = cand
            break
        for k in available:
            if k.lower() == cand.lower():
                chosen = k
                break
        if chosen:
            break

    if not chosen:
        # Click ComboBox again to dismiss popup without closing Drawer
        ctrl.click_input()
        time.sleep(0.3)
        return None, list(available.keys())

    item = available[chosen]
    try:
        item.click_input()
    except Exception:
        item.invoke()
    time.sleep(0.45)
    return chosen, list(available.keys())


def set_edit_seconds(drawer, ctrl, numeric_str: str):
    """Set QML Spinner/Edit to target integer seconds by clicking its +/- buttons (commits to backend)."""
    import ctypes, re
    scroll_control_into_view(drawer, ctrl)
    target = int(numeric_str)
    r = ctrl.element_info.rectangle
    plus_x = r.right - 14
    minus_x = r.left + 14
    cy = (r.top + r.bottom) // 2
    for _ in range(150):
        cur_str = read_control_value(ctrl, "edit_seconds") or "0"
        m = re.search(r"(\d+)", cur_str)
        cur = int(m.group(1)) if m else 0
        if cur == target:
            return
        x = plus_x if cur < target else minus_x
        ctypes.windll.user32.SetCursorPos(x, cy)
        ctypes.windll.user32.mouse_event(2, 0, 0, 0, 0)
        ctypes.windll.user32.mouse_event(4, 0, 0, 0, 0)
        time.sleep(0.08)


def run(dry_run: bool = False, desired_path: str = DESIRED_PATH):
    with open(desired_path, encoding="utf-8") as f:
        spec = json.load(f)

    w = djay_ui.get_main_window()
    if not w:
        raise RuntimeError("djay Pro window not found")
    w.set_focus()
    time.sleep(0.3)

    ts = time.strftime("%Y%m%d_%H%M%S")
    report = {
        "timestamp": ts,
        "dry_run": dry_run,
        "changes": [],
        "errors": [],
    }

    for sec in spec["sections"]:
        path_list = sec["path"]
        sec_key = " > ".join(path_list)
        print(f"\n=== {sec_key} ===")
        open_path(w, path_list)
        drawer = get_drawer(w)

        for item in sec["controls"]:
            label = item["label"]
            ctype = item["type"]
            heading = item.get("after_heading")
            ctrl = find_control_in_drawer(drawer, label, ctype, heading)
            if ctrl is None:
                msg = f"Control not found: {sec_key} > {label}"
                print("  ERROR:", msg)
                report["errors"].append(msg)
                continue

            before = read_control_value(ctrl, ctype)
            if ctype == "combobox_nearest_12":
                wanted_list = item["preferred"]
                already_ok = before in wanted_list[:1]  # Check if already top preference
                wanted_display = wanted_list[0]
            else:
                wanted = item["value"]
                wanted_list = [str(wanted)]
                already_ok = (before == wanted)
                wanted_display = wanted

            rec = {
                "section": sec_key,
                "label": label,
                "before": before,
                "wanted": wanted_display,
                "after": before,
                "status": "ALREADY_OK" if already_ok else ("WOULD_CHANGE" if dry_run else "PENDING"),
            }

            if not dry_run and not already_ok:
                if ctype == "checkbox":
                    try:
                        ctrl.toggle()
                    except Exception:
                        scroll_control_into_view(drawer, ctrl)
                        ctrl.click_input()
                    time.sleep(0.4)
                    # Re-find to read fresh state
                    drawer = get_drawer(w)
                    ctrl2 = find_control_in_drawer(drawer, label, ctype, heading)
                    rec["after"] = read_control_value(ctrl2, ctype) if ctrl2 else None
                    rec["status"] = "CHANGED_OK" if rec["after"] == wanted else "VERIFY_FAIL"

                elif ctype in ("combobox", "combobox_nearest_12"):
                    chosen, avail = set_combobox(w, drawer, ctrl, wanted_list)
                    drawer = get_drawer(w)
                    ctrl2 = find_control_in_drawer(drawer, label, ctype, heading)
                    rec["after"] = read_control_value(ctrl2, ctype) if ctrl2 else None
                    rec["chosen"] = chosen
                    if chosen and rec["after"] == chosen:
                        rec["status"] = "CHANGED_OK"
                    else:
                        rec["status"] = "VERIFY_FAIL"
                        rec["available_options"] = avail[:20]

                elif ctype == "edit_seconds":
                    set_edit_seconds(drawer, ctrl, item["numeric"])
                    drawer = get_drawer(w)
                    ctrl2 = find_control_in_drawer(drawer, label, ctype, heading)
                    rec["after"] = read_control_value(ctrl2, ctype) if ctrl2 else None
                    rec["status"] = "CHANGED_OK" if (rec["after"] and item["numeric"] in rec["after"]) else "VERIFY_FAIL"

            print(f"  {label:38s}: {before!r} -> {rec['after']!r} [{rec['status']}]")
            report["changes"].append(rec)

        if not dry_run:
            safe = "_".join(p.lower().replace(" ", "_") for p in path_list)
            djay_ui.capture_window(w.handle, os.path.join(SCREEN_DIR, f"q5_after_{safe}.png"))

    close_drawer(w)
    os.makedirs(SNAP_DIR, exist_ok=True)
    snap_out = os.path.join(SNAP_DIR, f"apply_settings_{'dry' if dry_run else 'live'}_{ts}.json")
    with open(snap_out, "w", encoding="utf-8") as f:
        json.dump(report, f, indent=2, ensure_ascii=False)
    print(f"\nReport saved: {snap_out}")
    fails = [c for c in report["changes"] if c["status"] == "VERIFY_FAIL"]
    return len(fails) == 0 and len(report["errors"]) == 0


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true", help="Compare only, do not modify Settings")
    ap.add_argument("--desired", default=DESIRED_PATH)
    args = ap.parse_args()
    ok = run(dry_run=args.dry_run, desired_path=args.desired)
    sys.exit(0 if ok else 1)
