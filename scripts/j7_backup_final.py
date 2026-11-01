import subprocess
import datetime
import os
import sys
import zlib
import tarfile
import io
import hashlib
import sqlite3
import time

ADB = r"C:\Users\BAJAK-LAUT\AppData\Local\Android\Sdk\platform-tools\adb.exe"
SERIAL = "3300dae0968f937b"
LOG_PATH = r"_uji_adb\total_audit\2026-11-01\phy_j7\perintah_j7.log"
BACKUP_DIR = r"_uji_adb\total_audit\2026-11-01\phy_j7"
BACKUP_FILE = os.path.join(BACKUP_DIR, "j7_release_backup_final.ab")
EXTRACT_DIR = os.path.join(BACKUP_DIR, "extracted_backup_final")

def log_cmd(cmd_str):
    ts = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    with open(LOG_PATH, "a", encoding="utf-8") as lf:
        lf.write(f"[{ts}] {cmd_str}\n")

def run_backup():
    if os.path.exists(BACKUP_FILE):
        try:
            os.remove(BACKUP_FILE)
        except Exception:
            pass

    cmd = [ADB, "-s", SERIAL, "backup", "-f", BACKUP_FILE, "com.djlibandro"]
    cmd_str = f"adb -s {SERIAL} backup -f {BACKUP_FILE} com.djlibandro"
    print(f"Executing: {cmd_str}")
    log_cmd(cmd_str)
    
    p = subprocess.Popen(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    
    confirmed = False
    for attempt in range(10):
        time.sleep(1)
        check_proc = subprocess.run([ADB, "-s", SERIAL, "shell", "dumpsys window | grep mCurrentFocus"], capture_output=True, text=True)
        focus = check_proc.stdout
        if "backupconfirm" in focus.lower():
            print(f"Backup confirmation dialog detected on screen on attempt {attempt+1}!")
            log_cmd(f"adb -s {SERIAL} shell input tap 810 1837")
            subprocess.run([ADB, "-s", SERIAL, "shell", "input", "tap", "810", "1837"], capture_output=True)
            confirmed = True
            break
            
    print("Waiting for backup streaming to complete...")
    try:
        stdout, stderr = p.communicate(timeout=60)
        print("Backup process terminated.")
    except subprocess.TimeoutExpired:
        print("Timeout! Killing backup process.")
        p.kill()
        return False
        
    if not os.path.exists(BACKUP_FILE):
        print("FAIL: Backup file not created!")
        return False
        
    size = os.path.getsize(BACKUP_FILE)
    print(f"Backup file created: {BACKUP_FILE} ({size} bytes)")
    if size < 1024:
        print(f"FAIL: Backup file size is {size} bytes (< 1 KB)!")
        return False
        
    return True

def unpack_and_verify():
    with open(BACKUP_FILE, "rb") as f:
        header = f.read(24)
        print(f"AB Header: {header}")
        compressed_data = f.read()

    print(f"Compressed payload size: {len(compressed_data)} bytes")
    try:
        decompressed_tar = zlib.decompress(compressed_data)
        print(f"Decompressed TAR size: {len(decompressed_tar)} bytes")
    except Exception as e:
        print(f"Decompression failed: {e}")
        return False

    tar_stream = io.BytesIO(decompressed_tar)
    os.makedirs(EXTRACT_DIR, exist_ok=True)
    
    db_extracted = None
    with tarfile.open(fileobj=tar_stream, mode="r:") as tar:
        members = tar.getmembers()
        print(f"TAR members count: {len(members)}")
        for m in members:
            print(f"  {m.name} ({m.size} bytes)")
            if m.name.endswith("djlibandro.db"):
                tar.extract(m, path=EXTRACT_DIR)
                db_extracted = os.path.join(EXTRACT_DIR, m.name)

    if not db_extracted or not os.path.exists(db_extracted):
        print("FAIL: djlibandro.db was NOT found in the backup!")
        return False
        
    print(f"SUCCESS: djlibandro.db extracted to {db_extracted} ({os.path.getsize(db_extracted)} bytes)")
    
    conn = sqlite3.connect(db_extracted)
    cursor = conn.cursor()
    cursor.execute("SELECT COUNT(*) FROM tracks;")
    count = cursor.fetchone()[0]
    conn.close()
    
    print(f"FINAL TRACK COUNT IN BACKUP: {count}")
    return count

if __name__ == "__main__":
    ok = run_backup()
    if not ok:
        sys.exit(1)
    cnt = unpack_and_verify()
    if cnt == 1717:
        print("PARITY VERIFIED: Exactly 1717 tracks present in final backup!")
        sys.exit(0)
    else:
        print(f"PARITY MISMATCH: Expected 1717, got {cnt}!")
        sys.exit(2)
