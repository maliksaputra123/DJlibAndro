"""OSC listener for djay Pro outgoing OSC (127.0.0.1:10000).

Logs all incoming /djay/* messages to artifacts/osc/<session>.jsonl and maintains
a live state dictionary for test oracle queries.
"""
import argparse
import json
import os
import threading
import time
from pythonosc.dispatcher import Dispatcher
from pythonosc.osc_server import ThreadingOSCUDPServer

REPO = r"C:\08_VIBECODE_PROJECT\rekorbox to virtual dj"
OSC_DIR = os.path.join(REPO, "artifacts", "osc")


class DjayOSCOracle:
    def __init__(self, host: str = "127.0.0.1", port: int = 10000, log_name: str = "osc_session.jsonl"):
        self.host = host
        self.port = port
        os.makedirs(OSC_DIR, exist_ok=True)
        self.log_path = os.path.join(OSC_DIR, log_name)
        self.state = {}
        self.history = []
        self._lock = threading.Lock()
        self._log_file = None
        self._server = None
        self._thread = None

    def _handle_any(self, address, *args):
        ts = time.time()
        val = args[0] if len(args) == 1 else list(args)
        rec = {"ts": round(ts, 4), "addr": address, "val": val}
        with self._lock:
            self.state[address] = val
            self.history.append(rec)
            if self._log_file:
                self._log_file.write(json.dumps(rec) + "\n")
                self._log_file.flush()

    def start(self):
        self._log_file = open(self.log_path, "a", encoding="utf-8")
        disp = Dispatcher()
        disp.set_default_handler(self._handle_any)
        self._server = ThreadingOSCUDPServer((self.host, self.port), disp)
        self._thread = threading.Thread(target=self._server.serve_forever, daemon=True)
        self._thread.start()

    def stop(self):
        if self._server:
            self._server.shutdown()
            self._server.server_close()
            self._server = None
        if self._log_file:
            self._log_file.close()
            self._log_file = None

    def snapshot(self) -> dict:
        with self._lock:
            return dict(self.state)

    def get(self, addr: str, default=None):
        with self._lock:
            return self.state.get(addr, default)

    def count(self) -> int:
        with self._lock:
            return len(self.history)


def main():
    ap = argparse.ArgumentParser(description="Listen to djay Pro OSC on 127.0.0.1:10000")
    ap.add_argument("--host", default="127.0.0.1")
    ap.add_argument("--port", type=int, default=10000)
    ap.add_argument("--seconds", type=float, default=5.0)
    ap.add_argument("--log", default="osc_probe.jsonl")
    args = ap.parse_args()

    oracle = DjayOSCOracle(args.host, args.port, args.log)
    oracle.start()
    print(f"Listening OSC on {args.host}:{args.port} for {args.seconds}s...")
    time.sleep(args.seconds)
    snap = oracle.snapshot()
    cnt = oracle.count()
    oracle.stop()
    print(f"Received {cnt} messages across {len(snap)} unique addresses:")
    for k in sorted(snap.keys()):
        print(f"  {k} = {snap[k]!r}")


if __name__ == "__main__":
    main()
