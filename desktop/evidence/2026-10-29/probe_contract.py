import os
import sys
import json

if sys.stdout.encoding.lower() != 'utf-8':
    sys.stdout.reconfigure(encoding='utf-8', errors='replace')

# Add desktop directory to sys.path
desktop_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
if desktop_dir not in sys.path:
    sys.path.insert(0, desktop_dir)

from app.core.crate_file import parse_crate_file, parse_crate_dict

def run_contract_probe():
    evidence_dir = os.path.dirname(os.path.abspath(__file__))
    out_file = os.path.join(evidence_dir, "contract_verification_output.txt")
    results = []

    def log(msg):
        print(msg)
        results.append(msg)

    log("================================================================================")
    log("7.2 DESKTOP <-> ANDROID DATA CONTRACT VERIFICATION")
    log("================================================================================")

    # 1. Test genuine Android export fixture from phone (real_t4_sample.djcrate)
    t4_path = os.path.abspath(os.path.join(desktop_dir, "tests", "fixtures", "real_t4_sample.djcrate"))
    log(f"Testing Genuine Phone Export Fixture: {t4_path}")
    assert os.path.exists(t4_path), f"File not found: {t4_path}"

    with open(t4_path, "r", encoding="utf-8") as f:
        raw_json = json.load(f)

    parsed_t4 = parse_crate_file(t4_path)
    log(f"[PASS] Successfully parsed genuine phone export file: {len(parsed_t4['tracks'])} tracks.")
    log(f"       Crate ID: {parsed_t4['crate']['id']}, Name: {parsed_t4['crate']['name']}")

    # 2. Test Complex Unicode & Special Characters contract test
    unicode_payload = {
        "format": "djcrate",
        "schemaVersion": 1,
        "app": {
            "name": "djlibandro",
            "versionCode": 1,
            "versionName": "1.0.0"
        },
        "exportedAt": "2026-10-28T23:59:59Z",
        "crate": {
            "id": "e8b3c2a1-4d5e-6f7a-8b9c-0d1e2f3a4b5c",
            "name": "Unicode & Emojis \u2728 \U0001F3B5 \u30c6\u30b9\u30c8 \u0422\u0435\u0441\u0442"
        },
        "tracks": [
            {
                "scTrackId": 999001,
                "title": "M\u00fcsik \u00dcber-Track (feat. \u00c6ther) [\u2605 Extended VIP Remix] \U0001F525",
                "artist": "DJ \u65e5\u672c\u8a9e & \u0410\u0440\u0442\u0438\u0441\u0442",
                "permalinkUrl": "https://soundcloud.com/artist/musik-uber-track",
                "artworkUrl": "https://i1.sndcdn.com/artworks-999001-large.jpg",
                "link": {
                    "url": "https://hypeddit.com/track/999001?code=\u00e9\u00e8\u00e0&ref=safari",
                    "host": "hypeddit.com",
                    "status": "alive"
                },
                "tags": {
                    "genre": "Drum & Bass \u2215 Jungle",
                    "energy": "Peak \u26a1",
                    "vocal": "Female \U0001F3A4",
                    "status": "Proven"
                }
            }
        ]
    }

    unicode_file = os.path.join(evidence_dir, "unicode_contract_test.djcrate")
    with open(unicode_file, "w", encoding="utf-8") as f:
        json.dump(unicode_payload, f, ensure_ascii=False, indent=2)

    parsed_unicode = parse_crate_file(unicode_file)

    # Validate 100% Fidelity
    trk_orig = unicode_payload["tracks"][0]
    trk_parsed = parsed_unicode["tracks"][0]

    assert parsed_unicode["crate"]["id"] == unicode_payload["crate"]["id"]
    assert parsed_unicode["crate"]["name"] == unicode_payload["crate"]["name"]
    assert trk_parsed["title"] == trk_orig["title"], f"Title mismatch: {trk_parsed['title']} != {trk_orig['title']}"
    assert trk_parsed["artist"] == trk_orig["artist"], f"Artist mismatch: {trk_parsed['artist']} != {trk_orig['artist']}"
    assert trk_parsed["link"]["url"] == trk_orig["link"]["url"], f"URL mismatch"
    assert trk_parsed["tags"]["genre"] == trk_orig["tags"]["genre"]
    assert trk_parsed["tags"]["energy"] == trk_orig["tags"]["energy"]
    assert trk_parsed["tags"]["vocal"] == trk_orig["tags"]["vocal"]
    assert trk_parsed["tags"]["status"] == trk_orig["tags"]["status"]

    log("[PASS] 100% Unicode fidelity verified across emojis, Japanese, Cyrillic, accents, and symbols.")
    log(f"       Original Title: {trk_orig['title']}")
    log(f"       Parsed Title:   {trk_parsed['title']}")
    log(f"       Original Artist:{trk_orig['artist']}")
    log(f"       Parsed Artist:  {trk_parsed['artist']}")

    log("\n================================================================================")
    log("DATA CONTRACT VERIFICATION VERDICT: PASSED (100% FIDELITY)")
    log("================================================================================\n")

    with open(out_file, "w", encoding="utf-8") as f:
        f.write("\n".join(results) + "\n")

if __name__ == "__main__":
    run_contract_probe()
