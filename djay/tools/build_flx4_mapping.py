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


STEM_ULTIMATE_NORMAL = {
    0x20: "instantFx4",                           # Pad 1: PAD4_PadFx1 (momentary FX 1)
    0x21: "unmixerGenericChannel4Active",         # Pad 2: ActivePartVocal (Mute/Unmute Vocal)
    0x22: "unmixerGenericChannel3Active",         # Pad 3: ActivePartInst (Mute/Unmute Harmonic/Inst)
    0x23: "unmixerGenericChannel1Active",         # Pad 4: ActivePartDrums (Mute/Unmute Drums)
    0x24: "instantFx8",                           # Pad 5: PAD8_PadFx1 (momentary FX 2)
    0x25: "padFxRouting.routingGenericChannel4",  # Pad 6: FXPartSelectVocalOn (Pad FX -> Vocal)
    0x26: "padFxRouting.routingGenericChannel3",  # Pad 7: FXPartSelectInstOn (Pad FX -> Harmonic/Inst)
    0x27: "padFxRouting.routingGenericChannel1",  # Pad 8: FXPartSelectDrumsOn (Pad FX -> Drums)
}

STEM_ULTIMATE_SHIFT = {
    0x20: "echoTransitionEffect",                 # Shift+Pad 1: Echo Out
    0x21: "unmixerGenericChannel4SoloExclusive",  # Shift+Pad 2: Solo Vocal
    0x22: "unmixerGenericChannel2Active",         # Shift+Pad 3: Mute/Unmute Bass (4-stem bonus)
    0x23: "unmixerGenericChannel1SoloExclusive",  # Shift+Pad 4: Solo Drums
    0x24: "brakeTransitionEffect",                # Shift+Pad 5: Brake Out
    0x25: "unmixerGenericChannel4ScheduleActive", # Shift+Pad 6: Scheduled Mute Vocal
    0x26: "padFxRouting.routingGenericChannel2",  # Shift+Pad 7: Pad FX -> Bass (4-stem bonus)
    0x27: "unmixerGenericChannel1ScheduleActive", # Shift+Pad 8: Scheduled Mute Drums
}


def apply_stem_ultimate_d1(controls):
    """Remap Beat Jump Neural Mix pads (0x20..0x27) to match reference/rekordbox/stem_ultimate.csv."""
    remapped = 0
    for ctrl in controls:
        if ctrl.get("condition") != "GlobalPadModeToReplaceWithNeuralMix == 10":
            continue
        d1 = ctrl.get("midiData")
        ch = ctrl.get("midiChannel")
        if d1 not in STEM_ULTIMATE_NORMAL:
            continue
        if ch == 7:
            ctrl["keyPath"] = f"turntable1.{STEM_ULTIMATE_NORMAL[d1]}"
            remapped += 1
        elif ch == 8:
            ctrl["keyPath"] = f"turntable1.{STEM_ULTIMATE_SHIFT[d1]}"
            remapped += 1
        elif ch == 9:
            ctrl["keyPath"] = f"turntable2.{STEM_ULTIMATE_NORMAL[d1]}"
            remapped += 1
        elif ch == 10:
            ctrl["keyPath"] = f"turntable2.{STEM_ULTIMATE_SHIFT[d1]}"
            remapped += 1
    assert remapped == 32, f"Expected 32 remapped D1 stem_ultimate entries (Deck 1+2 Normal+Shift), got {remapped}"
    return remapped


def main():
    src = parse_mapping.find_builtin_flx4_mapping()
    with open(src, "rb") as f:
        data = plistlib.load(f)

    out_data = copy.deepcopy(data)
    out_data["uuid"] = CUSTOM_UUID
    remapped = apply_stem_ultimate_d1(out_data["controls"])

    # Preserve built-in userInfo (such as controller dimensions) and add clean profile metadata
    user_info = dict(out_data.get("userInfo") or {})
    user_info.update({
        "profile": "FLX4 RB7-Style",
        "baseMapping": "Pioneer DDJ-FLX4 (built-in djay Pro 6.0.2)",
        "deviationD1": "Pad Mode for Stems = Beat Jump -> stem_ultimate.csv layout (Pad 1/5 InstantFX 4/8, Pad 2-4 Mute V/I/D, Pad 6-8 PadFX Routing V/I/D; Shift+Pad 3/7 Bass)",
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
    print(f"Controls: {parsed['controls_count']} | Remapped D1 stem_ultimate: {remapped} | Outputs: {len(parsed['outputs'])} | UUID: {CUSTOM_UUID}")


if __name__ == "__main__":
    main()
