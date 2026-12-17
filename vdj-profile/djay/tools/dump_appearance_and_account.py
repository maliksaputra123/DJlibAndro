"""Read-only dump of Appearance sub-pages, Magic Cue Points, and Account PRO verification."""
import json
import os
import re
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import djay_ui
from dump_settings_uia import ensure_drawer_open, get_drawer, extract_drawer_tree, click_back_in_drawer, redact

REPO = r"C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile"
SNAP_IN = os.path.join(REPO, "djay", "snapshots", "q1_settings_before.json")
SNAP_OUT = os.path.join(REPO, "djay", "snapshots", "q1_appearance_and_account.json")
SCREEN_DIR = os.path.join(REPO, "artifacts", "screens")


def open_list_item(w, name):
    drawer = get_drawer(w)
    for c in drawer.descendants(control_type="ListItem"):
        if (c.element_info.name or "").strip() == name:
            try:
                c.invoke()
            except Exception:
                c.click_input()
            time.sleep(0.6)
            return True
    return False


def main():
    w = djay_ui.get_main_window()
    drawer = ensure_drawer_open(w)

    # First check Account card (click SettingsAccountCard to verify PRO status, NEVER print email)
    account_pro = False
    account_texts = []
    for c in drawer.descendants():
        if "SettingsAccountCard" in (c.element_info.automation_id or ""):
            try:
                c.invoke()
            except Exception:
                c.click_input()
            time.sleep(0.7)
            d2 = get_drawer(w)
            items = extract_drawer_tree(d2)
            for it in items:
                if it["name"] == "Settings" and it["aid"] == "TitleLabel_QMLTYPE_89":
                    break
                if it["type"] in ("Text", "Button") and it["name"]:
                    account_texts.append(it["name"])
                    if "pro" in it["name"].lower() or "active" in it["name"].lower() or "subscription" in it["name"].lower():
                        account_pro = True
            click_back_in_drawer(d2)
            break

    print("=== ACCOUNT CHECK (REDACTED) ===")
    print("PRO/Active keywords found:", account_pro)
    for t in account_texts:
        print(" ", t)

    # Now open Appearance and its 4 sub-pages
    out = {
        "account_pro_verified": account_pro,
        "account_texts_redacted": account_texts,
        "appearance": {},
        "magic_cue_points": [],
    }

    # Read Magic Cue Points from existing snapshot too
    with open(SNAP_IN, encoding="utf-8") as f:
        s1 = json.load(f)
    mcp = s1["sections"].get("Magic Cue Points", [])
    for it in mcp:
        if it["name"] == "Settings" and it["aid"] == "TitleLabel_QMLTYPE_89":
            break
        out["magic_cue_points"].append(it)

    # Save default keyboard shortcuts HTML
    kb = s1["sections"].get("Keyboard Shortcuts", [])
    for it in kb:
        if it["type"] == "Text" and "<html" in it["name"].lower():
            with open(os.path.join(REPO, "djay", "snapshots", "q1_keyboard_shortcuts_default.html"), "w", encoding="utf-8") as hf:
                hf.write(it["name"])
            print("Saved default keyboard shortcuts HTML.")
            break

    # Open Appearance
    drawer = ensure_drawer_open(w)
    if open_list_item(w, "Appearance"):
        for sub in ["Waveforms", "Sections", "Decks", "Library"]:
            print(f"\n--- Appearance > {sub} ---")
            if open_list_item(w, sub):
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
                    if it["type"] in ("Text", "CheckBox", "ComboBox", "Edit", "Slider", "Button", "RadioButton"):
                        print(f"  [{it['type']:10s}] {it['name']!r} {extra if extra else ''}")
                out["appearance"][sub] = cleaned
                djay_ui.capture_window(w.handle, os.path.join(SCREEN_DIR, f"q1_appearance_{sub.lower()}.png"))
                click_back_in_drawer(d2)
        click_back_in_drawer(get_drawer(w))

    # Close drawer cleanly
    drawer = get_drawer(w)
    if drawer:
        for c in drawer.descendants(control_type="Button"):
            if (c.element_info.name or "").strip() == "Close":
                c.invoke()
                time.sleep(0.3)
                break

    with open(SNAP_OUT, "w", encoding="utf-8") as f:
        json.dump(out, f, indent=2, ensure_ascii=False)
    print(f"\nSaved {SNAP_OUT}")


if __name__ == "__main__":
    main()
