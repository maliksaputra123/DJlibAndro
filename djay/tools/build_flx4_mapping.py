"""Build FLX4 RB7-Style.djayMidiMapping from the official built-in Pioneer DDJ-FLX4 mapping.

Preserves all 419 official controls, customClassName (PioneerDDJFLX4), padConfiguration,
userInfo (including physical dimensions), and LED outputs, with a distinct UUID so it sits
cleanly alongside (never overwriting) the built-in Pioneer DDJ-FLX4 mapping.
"""
import copy
import os
import plistlib
import shutil
import sys

TOOLS = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, TOOLS)
import parse_mapping

REPO = os.path.dirname(os.path.dirname(TOOLS))
REPO_OUT = os.path.join(REPO, "djay", "mappings", "FLX4 RB7-Style.djayMidiMapping")
USER_DIR = os.path.join(os.path.expandvars("%USERPROFILE%"), "Music", "djay", "MIDI Mappings")
USER_OUT = os.path.join(USER_DIR, "FLX4 RB7-Style.djayMidiMapping")
CUSTOM_UUID = "7F8D2B4E-9C1A-4F3E-B8A2-6E4C1D9F7045"


def main():
    src = parse_mapping.find_builtin_flx4_mapping()
    with open(src, "rb") as f:
        data = plistlib.load(f)

    out_data = copy.deepcopy(data)
    out_data["uuid"] = CUSTOM_UUID
    # Preserve built-in userInfo (such as controller dimensions) and add clean profile metadata
    user_info = dict(out_data.get("userInfo") or {})
    user_info.update({
        "profile": "FLX4 RB7-Style",
        "baseMapping": "Pioneer DDJ-FLX4 (built-in djay Pro 6.0.2)",
        "deviationD1": "Pad Mode for Stems = Beat Jump (Neural Mix Mute 1-4 / Solo 5-8)",
    })
    out_data["userInfo"] = user_info

    os.makedirs(os.path.dirname(REPO_OUT), exist_ok=True)
    with open(REPO_OUT, "wb") as f:
        plistlib.dump(out_data, f, fmt=plistlib.FMT_XML, sort_keys=False)

    os.makedirs(USER_DIR, exist_ok=True)
    shutil.copy2(REPO_OUT, USER_OUT)

    # Read-back parse verification
    parsed = parse_mapping.parse_mapping_file(REPO_OUT)
    assert parsed["controls_count"] == len(data["controls"]), "Control count mismatch!"
    assert len(parsed["outputs"]) == len(data.get("outputs", [])), "Outputs count mismatch!"
    print(f"Built & verified {REPO_OUT}")
    print(f"Installed copy to %USERPROFILE%\\Music\\djay\\MIDI Mappings\\FLX4 RB7-Style.djayMidiMapping")
    print(f"Controls: {parsed['controls_count']} | Outputs: {len(parsed['outputs'])} | UUID: {CUSTOM_UUID}")


if __name__ == "__main__":
    main()
