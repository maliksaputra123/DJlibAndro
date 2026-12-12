"""Format q1_settings_before.json into clean readable sections."""
import json
import os

REPO = r"C:\08_VIBECODE_PROJECT\rekorbox to virtual dj"
SNAP_PATH = os.path.join(REPO, "djay", "snapshots", "q1_settings_before.json")

with open(SNAP_PATH, encoding="utf-8") as f:
    d = json.load(f)

for sec, items in d["sections"].items():
    print(f"\n================ {sec} ================")
    if isinstance(items, dict):
        print(" ", items)
        continue
    for it in items:
        if it["name"] == "Settings" and it["aid"] == "TitleLabel_QMLTYPE_89":
            break
        extra = {k: v for k, v in it.items() if k in ("toggle", "value", "selected")}
        t = it["type"]
        if t in ("Text", "CheckBox", "ComboBox", "Edit", "Slider", "Button", "RadioButton", "ListItem"):
            nm = it["name"]
            if len(nm) > 140:
                nm = nm[:140] + f"... [len={len(nm)}]"
            print(f"  [{t:10s}] {nm!r} {extra if extra else ''}")
