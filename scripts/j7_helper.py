import subprocess
import datetime
import os
import sys

ADB = r"C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
SERIAL = "3300dae0968f937b"
LOG_PATH = r"_uji_adb\total_audit\2026-11-01\phy_j7\perintah_j7.log"

def run_j7(args):
    cmd_str = f"adb -s {SERIAL} " + " ".join(f'"{a}"' if " " in a else a for a in args)
    ts = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    with open(LOG_PATH, "a", encoding="utf-8") as lf:
        lf.write(f"[{ts}] {cmd_str}\n")
    
    full_cmd = [ADB, "-s", SERIAL] + args
    res = subprocess.run(full_cmd, capture_output=True, text=True)
    return res.returncode, res.stdout, res.stderr

if __name__ == "__main__":
    rc, stdout, stderr = run_j7(sys.argv[1:])
    if stdout:
        print(stdout, end="")
    if stderr:
        print(stderr, end="", file=sys.stderr)
    sys.exit(rc)
