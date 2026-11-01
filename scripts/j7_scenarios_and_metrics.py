import subprocess
import datetime
import os
import time

ADB = r"C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
SERIAL = "3300dae0968f937b"
LOG_PATH = r"_uji_adb\total_audit\2026-11-01\phy_j7\perintah_j7.log"
OUTPUT_DIR = r"_uji_adb\total_audit\2026-11-01\phy_j7"

def log_cmd(cmd_str):
    ts = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    with open(LOG_PATH, "a", encoding="utf-8") as lf:
        lf.write(f"[{ts}] {cmd_str}\n")

def run_adb(args, desc):
    log_cmd(f"adb -s {SERIAL} {desc}")
    full_cmd = [ADB, "-s", SERIAL] + args
    res = subprocess.run(full_cmd, capture_output=True, text=True)
    return res

def execute_scenario():
    print("1. Launching MainActivity on J7...")
    run_adb(["shell", "am", "start", "-n", "com.djlibandro/com.djlibandro.MainActivity"], "shell am start -n com.djlibandro/com.djlibandro.MainActivity")
    time.sleep(3)

    print("2. Resetting gfxinfo stats...")
    run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro", "reset"], "shell dumpsys gfxinfo com.djlibandro reset")
    time.sleep(1)

    # Tab bounds from earlier UI dump:
    # Inbox: [0, 1824][270, 1920] -> center (135, 1872)
    # Queue: [270, 1824][540, 1920] -> center (405, 1872)
    # Library: [540, 1824][810, 1920] -> center (675, 1872)
    # Crates: [810, 1824][1080, 1920] -> center (945, 1872)
    print("3. Navigating to Inbox tab...")
    run_adb(["shell", "input", "tap", "135", "1872"], "shell input tap 135 1872")
    time.sleep(2)

    print("4. Scrolling track list in Inbox...")
    run_adb(["shell", "input", "swipe", "540", "1200", "540", "600", "300"], "shell input swipe 540 1200 540 600 300")
    time.sleep(1)
    run_adb(["shell", "input", "swipe", "540", "600", "540", "1200", "300"], "shell input swipe 540 600 540 1200 300")
    time.sleep(1)

    print("5. Opening mini-player / expanding...")
    # Mini-player bar is above bottom nav (~ y=1700)
    run_adb(["shell", "input", "tap", "540", "1720"], "shell input tap 540 1720")
    time.sleep(2)

    print("6. Tapping shuffle button...")
    # Locate shuffle button or toggle in full player
    run_adb(["shell", "input", "tap", "200", "1500"], "shell input tap 200 1500")
    time.sleep(1)
    run_adb(["shell", "input", "tap", "200", "1500"], "shell input tap 200 1500")
    time.sleep(1)

    print("7. Collecting dumpsys gfxinfo...")
    res_gfx = run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro"], "shell dumpsys gfxinfo com.djlibandro")
    with open(os.path.join(OUTPUT_DIR, "j7_gfxinfo_release.txt"), "w", encoding="utf-8") as f:
        f.write(res_gfx.stdout)
    print("Saved j7_gfxinfo_release.txt")

    print("8. Collecting dumpsys meminfo...")
    res_mem = run_adb(["shell", "dumpsys", "meminfo", "com.djlibandro"], "shell dumpsys meminfo com.djlibandro")
    with open(os.path.join(OUTPUT_DIR, "j7_meminfo_release.txt"), "w", encoding="utf-8") as f:
        f.write(res_mem.stdout)
    print("Saved j7_meminfo_release.txt")

    print("9. Collecting dumpsys batterystats...")
    res_bat = run_adb(["shell", "dumpsys", "batterystats", "com.djlibandro"], "shell dumpsys batterystats com.djlibandro")
    with open(os.path.join(OUTPUT_DIR, "j7_batterystats_release.txt"), "w", encoding="utf-8") as f:
        f.write(res_bat.stdout)
    print("Saved j7_batterystats_release.txt")

if __name__ == "__main__":
    execute_scenario()
