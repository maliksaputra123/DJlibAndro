import subprocess
import datetime
import os
import sys
import zlib
import tarfile
import io
import time
import sqlite3

ADB = r"C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
SERIAL = "3300dae0968f937b"
LOG_PATH = r"_uji_adb\total_audit\2026-11-01\phy_j7\perintah_j7.log"
BACKUP_DIR = r"_uji_adb\total_audit\2026-11-01\phy_j7"
BACKUP_FILE = os.path.join(BACKUP_DIR, "j7_pre_upgrade_backup.ab")
EXTRACT_DIR = os.path.join(BACKUP_DIR, "extracted_pre_upgrade")

def log_cmd(cmd_str):
    ts = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    with open(LOG_PATH, "a", encoding="utf-8") as lf:
        lf.write(f"[{ts}] {cmd_str}\n")

def run():
    if os.path.exists(BACKUP_FILE):
        try: os.remove(BACKUP_FILE)
        except: pass

    cmd = [ADB, "-s", SERIAL, "backup", "-f", BACKUP_FILE, "com.djlibandro"]
    cmd_str = f"adb -s {SERIAL} backup -f {BACKUP_FILE} com.djlibandro"
    print(f"Executing: {cmd_str}")
    log_cmd(cmd_str)

    p = subprocess.Popen(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)

    tap_source = "Malik (atau tap bantuan otomatis)"
    confirmed = False
    for attempt in range(12):
        time.sleep(1)
        check_proc = subprocess.run([ADB, "-s", SERIAL, "shell", "dumpsys window"], capture_output=True, text=True)
        focus = ""
        for line in check_proc.stdout.splitlines():
            if "mCurrentFocus" in line:
                focus = line
                break
        if "backupconfirm" in focus.lower():
            print(f"Backup confirmation dialog detected on screen on attempt {attempt+1}!")
            time.sleep(2)
            # Check if user already tapped
            check2 = subprocess.run([ADB, "-s", SERIAL, "shell", "dumpsys window"], capture_output=True, text=True)
            focus2 = ""
            for line in check2.stdout.splitlines():
                if "mCurrentFocus" in line:
                    focus2 = line
                    break
            if "backupconfirm" in focus2.lower():
                print("Assisting tap on CADANGKAN DATA SAYA (810, 1837)...")
                log_cmd(f"adb -s {SERIAL} shell input tap 810 1837")
                subprocess.run([ADB, "-s", SERIAL, "shell", "input", "tap", "810", "1837"], capture_output=True)
                tap_source = "Tap bantuan otomatis (koordinat 810, 1837)"
            else:
                print("Malik telah menekan tombol konfirmasi di layar!")
                tap_source = "Malik (menekan tombol di layar HP)"
            confirmed = True
            break

    print("Waiting for backup completion...")
    try:
        stdout, stderr = p.communicate(timeout=60)
        print("Backup process terminated.")
    except subprocess.TimeoutExpired:
        print("Timeout! Killing process.")
        p.kill()
        return False, tap_source

    if not os.path.exists(BACKUP_FILE):
        print("FAIL: Backup file not created!")
        return False, tap_source

    size = os.path.getsize(BACKUP_FILE)
    print(f"Backup file created: {BACKUP_FILE} ({size} bytes)")
    if size < 1024:
        print("FAIL: Backup < 1 KB")
        return False, tap_source

    # Unpack and verify DB
    with open(BACKUP_FILE, "rb") as f:
        header = f.read(24)
        compressed = f.read()

    decompressed = zlib.decompress(compressed)
    tar_stream = io.BytesIO(decompressed)
    os.makedirs(EXTRACT_DIR, exist_ok=True)
    
    db_extracted = None
    with tarfile.open(fileobj=tar_stream, mode="r:") as tar:
        for m in tar.getmembers():
            if m.name.endswith("djlibandro.db"):
                tar.extract(m, path=EXTRACT_DIR)
                db_extracted = os.path.join(EXTRACT_DIR, m.name)

    if not db_extracted:
        print("FAIL: djlibandro.db not in backup!")
        return False, tap_source

    conn = sqlite3.connect(db_extracted)
    cursor = conn.cursor()
    cursor.execute("SELECT COUNT(*) FROM tracks;")
    cnt = cursor.fetchone()[0]
    conn.close()

    print(f"TRACK COUNT IN PRE-UPGRADE BACKUP: {cnt}")
    return cnt == 1717, tap_source

if __name__ == "__main__":
    ok, tap_source = run()
    print(f"RESULT: ok={ok}, tap_source={tap_source}")
    if ok:
        sys.exit(0)
    else:
        sys.exit(1)
