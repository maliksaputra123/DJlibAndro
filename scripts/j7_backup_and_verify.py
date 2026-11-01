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
BACKUP_FILE = os.path.join(BACKUP_DIR, "j7_release_backup.ab")
EXTRACT_DIR = os.path.join(BACKUP_DIR, "extracted_backup")

def log_cmd(cmd_str):
    ts = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    with open(LOG_PATH, "a", encoding="utf-8") as lf:
        lf.write(f"[{ts}] {cmd_str}\n")

def run_backup():
    # Remove old 0-byte file if exists
    if os.path.exists(BACKUP_FILE):
        try:
            os.remove(BACKUP_FILE)
        except Exception:
            pass

    cmd = [ADB, "-s", SERIAL, "backup", "-f", BACKUP_FILE, "com.djlibandro"]
    cmd_str = f"adb -s {SERIAL} backup -f {BACKUP_FILE} com.djlibandro"
    print(f"Executing: {cmd_str}")
    log_cmd(cmd_str)
    
    # Start backup asynchronously so we can assist or wait
    p = subprocess.Popen(cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    
    # Wait for confirmation dialog to appear
    confirmed = False
    for attempt in range(10):
        time.sleep(1)
        check_proc = subprocess.run([ADB, "-s", SERIAL, "shell", "dumpsys window | grep mCurrentFocus"], capture_output=True, text=True)
        focus = check_proc.stdout
        if "backupconfirm" in focus.lower():
            print(f"Backup confirmation dialog detected on screen on attempt {attempt+1}!")
            # Send input tap to assist confirmation: bounds [540,1754][1080,1920] -> center (810, 1837)
            log_cmd(f"adb -s {SERIAL} shell input tap 810 1837")
            subprocess.run([ADB, "-s", SERIAL, "shell", "input", "tap", "810", "1837"], capture_output=True)
            confirmed = True
            break
            
    print("Waiting for backup streaming to complete...")
    try:
        stdout, stderr = p.communicate(timeout=60)
        print("Backup process terminated.")
        print("STDOUT:", stdout)
        print("STDERR:", stderr)
    except subprocess.TimeoutExpired:
        print("Backup process timed out after 60s!")
        p.kill()
        
    return p.returncode

def inspect_backup():
    if not os.path.exists(BACKUP_FILE):
        print(f"ERROR: Backup file {BACKUP_FILE} does not exist!")
        return False, [], -1
        
    size = os.path.getsize(BACKUP_FILE)
    print(f"\n==================================================")
    print(f"BACKUP FILE SIZE: {size} bytes")
    if size <= 1024:
        print(f"ERROR: Backup file size <= 1 KB ({size} bytes). Backup failed or was cancelled!")
        return False, [], -1
        
    with open(BACKUP_FILE, "rb") as f:
        data = f.read()
    sha256 = hashlib.sha256(data).hexdigest().upper()
    print(f"BACKUP SHA256: {sha256}")
    
    sha_file = os.path.join(BACKUP_DIR, "j7_release_backup_sha256.txt")
    with open(sha_file, "w", encoding="utf-8") as sf:
        sf.write(f"FILE: {BACKUP_FILE}\nSIZE: {size} bytes\nSHA256: {sha256}\n")
        
    # Unpack .ab
    with open(BACKUP_FILE, "rb") as f:
        headers = [f.readline().strip().decode("utf-8", errors="ignore") for _ in range(4)]
        print(f"AB Headers: {headers}")
        raw_payload = f.read()
        
    try:
        decompressed = zlib.decompress(raw_payload)
        tar = tarfile.open(fileobj=io.BytesIO(decompressed))
        members = tar.getmembers()
        print(f"\n--- CONTENTS OF BACKUP ARCHIVE ({len(members)} entries) ---")
        file_list = []
        has_db = False
        
        os.makedirs(EXTRACT_DIR, exist_ok=True)
        
        for m in members:
            print(f" - {m.name} ({m.size} bytes)")
            file_list.append(m.name)
            if "djlibandro.db" in m.name and not m.name.endswith("-wal") and not m.name.endswith("-shm"):
                has_db = True
                
        # Extract files to inspect sqlite DB
        tar.extractall(path=EXTRACT_DIR)
        
        track_count = -1
        extracted_db = None
        for root, dirs, files in os.walk(EXTRACT_DIR):
            for file in files:
                if file == "djlibandro.db":
                    extracted_db = os.path.join(root, file)
                    break
                    
        if extracted_db and os.path.exists(extracted_db):
            print(f"\nFound extracted database at: {extracted_db}")
            conn = sqlite3.connect(extracted_db)
            cur = conn.cursor()
            cur.execute("SELECT COUNT(*) FROM tracks;")
            track_count = cur.fetchone()[0]
            print(f"=== INITIAL TRACK COUNT ON J7 (com.djlibandro): {track_count} tracks ===")
            
            count_log = os.path.join(BACKUP_DIR, "j7_initial_track_count.txt")
            with open(count_log, "w", encoding="utf-8") as clf:
                clf.write(f"Timestamp: {datetime.datetime.now()}\n")
                clf.write(f"Package: com.djlibandro\n")
                clf.write(f"Track Count (SELECT COUNT(*) FROM tracks): {track_count}\n")
            conn.close()
            
        return has_db, file_list, track_count
        
    except Exception as e:
        print("ERROR decompressing/unpacking backup payload:", e)
        return False, [], -1

if __name__ == "__main__":
    rc = run_backup()
    has_db, files, track_count = inspect_backup()
    if has_db:
        print("\n[VERDICT]: SUCCESS - databases/djlibandro.db IS PROVEN PRESENT IN BACKUP!")
        sys.exit(0)
    else:
        print("\n[VERDICT]: DATABASE NOT PRESENT IN BACKUP (Rule 2 applies: update APK with -r needed)")
        sys.exit(2)
