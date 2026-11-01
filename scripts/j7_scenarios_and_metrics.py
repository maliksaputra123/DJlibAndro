import subprocess
import datetime
import os
import time
import re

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

def parse_gfxinfo(text):
    total_frames = 0
    janky_frames = 0
    janky_pct = 0.0
    p50 = 0
    p90 = 0
    p95 = 0
    
    m_tot = re.search(r"Total frames rendered:\s+(\d+)", text)
    if m_tot:
        total_frames = int(m_tot.group(1))
    m_jnk = re.search(r"Janky frames:\s+(\d+)\s+\(([\d\.]+)%\)", text)
    if m_jnk:
        janky_frames = int(m_jnk.group(1))
        janky_pct = float(m_jnk.group(2))
    m_p50 = re.search(r"50th percentile:\s+(\d+)ms", text)
    if m_p50:
        p50 = int(m_p50.group(1))
    m_p90 = re.search(r"90th percentile:\s+(\d+)ms", text)
    if m_p90:
        p90 = int(m_p90.group(1))
    m_p95 = re.search(r"95th percentile:\s+(\d+)ms", text)
    if m_p95:
        p95 = int(m_p95.group(1))
        
    return {
        "total": total_frames,
        "janky": janky_frames,
        "pct": janky_pct,
        "p50": p50,
        "p90": p90,
        "p95": p95
    }

def main():
    print("=== Menjalankan 4 Skenario Gfxinfo di Samsung Galaxy J7 Prime ===")
    
    # Pastikan aplikasi aktif di depan
    run_adb(["shell", "am", "start", "-n", "com.djlibandro/com.djlibandro.MainActivity"], "shell am start -n com.djlibandro/com.djlibandro.MainActivity")
    time.sleep(2)
    
    # 1. Skenario: Scroll Inbox (30 detik)
    print("\n--- Skenario 1: Scroll Inbox (30 detik) ---")
    run_adb(["shell", "input", "tap", "135", "1872"], "shell input tap 135 1872") # Inbox tab
    time.sleep(1)
    run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro", "reset"], "shell dumpsys gfxinfo com.djlibandro reset")
    time.sleep(1)
    
    t_end = time.time() + 30
    swipe_up = True
    while time.time() < t_end:
        if swipe_up:
            run_adb(["shell", "input", "swipe", "540", "1400", "540", "600", "250"], "shell input swipe 540 1400 540 600 250")
        else:
            run_adb(["shell", "input", "swipe", "540", "600", "540", "1400", "250"], "shell input swipe 540 600 540 1400 250")
        swipe_up = not swipe_up
        time.sleep(1.2)
        
    res1 = run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro"], "shell dumpsys gfxinfo com.djlibandro")
    p1 = os.path.join(OUTPUT_DIR, "j7_gfxinfo_scroll_inbox.txt")
    with open(p1, "w", encoding="utf-8") as f:
        f.write(res1.stdout)
    m1 = parse_gfxinfo(res1.stdout)
    print(f"Scroll Inbox -> Total: {m1['total']}, Janky: {m1['janky']} ({m1['pct']}%), p50: {m1['p50']}ms, p90: {m1['p90']}ms, p95: {m1['p95']}ms")

    # 2. Skenario: Buka & Tutup Player (ExpandablePlayer)
    print("\n--- Skenario 2: Buka & Tutup Player ---")
    run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro", "reset"], "shell dumpsys gfxinfo com.djlibandro reset")
    time.sleep(1)
    
    for _ in range(3):
        run_adb(["shell", "input", "tap", "540", "1720"], "shell input tap 540 1720") # buka
        time.sleep(1.5)
        run_adb(["shell", "input", "tap", "100", "100"], "shell input tap 100 100")   # tutup / collapse
        time.sleep(1.5)
        
    res2 = run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro"], "shell dumpsys gfxinfo com.djlibandro")
    p2 = os.path.join(OUTPUT_DIR, "j7_gfxinfo_buka_player.txt")
    with open(p2, "w", encoding="utf-8") as f:
        f.write(res2.stdout)
    m2 = parse_gfxinfo(res2.stdout)
    print(f"Buka Player -> Total: {m2['total']}, Janky: {m2['janky']} ({m2['pct']}%), p50: {m2['p50']}ms, p90: {m2['p90']}ms, p95: {m2['p95']}ms")

    # 3. Skenario: Toggle Shuffle
    print("\n--- Skenario 3: Toggle Shuffle ---")
    run_adb(["shell", "input", "tap", "540", "1720"], "shell input tap 540 1720") # pastikan player terbuka
    time.sleep(1.5)
    run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro", "reset"], "shell dumpsys gfxinfo com.djlibandro reset")
    time.sleep(1)
    
    for _ in range(6):
        run_adb(["shell", "input", "tap", "200", "1500"], "shell input tap 200 1500") # toggle shuffle
        time.sleep(0.6)
        
    res3 = run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro"], "shell dumpsys gfxinfo com.djlibandro")
    p3 = os.path.join(OUTPUT_DIR, "j7_gfxinfo_toggle_shuffle.txt")
    with open(p3, "w", encoding="utf-8") as f:
        f.write(res3.stdout)
    m3 = parse_gfxinfo(res3.stdout)
    print(f"Toggle Shuffle -> Total: {m3['total']}, Janky: {m3['janky']} ({m3['pct']}%), p50: {m3['p50']}ms, p90: {m3['p90']}ms, p95: {m3['p95']}ms")
    
    # Tutup player kembali
    run_adb(["shell", "input", "tap", "100", "100"], "shell input tap 100 100")
    time.sleep(1)

    # 4. Skenario: Pindah Tab
    print("\n--- Skenario 4: Pindah Tab ---")
    run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro", "reset"], "shell dumpsys gfxinfo com.djlibandro reset")
    time.sleep(1)
    
    # Tab centers: Inbox (135), Queue (405), Crates (945)
    tabs = [("Inbox", "135"), ("Queue", "405"), ("Crates", "945")]
    for _ in range(3):
        for name, x in tabs:
            run_adb(["shell", "input", "tap", x, "1872"], f"shell input tap {x} 1872")
            time.sleep(1)
            
    res4 = run_adb(["shell", "dumpsys", "gfxinfo", "com.djlibandro"], "shell dumpsys gfxinfo com.djlibandro")
    p4 = os.path.join(OUTPUT_DIR, "j7_gfxinfo_pindah_tab.txt")
    with open(p4, "w", encoding="utf-8") as f:
        f.write(res4.stdout)
    m4 = parse_gfxinfo(res4.stdout)
    print(f"Pindah Tab -> Total: {m4['total']}, Janky: {m4['janky']} ({m4['pct']}%), p50: {m4['p50']}ms, p90: {m4['p90']}ms, p95: {m4['p95']}ms")

    print("\n=== Selesai seluruh skenario gfxinfo J7 ===")

if __name__ == "__main__":
    main()
