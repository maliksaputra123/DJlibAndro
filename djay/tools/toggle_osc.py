"""Enable or disable OSC in djay Pro Settings > Advanced via UI Automation."""
import argparse
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import djay_ui
from dump_settings_uia import ensure_drawer_open, get_drawer


def set_osc(enable: bool) -> bool:
    w = djay_ui.get_main_window()
    if not w:
        raise RuntimeError("djay Pro window not found")
    drawer = ensure_drawer_open(w)

    # Go to root if in subpage
    for _ in range(3):
        backed = False
        for c in drawer.descendants(control_type="Button"):
            if (c.element_info.name or "") == "\ue72b":
                c.invoke()
                time.sleep(0.4)
                backed = True
                break
        if not backed:
            break

    # Open Advanced
    drawer = get_drawer(w)
    opened = False
    for c in drawer.descendants(control_type="ListItem"):
        if (c.element_info.name or "").strip() == "Advanced":
            try:
                c.invoke()
            except Exception:
                c.click_input()
            time.sleep(0.6)
            opened = True
            break
    if not opened:
        raise RuntimeError("Advanced section not found in Settings drawer")

    # Find Enable OSC CheckBox (the first CheckBox in Advanced page)
    drawer = get_drawer(w)
    cb = None
    for c in drawer.descendants():
        if c.element_info.control_type == "Text" and (c.element_info.name or "").strip() == "Settings":
            if "TitleLabel" in (c.element_info.automation_id or ""):
                break
        if c.element_info.control_type == "CheckBox":
            cb = c
            break
    if cb is None:
        raise RuntimeError("Enable OSC CheckBox not found")

    cur = cb.get_toggle_state()
    want = 1 if enable else 0
    if cur != want:
        try:
            cb.toggle()
        except Exception:
            cb.click_input()
        time.sleep(0.5)
    after = cb.get_toggle_state()

    # Close drawer
    for c in drawer.descendants(control_type="Button"):
        if (c.element_info.name or "").strip() == "Close":
            c.invoke()
            time.sleep(0.3)
            break

    print(f"OSC Enable: before={cur} -> after={after} (wanted={want})")
    return after == want


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("state", choices=["on", "off"])
    args = ap.parse_args()
    ok = set_osc(args.state == "on")
    sys.exit(0 if ok else 1)
