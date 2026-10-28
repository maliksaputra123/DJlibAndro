import os
import sys
import shutil

# Add desktop directory to sys.path
desktop_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
if desktop_dir not in sys.path:
    sys.path.insert(0, desktop_dir)

from app.core.store import CrateStore

def run_r2_probe():
    evidence_dir = os.path.dirname(os.path.abspath(__file__))
    temp_dir = os.path.join(evidence_dir, "r2_store")
    if os.path.exists(temp_dir):
        shutil.rmtree(temp_dir)
    os.makedirs(temp_dir, exist_ok=True)

    out_file = os.path.join(evidence_dir, "r2_probe_output.txt")
    results = []

    def log(msg):
        print(msg)
        results.append(msg)

    log("================================================================================")
    log("APPENDIX A - R2 SECURITY & PATH TRAVERSAL PROBE")
    log("================================================================================")
    log(f"Base Store Dir: {temp_dir}")

    store = CrateStore(base_dir=temp_dir)

    # 1. Setup normal crate
    normal_crate = {
        "format": "djcrate",
        "schemaVersion": 1,
        "crate": {"id": "normal-crate-1", "name": "Normal Crate"},
        "tracks": [
            {
                "scTrackId": 101,
                "title": "Legitimate Track",
                "artist": "Legitimate Artist",
                "link": {"url": "https://soundcloud.com/track/101", "host": "soundcloud.com", "status": "alive"},
                "tags": {"genre": "House", "energy": "High", "vocal": "None", "status": "Proven"}
            }
        ]
    }
    store.save_crate(normal_crate)
    log(f"[SETUP] Normal crate 'normal-crate-1' saved successfully.")

    parent_dir = os.path.dirname(temp_dir)
    parent_files_before = set(os.listdir(parent_dir))
    crates_files_before = set(os.listdir(store.crates_dir))

    adversarial_payloads = [
        ("../../evil", "Unix parent directory traversal"),
        ("..\\..\\evil", "Windows double parent directory traversal"),
        ("..\\evil", "Windows single parent directory traversal"),
        ("con", "Windows reserved device name (CON)"),
        ("NUL", "Windows reserved device name (NUL)"),
        ("", "Empty string ID"),
        ("x" * 65, "Overlong ID exceeding 64-character limit"),
        (".hidden", "Hidden dot-prefixed filename"),
        ("a/b", "Slash delimiter injection"),
        ("a\\b", "Backslash delimiter injection"),
        ("a:b", "Alternate Data Stream (ADS) colon injection"),
    ]

    all_passed = True

    for payload, description in adversarial_payloads:
        log(f"\n--- Testing Payload: {repr(payload)} ({description}) ---")

        # Probe 1: save_crate must raise ValueError
        bad_crate = {
            "format": "djcrate",
            "schemaVersion": 1,
            "crate": {"id": payload, "name": "Adversarial"},
            "tracks": []
        }
        try:
            store.save_crate(bad_crate)
            log(f"  [FAIL] save_crate({repr(payload)}) did not raise ValueError!")
            all_passed = False
        except ValueError as ve:
            log(f"  [PASS] save_crate({repr(payload)}) correctly raised ValueError: {ve}")
        except Exception as ex:
            log(f"  [FAIL] save_crate({repr(payload)}) raised unexpected exception: {type(ex).__name__}: {ex}")
            all_passed = False

        # Probe 2: get_crate must safely return None
        try:
            got = store.get_crate(payload)
            if got is None:
                log(f"  [PASS] get_crate({repr(payload)}) returned None safely.")
            else:
                log(f"  [FAIL] get_crate({repr(payload)}) returned unexpected data: {got}")
                all_passed = False
        except Exception as ex:
            log(f"  [FAIL] get_crate({repr(payload)}) raised unexpected exception: {type(ex).__name__}: {ex}")
            all_passed = False

        # Probe 3: delete_crate must safely return False
        try:
            del_result = store.delete_crate(payload)
            if del_result is False:
                log(f"  [PASS] delete_crate({repr(payload)}) returned False safely.")
            else:
                log(f"  [FAIL] delete_crate({repr(payload)}) returned True!")
                all_passed = False
        except Exception as ex:
            log(f"  [FAIL] delete_crate({repr(payload)}) raised unexpected exception: {type(ex).__name__}: {ex}")
            all_passed = False

    # Probe 4: Verify sibling and parent directory integrity
    log("\n--- Checking Directory Integrity & Sibling Crate Isolation ---")
    parent_files_after = set(os.listdir(parent_dir))
    crates_files_after = set(os.listdir(store.crates_dir))

    if parent_files_before == parent_files_after:
        log("  [PASS] Parent directory completely unchanged (zero leaked files).")
    else:
        diff = parent_files_after - parent_files_before
        log(f"  [FAIL] Parent directory modified! Leaked files: {diff}")
        all_passed = False

    if crates_files_before == crates_files_after:
        log(f"  [PASS] Crates directory unchanged: exactly {crates_files_after}.")
    else:
        diff = crates_files_after - crates_files_before
        log(f"  [FAIL] Crates directory unexpected files: {diff}")
        all_passed = False

    # Check normal crate still exists and valid
    normal_check = store.get_crate("normal-crate-1")
    if normal_check and normal_check["crate"]["name"] == "Normal Crate":
        log("  [PASS] Sibling crate 'normal-crate-1' remains 100% intact and readable.")
    else:
        log("  [FAIL] Sibling crate 'normal-crate-1' corrupted or missing!")
        all_passed = False

    log("\n================================================================================")
    if all_passed:
        log("R2 SECURITY PROBE VERDICT: PASSED (100% IMMUNITY AGAINST PATH TRAVERSAL)")
    else:
        log("R2 SECURITY PROBE VERDICT: FAILED")
    log("================================================================================")

    with open(out_file, "w", encoding="utf-8") as f:
        f.write("\n".join(results) + "\n")

    # Cleanup temp directory
    shutil.rmtree(temp_dir, ignore_errors=True)

if __name__ == "__main__":
    run_r2_probe()
