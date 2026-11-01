import subprocess
import re
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import j7_helper as j7

rc, out, err = j7.run_j7(["shell", "uiautomator", "dump", "/sdcard/dump.xml"])
rc2, xml, _ = j7.run_j7(["shell", "cat", "/sdcard/dump.xml"])

print("UI Nodes found:")
for line in xml.split("><"):
    text = re.search(r'text="([^"]*)"', line)
    res_id = re.search(r'resource-id="([^"]*)"', line)
    bounds = re.search(r'bounds="([^"]*)"', line)
    t = text.group(1) if text else ""
    r = res_id.group(1) if res_id else ""
    b = bounds.group(1) if bounds else ""
    if t or r:
        print(f"Text: '{t}' | ID: '{r}' | Bounds: {b}")
