"""Cleanly dump Magic Cue Points and Appearance > Sections/Decks/Library."""
import json
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import djay_ui
from dump_settings_uia import ensure_drawer_open, get_drawer, extract_drawer_tree

REPO = r"C:\08_VIBECODE_PROJECT\rekorbox to virtual dj"
SNAP_IN = os.path.join(REPO, "djay", "snapshots", "q1_appearance_and_account.json")
SNAP_OUT = os.path.join(REPO, "djay", "snapshots", "q1_appearance_full.json")
SCREEN_DIR = os.path.join(REPO, "artifacts", "screens")


def open_list_item_top_visible(w, name):
    """Click the first visible ListItem in Drawer whose rect is inside the drawer top half."""
    drawer = get_drawer(w)
    candidates = []
    for c in drawer.descendants(control_type="ListItem"):
        if (c.element_info.name or "").strip() == name:
            r = c.element_info.rectangle
            candidates.append((r.top if r else 9999, c))
    if not candidates:
        return False
    # Pick the topmost candidate (Appearance sub-items are at top of subpage!)
    candidates.sort(key=lambda x: x[0])
    ctrl = candidates[0][1]
    try:
        ctrl.invoke()
    except Exception:
        ctrl.click_input()
    time.sleep(0.6)
    return True


def go_back_subpage(w):
    drawer = get_drawer(w)
    for c in drawer.descendants(control_type="Button"):
        if (c.element_info.name or "") == "\ue72b":
            c.invoke()
            time.sleep(0.5)
            return True
    return False


def main():
    with open(SNAP_IN, encoding="utf-8") as f:
        s = json.load(f)
    print("=== Magic Cue Points ===")
    for it in s["magic_cue_points"]:
        extra = {k: v for k, v in it.items() if k in ("toggle", "value", "selected")}
        if it["type"] in ("Text", "CheckBox", "ComboBox", "Edit", "Slider", "Button"):
            print(f"  [{it['type']:10s}] {it['name']!r} {extra if extra else ''}")

    w = djay_ui.get_main_window()
    ensure_drawer_open(w)
    # Make sure we are at Settings root
    for _ in range(3):
        if not go_back_subpage(w):
            break

    open_list_item_top_visible(w, "Appearance")
    res = {"Waveforms": s["appearance"].get("Waveforms", [])}
    for sub in ["Sections", "Decks", "Library"]:
        print(f"\n=== Appearance > {sub} ===")
        if open_list_item_top_visible(w, sub):
            d2 = get_drawer(w)
            items = extract_drawer_tree(d2)
            cleaned = []
            for it in items:
                if it["name"] == "Appearance" and it["aid"] == "TitleLabel_QMLTYPE_89":
                    break
                if it["name"] == "Settings" and it["aid"] == "TitleLabel_QMLTYPE_89":
                    break
                cleaned.append(it)
                extra = {k: v for k, v in it.items() if k in ("toggle", "value", "selected")}
                if it["type"] in ("Text", "CheckBox", "ComboBox", "Edit", "Slider", "Button"):
                    print(f"  [{it['type']:10s}] {it['name']!r} {extra if extra else ''}")
            res[sub] = cleaned
            djay_ui.capture_window(w.handle, os.path.join(SCREEN_DIR, f"q1_appearance_{sub.lower()}.png"))
            go_back_subpage(w)

    # Close drawer
    drawer = get_drawer(w)
    if drawer:
        for c in drawer.descendants(control_type="Button"):
            if (c.element_info.name or "").strip() == "Close":
                c.invoke()
                time.sleep(0.3)
                break

    with open(SNAP_OUT, "w", encoding="utf-8") as f:
        json.dump(res, f, indent=2, ensure_ascii=False)
    print(f"\nSaved {SNAP_OUT}")


if __name__ == "__main__":
    main()
