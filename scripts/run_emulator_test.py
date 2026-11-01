import os
import subprocess
import sys

def run_test(test_class, log_path):
    env = os.environ.copy()
    env["ANDROID_SERIAL"] = "emulator-5554"
    
    cmd = [r".\gradlew.bat", "connectedDebugAndroidTest"]
    if test_class and test_class != "all":
        cmd.append(f"-Pandroid.testInstrumentationRunnerArguments.class={test_class}")
        
    print(f"Running: {' '.join(cmd)} targeting emulator-5554")
    res = subprocess.run(cmd, env=env, capture_output=True, text=True)
    
    with open(log_path, "w", encoding="utf-8") as f:
        f.write(f"COMMAND: {' '.join(cmd)}\n")
        f.write(f"EXIT CODE: {res.returncode}\n")
        f.write("=== STDOUT ===\n")
        f.write(res.stdout)
        f.write("\n=== STDERR ===\n")
        f.write(res.stderr)
        
    print(f"Finished with exit code {res.returncode}. Log saved to {log_path}")
    return res.returncode

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python run_emulator_test.py <test_class> <log_path>")
        sys.exit(1)
    rc = run_test(sys.argv[1], sys.argv[2])
    sys.exit(rc)
