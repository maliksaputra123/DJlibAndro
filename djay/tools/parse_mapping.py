"""Static parser for djay Pro .djayMidiMapping files (XML plist format).

Generates a complete table of MIDI (messageType/channel/data1) -> djay action (keyPath/controlType/flags)
plus padConfiguration pages and LED outputs.
"""
import argparse
import json
import os
import plistlib
import subprocess
import sys

MSG_TYPE_NAMES = {
    1: "Note",
    3: "CC",
    2: "PolyAftertouch",
    4: "ProgramChange",
    5: "ChannelPressure",
    6: "PitchBend",
}


def find_builtin_flx4_mapping() -> str:
    out = subprocess.check_output(
        ["powershell", "-NoProfile", "-Command",
         "(Get-AppxPackage 59BEBC1A.djay).InstallLocation"],
        text=True,
    ).strip()
    p = os.path.join(out, "Resources", "MIDI Mappings", "Pioneer DDJ-FLX4.djayMidiMapping")
    if not os.path.exists(p):
        raise FileNotFoundError(f"Built-in FLX4 mapping not found at {p}")
    return p


def parse_mapping_file(path: str) -> dict:
    with open(path, "rb") as f:
        data = plistlib.load(f)
    controls = []
    for idx, c in enumerate(data.get("controls", [])):
        mt = c.get("midiMessageType")
        ch = c.get("midiChannel")
        d1 = c.get("midiData")
        status_hex = None
        if mt == 1 and ch is not None:
            status_hex = f"0x{0x90 + ch:02X}"
        elif mt == 3 and ch is not None:
            status_hex = f"0x{0xB0 + ch:02X}"
        controls.append({
            "index": idx,
            "midiMessageType": MSG_TYPE_NAMES.get(mt, str(mt)),
            "statusHex": status_hex,
            "midiChannel": ch,
            "midiData": d1,
            "midiDataHex": f"0x{d1:02X}" if isinstance(d1, int) else None,
            "keyPath": c.get("keyPath", ""),
            "controlType": c.get("controlType", ""),
            "action": c.get("action", ""),
            "flipped": c.get("flipped", False),
            "midiMinValue": c.get("midiMinValue"),
            "midiMaxValue": c.get("midiMaxValue"),
            "raw": {k: v for k, v in c.items() if k not in (
                "midiMessageType", "midiChannel", "midiData", "keyPath",
                "controlType", "action", "flipped", "midiMinValue", "midiMaxValue"
            )},
        })
    return {
        "file": os.path.basename(path),
        "USBID": data.get("USBID"),
        "endpointName": data.get("endpointName", []),
        "customClassName": data.get("customClassName"),
        "version": data.get("version"),
        "schemeVersion": data.get("schemeVersion"),
        "controls_count": len(controls),
        "controls": controls,
        "padConfiguration": data.get("padConfiguration", []),
        "outputs": data.get("outputs", []),
    }


def main():
    ap = argparse.ArgumentParser(description="Parse djay Pro .djayMidiMapping plist")
    ap.add_argument("path", nargs="?", default=None, help="Path to .djayMidiMapping")
    ap.add_argument("--out-json", default=None, help="Write parsed JSON to file")
    args = ap.parse_args()
    path = args.path or find_builtin_flx4_mapping()
    parsed = parse_mapping_file(path)
    if args.out_json:
        os.makedirs(os.path.dirname(os.path.abspath(args.out_json)), exist_ok=True)
        with open(args.out_json, "w", encoding="utf-8") as f:
            json.dump(parsed, f, indent=2, default=str)
        print(f"Wrote {parsed['controls_count']} controls to {args.out_json}")
    else:
        print(f"File: {parsed['file']} | controls={parsed['controls_count']} | outputs={len(parsed['outputs'])} | padConfigs={len(parsed['padConfiguration'])}")
        print("Endpoints:", parsed["endpointName"])
        # Print unique keyPaths grouped by prefix
        kps = sorted({c["keyPath"] for c in parsed["controls"]})
        print(f"Unique keyPaths ({len(kps)}):")
        for kp in kps:
            print(" ", kp)


if __name__ == "__main__":
    main()
