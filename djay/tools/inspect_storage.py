"""Read-only inspection of djay Pro storage (plist & built-in MIDI mapping)."""
import os
import plistlib
import glob

REDACT_WORDS = (
    "email", "user", "account", "token", "auth", "login", "session",
    "password", "receipt", "firebase", "cloud", "path", "dir", "file",
    "url", "recent", "history", "spotify", "tidal", "beatport", "apple",
    "soundcloud", "uuid", "device", "id", "name", "bookmark", "license",
    "subscription", "customer", "purchase"
)

def inspect_plist():
    p = os.path.expandvars(
        r"%LOCALAPPDATA%\Packages\59BEBC1A.djay_e3tqh12mt5rj6\LocalCache\Local\Algoriddim\djay\Preferences\com.algoriddim.djay-windows.plist"
    )
    if not os.path.exists(p):
        print("PLIST not found:", p)
        return
    with open(p, "rb") as f:
        hdr = f.read(16)
        f.seek(0)
        data = plistlib.load(f)
    print(f"=== PLIST ({len(data)} keys, header={hdr[:8]!r}) ===")
    for k in sorted(data.keys()):
        kl = k.lower()
        v = data[k]
        if any(w in kl for w in REDACT_WORDS):
            print(f"  {k}: <REDACTED:{type(v).__name__}>")
        elif isinstance(v, (bool, int, float)):
            print(f"  {k}: {v!r}")
        elif isinstance(v, str) and len(v) < 60:
            print(f"  {k}: {v!r}")
        else:
            n = len(v) if hasattr(v, "__len__") else "?"
            print(f"  {k}: <{type(v).__name__} len={n}>")

def inspect_mapping():
    matches = glob.glob(
        r"C:\Program Files\WindowsApps\59BEBC1A.djay_*\Resources\MIDI Mappings\Pioneer DDJ-FLX4.djayMidiMapping"
    )
    if not matches:
        print("Built-in FLX4 mapping not found")
        return
    p = matches[0]
    with open(p, "rb") as f:
        hdr = f.read(32)
        f.seek(0)
        d = plistlib.load(f)
    print(f"\n=== BUILT-IN FLX4 MAPPING ({os.path.basename(p)}, header={hdr[:16]!r}) ===")
    if isinstance(d, dict):
        for k, v in d.items():
            if isinstance(v, (list, dict, bytes)):
                print(f"  {k}: {type(v).__name__} len={len(v)}")
            else:
                print(f"  {k}: {v!r}")
        for k, v in d.items():
            if isinstance(v, list) and v:
                print(f"\n  Sample item from '{k}'[0]:")
                print("   ", v[0])
                if len(v) > 1:
                    print(f"  Sample item from '{k}'[1]:")
                    print("   ", v[1])
                break

if __name__ == "__main__":
    inspect_plist()
    inspect_mapping()
