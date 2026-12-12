"""Read-only dump of all djay Pro Settings sections via UI Automation."""
import json
import os
import re
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import djay_ui

REPO = r"C:\08_VIBECODE_PROJECT\rekorbox to virtual dj"
SNAP_PATH = os.path.join(REPO, "djay", "snapshots", "q1_settings_before.json")
SCREEN_DIR = os.path.join(REPO, "artifacts", "screens")

EMAIL_RE = re.compile(r"[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}")


def redact(s: str) -> str:
    if not s:
        return s
    return EMAIL_RE.sub("<EMAIL_REDACTED>", s)


def get_drawer(main_win):
    for c in main_win.descendants():
        try:
            if "Drawer" in (c.element_info.automation_id or "") and c.element_info.automation_id.endswith(".Drawer"):
                return c
        except Exception:
            continue
    return None


def ensure_drawer_open(main_win):
    drawer = get_drawer(main_win)
    if drawer is not None:
        return drawer
    btns = [c for c in main_win.descendants(control_type="Button") if c.element_info.name == "\ue700"]
    if not btns:
        raise RuntimeError("Menu button (\ue700) not found")
    btns[0].invoke()
    time.sleep(0.7)
    drawer = get_drawer(main_win)
    if drawer is None:
        raise RuntimeError("Settings Drawer did not open")
    return drawer


def extract_drawer_tree(drawer):
    """Extract structured controls from the Settings Drawer."""
    out = []
    for c in drawer.descendants():
        try:
            ei = c.element_info
            ct = ei.control_type
            name = redact((ei.name or "").strip())
            aid = (ei.automation_id or "").strip()
            r = ei.rectangle
            rect = [r.left, r.top, r.right, r.bottom] if r else None
            item = {"type": ct, "name": name, "aid": aid.split(".")[-1] if aid else "", "rect": rect}
            try:
                if ct in ("CheckBox", "RadioButton", "Button") and hasattr(c, "get_toggle_state"):
                    item["toggle"] = c.get_toggle_state()
            except Exception:
                pass
            try:
                if hasattr(c, "get_value"):
                    v = c.get_value()
                    if v is not None:
                        item["value"] = redact(str(v))
            except Exception:
                pass
            try:
                if hasattr(c, "selected_text"):
                    st = c.selected_text()
                    if st:
                        item["selected"] = redact(str(st))
            except Exception:
                pass
            try:
                if ct == "ListItem" and hasattr(c, "is_selected"):
                    item["is_selected"] = c.is_selected()
            except Exception:
                pass
            if name or "toggle" in item or "value" in item or "selected" in item:
                out.append(item)
        except Exception:
            continue
    return out


def click_back_in_drawer(drawer):
    for c in drawer.descendants(control_type="Button"):
        try:
            nm = c.element_info.name or ""
            aid = c.element_info.automation_id or ""
            if nm in ("Back", "\ue72b", "\ue76b", "\ue00e") or "Back" in aid or "ToolButton" in aid:
                r = c.element_info.rectangle
                if r and (r.right - r.left) < 80 and r.left < 820:
                    c.invoke()
                    time.sleep(0.5)
                    return True
        except Exception:
            continue
    return False


def main():
    w = djay_ui.get_main_window()
    if not w:
        raise RuntimeError("djay Pro window not found")
    drawer = ensure_drawer_open(w)

    # First dump root Settings menu (includes Account card + section list)
    root_items = extract_drawer_tree(drawer)
    print("=== ROOT SETTINGS DRAWER ===")
    sections = []
    for it in root_items:
        if it["type"] in ("Text", "ListItem", "Button"):
            print(f"  [{it['type']}] {it['name']!r} ({it['aid']}) rect={it['rect']}")
        if it["type"] == "ListItem" and it["name"]:
            sections.append(it["name"])

    # Capture root drawer (redacted? Don't save root if email is visible in screenshot; check first!)
    pro_detected = any("pro" in it["name"].lower() for it in root_items)
    print("PRO text in root drawer:", pro_detected)

    target_sections = [
        "Decks",
        "Mixer",
        "Magic Cue Points",
        "Library",
        "Appearance",
        "MIDI Devices",
        "Keyboard Shortcuts",
        "Advanced",
    ]
    result = {
        "captured_at": time.strftime("%Y-%m-%dT%H:%M:%S"),
        "pro_detected_in_drawer": pro_detected,
        "root_sections_found": sections,
        "sections": {},
    }

    for sec in target_sections:
        print(f"\n--- Opening section: {sec} ---")
        drawer = ensure_drawer_open(w)
        # Find ListItem for section
        target_ctrl = None
        for c in drawer.descendants(control_type="ListItem"):
            if (c.element_info.name or "").strip() == sec:
                target_ctrl = c
                break
        if target_ctrl is None:
            print(f"  Section '{sec}' not found in drawer! Trying scroll...")
            result["sections"][sec] = {"error": "not_found"}
            continue
        try:
            target_ctrl.invoke()
        except Exception:
            target_ctrl.click_input()
        time.sleep(0.7)

        drawer = get_drawer(w)
        items = extract_drawer_tree(drawer)
        result["sections"][sec] = items
        print(f"  Extracted {len(items)} controls from {sec}")
        for it in items:
            extra = {k: v for k, v in it.items() if k in ("toggle", "value", "selected")}
            if extra or it["type"] in ("Text", "ComboBox", "CheckBox", "Slider", "Button"):
                print(f"    [{it['type']}] {it['name']!r} {extra if extra else ''}")

        safe_name = sec.lower().replace(" ", "_")
        djay_ui.capture_window(w.handle, os.path.join(SCREEN_DIR, f"q1_{safe_name}.png"))

        # Go back to Settings root
        if not click_back_in_drawer(drawer):
            # fallback: press Escape or reopen
            from pywinauto.keyboard import send_keys
            send_keys("{ESC}")
            time.sleep(0.5)

    os.makedirs(os.path.dirname(SNAP_PATH), exist_ok=True)
    with open(SNAP_PATH, "w", encoding="utf-8") as f:
        json.dump(result, f, indent=2, ensure_ascii=False)
    print(f"\nSaved snapshot to {SNAP_PATH}")


if __name__ == "__main__":
    main()
