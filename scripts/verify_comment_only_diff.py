#!/usr/bin/env python3
"""
Comment-only diff verification script (K4 / C35 / L8 gate).
Fails (exit 1) if `git diff -U0` contains any non-comment, non-blank added or removed line,
or if the working tree diff is empty when `--require-changes` is passed.
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys

COMMENT_LINE_RE = re.compile(r"^\s*(?://|/\*|\*/?|\*|#|<!--|-->).*$")


def is_comment_or_blank(line: str) -> bool:
    stripped = line.strip()
    if stripped == "":
        return True
    return bool(COMMENT_LINE_RE.match(stripped))


def verify_diff(diff_text: str, require_changes: bool = False) -> tuple[bool, int, list[str]]:
    changed_comment_lines = 0
    violations: list[str] = []
    current_file = "<unknown>"

    for raw in diff_text.splitlines():
        if raw.startswith("+++ b/"):
            current_file = raw[6:]
            continue
        if raw.startswith(("--- ", "+++ ", "@@ ", "diff --git ", "index ")):
            continue
        if raw.startswith("+") or raw.startswith("-"):
            content = raw[1:]
            if not is_comment_or_blank(content):
                violations.append(f"{current_file}: {raw}")
            elif content.strip():
                changed_comment_lines += 1

    if require_changes and changed_comment_lines == 0 and not violations:
        violations.append("Diff contained zero changed comment lines")

    return len(violations) == 0, changed_comment_lines, violations


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--staged", action="store_true", help="Inspect staged diff instead of working tree")
    parser.add_argument("--require-changes", action="store_true", help="Fail if no comment lines changed")
    parser.add_argument("paths", nargs="*", help="Optional pathspecs")
    args = parser.parse_args()

    cmd = ["git", "diff", "-U0"]
    if args.staged:
        cmd.append("--cached")
    if args.paths:
        cmd.append("--")
        cmd.extend(args.paths)

    res = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if res.returncode != 0:
        print(res.stderr, file=sys.stderr)
        return res.returncode

    ok, n_comments, violations = verify_diff(res.stdout, require_changes=args.require_changes)
    print(f"Comment-only diff lines changed: {n_comments}")
    if not ok:
        print("VIOLATIONS (non-comment changes detected):")
        for v in violations[:20]:
            print(f"  {v}")
        print("RESULT: RED (FAIL)")
        return 1
    print("RESULT: GREEN (PASS)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
