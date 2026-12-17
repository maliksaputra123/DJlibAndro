"""Analyze built-in Pioneer DDJ-FLX4.djayMidiMapping for Deck 1, Mixer, Browse, FX, and Pad Modes."""
import json
import os

REPO = r"C:\08_VIBECODE_PROJECT\djlibandro\vdj-profile"
PARSED = os.path.join(REPO, "djay", "snapshots", "builtin_flx4_parsed.json")

with open(PARSED, encoding="utf-8") as f:
    d = json.load(f)

print("=== NON-PAD CONTROLS (Deck 1 / Mixer / Library / FX / App) ===")
for c in d["controls"]:
    ch = c["midiChannel"]
    kp = c["keyPath"]
    # Show Deck 1 (ch 0, 4, 7), Mixer/FX/Library (ch 6), or global
    if ch in (0, 4, 6):
        extra = {k: v for k, v in c["raw"].items() if k not in ("customAction",)}
        print(f"  ch={ch:2d} {c['midiMessageType']:4s} d1={c['midiDataHex']} ({c['midiData']:3d}) | {kp} | type={c['controlType']} flip={c['flipped']} {extra if extra else ''}")

print("\n=== DECK 1 PAD CHANNELS (ch 7 = Normal, ch 8 = Shift) ===")
for c in d["controls"]:
    ch = c["midiChannel"]
    if ch in (7, 8):
        kp = c["keyPath"]
        d1 = c["midiData"]
        # Group by block of 16
        if d1 % 16 in (0, 1, 2, 3, 4, 5, 6, 7):
            extra = {k: v for k, v in c["raw"].items()}
            print(f"  ch={ch:2d} {c['midiMessageType']:4s} d1={c['midiDataHex']} ({d1:3d}) | {kp} | type={c['controlType']} {extra if extra else ''}")
