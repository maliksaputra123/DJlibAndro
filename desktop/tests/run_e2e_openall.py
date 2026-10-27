import os
import sys
import time
import tempfile
import shutil
import urllib.request
from datetime import datetime
from http.server import HTTPServer, BaseHTTPRequestHandler
import threading

desktop_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
sys.path.insert(0, desktop_dir)

from app.core.store import CrateStore
from app.main import Api

today = datetime.now().strftime("%Y-%m-%d")
evidence_dir = os.path.join(desktop_dir, "evidence", today)
os.makedirs(evidence_dir, exist_ok=True)
full_log_path = os.path.join(evidence_dir, "server_access_full.log")
stop_resume_log_path = os.path.join(evidence_dir, "server_access_stop_resume.log")

PORT = 8765
captured_requests = []

class LocalLogHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        now = datetime.now()
        ts_str = now.strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
        record = {
            "timestamp": now.timestamp(),
            "time_str": ts_str,
            "path": self.path
        }
        captured_requests.append(record)
        self.send_response(200)
        self.send_header("Content-Type", "text/plain")
        self.end_headers()
        self.wfile.write(b"OK")

    def log_message(self, format, *args):
        pass

def http_opener(url):
    req = urllib.request.Request(url, headers={"User-Agent": "DJCrate-E2E/1.0"})
    with urllib.request.urlopen(req, timeout=5) as resp:
        return resp.status == 200

def main():
    print("=" * 60)
    print("RUNNING E2E REAL BATCH OPEN VALIDATION (tests/run_e2e_openall.py)")
    print("=" * 60)

    # Start HTTP server
    httpd = HTTPServer(("127.0.0.1", PORT), LocalLogHandler)
    server_thread = threading.Thread(target=httpd.serve_forever, daemon=True)
    server_thread.start()
    print(f"[E2E] Local HTTP server started on 127.0.0.1:{PORT}")

    fixtures_dir = os.path.join(desktop_dir, "tests", "fixtures")

    try:
        # SCENARIO 1: Full 40 links sequential
        temp_dir1 = tempfile.mkdtemp()
        try:
            captured_requests.clear()
            store1 = CrateStore(base_dir=temp_dir1)
            api1 = Api(store=store1, open_fn=http_opener, sleep_fn=time.sleep)

            import_res = api1.import_file(os.path.join(fixtures_dir, "local_links.djcrate"))
            crate_id = import_res["crateId"]

            t0 = time.time()
            res = api1.open_all(crate_id)
            assert res["started"] is True
            assert res["count"] == 40

            if api1._worker:
                api1._worker.join(timeout=30)
            total_time = time.time() - t0

            assert len(captured_requests) == 40, f"Expected 40 requests, got {len(captured_requests)}"

            with open(full_log_path, "w", encoding="utf-8") as f:
                for req in captured_requests:
                    f.write(f"[{req['time_str']}] GET {req['path']} 200 OK\n")

            deltas = []
            for i in range(1, len(captured_requests)):
                d = captured_requests[i]["timestamp"] - captured_requests[i-1]["timestamp"]
                deltas.append(d)

            min_delta = min(deltas)
            max_delta = max(deltas)
            avg_delta = sum(deltas) / len(deltas)

            print("\n--- SCENARIO 1 (FULL 40 LINKS) ---")
            print(f"Total requests: {len(captured_requests)}")
            print(f"Total time: {total_time:.3f} s (expected ~ 11.7 - 12.5 s)")
            print(f"Min request delta: {min_delta:.3f} s (target >= 0.25 s)")
            print(f"Max request delta: {max_delta:.3f} s")
            print(f"Avg request delta: {avg_delta:.3f} s")
            print(f"Log saved: {full_log_path}")

            assert min_delta >= 0.25, f"Min delta {min_delta:.3f}s < 0.25s"
        finally:
            shutil.rmtree(temp_dir1, ignore_errors=True)

        # SCENARIO 2: Stop at 15 and resume remaining 25
        temp_dir2 = tempfile.mkdtemp()
        try:
            captured_requests.clear()
            store2 = CrateStore(base_dir=temp_dir2)

            api2 = None
            stop_called = False
            def opener_with_stop(url):
                nonlocal stop_called
                res = http_opener(url)
                if len(captured_requests) == 15 and not stop_called:
                    stop_called = True
                    api2.stop_open()
                return res

            api2 = Api(store=store2, open_fn=opener_with_stop, sleep_fn=time.sleep)
            import_res2 = api2.import_file(os.path.join(fixtures_dir, "local_links.djcrate"))
            crate_id2 = import_res2["crateId"]

            # First run: stops at 15
            t0_s1 = time.time()
            res_part1 = api2.open_all(crate_id2)
            assert res_part1["started"] is True
            if api2._worker:
                api2._worker.join(timeout=20)
            time_part1 = time.time() - t0_s1

            assert len(captured_requests) == 15, f"Expected 15 requests in part 1, got {len(captured_requests)}"

            # Second run: open remaining 25
            t0_s2 = time.time()
            res_part2 = api2.open_all(crate_id2)
            assert res_part2["started"] is True
            assert res_part2["count"] == 25
            if api2._worker:
                api2._worker.join(timeout=25)
            time_part2 = time.time() - t0_s2

            assert len(captured_requests) == 40, f"Expected 40 total requests, got {len(captured_requests)}"

            with open(stop_resume_log_path, "w", encoding="utf-8") as f:
                for idx, req in enumerate(captured_requests):
                    if idx == 15:
                        f.write(f"# --- RESUME (OPEN REMAINING 25) ---\n")
                    f.write(f"[{req['time_str']}] GET {req['path']} 200 OK\n")

            unique_paths = set(r["path"] for r in captured_requests)
            assert len(unique_paths) == 40, f"Expected 40 unique paths, got {len(unique_paths)}"

            deltas_p1 = [captured_requests[i]["timestamp"] - captured_requests[i-1]["timestamp"] for i in range(1, 15)]
            deltas_p2 = [captured_requests[i]["timestamp"] - captured_requests[i-1]["timestamp"] for i in range(16, 40)]
            all_deltas = deltas_p1 + deltas_p2
            min_delta2 = min(all_deltas)

            print("\n--- SCENARIO 2 (STOP AT 15 & RESUME 25) ---")
            print(f"Part 1 requests: 15 (time: {time_part1:.3f} s)")
            print(f"Part 2 requests: 25 (time: {time_part2:.3f} s)")
            print(f"Total requests: {len(captured_requests)} (unique: {len(unique_paths)})")
            print(f"Min request delta (within batches): {min_delta2:.3f} s (target >= 0.25 s)")
            print(f"Log saved: {stop_resume_log_path}")

            assert min_delta2 >= 0.25, f"Min delta {min_delta2:.3f}s < 0.25s"
        finally:
            shutil.rmtree(temp_dir2, ignore_errors=True)

        print("\n" + "=" * 60)
        print("ALL E2E VALIDATION CHECKS PASSED SUCCESSFULLY!")
        print("=" * 60)
    finally:
        httpd.shutdown()

if __name__ == '__main__':
    main()
