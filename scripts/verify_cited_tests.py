#!/usr/bin/env python3
"""
X3 Verification Script: Extracts every test reference cited across audit/gate
documents and verifies every cited file, class, or method exists in the codebase.

Documents inspected (when present):
  - docs/audit/SEAMS-I1-I12.md
  - docs/koordinasi/GATE-STATUS.md
  - docs/audit/METRICS.md
  - docs/koordinasi/BUKU-CAKUPAN.md
  - docs/audit/AUDIT-TOTAL.md
  - docs/audit/L1-L9-CONSOLIDATED-AUDIT.md
"""

from __future__ import annotations

import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent

DOC_PATHS = [
    ROOT / "docs" / "audit" / "SEAMS-I1-I12.md",
    ROOT / "docs" / "koordinasi" / "GATE-STATUS.md",
    ROOT / "docs" / "audit" / "METRICS.md",
    ROOT / "docs" / "koordinasi" / "BUKU-CAKUPAN.md",
    ROOT / "docs" / "audit" / "AUDIT-TOTAL.md",
    ROOT / "docs" / "audit" / "L1-L9-CONSOLIDATED-AUDIT.md",
]


def index_kotlin_tests() -> tuple[set[str], set[str], int]:
    classes: set[str] = set()
    methods: set[str] = set()
    file_count = 0

    for root_dir in (ROOT / "app" / "src" / "test", ROOT / "app" / "src" / "androidTest"):
        if not root_dir.exists():
            continue
        for p in sorted(root_dir.rglob("*.kt")):
            file_count += 1
            text = p.read_text(encoding="utf-8", errors="replace")
            class_matches = re.findall(r"(?:class|object)\s+([A-Za-z_][A-Za-z0-9_]*)", text)
            primary_class = class_matches[0] if class_matches else p.stem
            for cls in class_matches:
                classes.add(cls)
                classes.add(p.relative_to(ROOT).as_posix())

            # Collect @Test methods (including optional suspend fun and backtick names)
            for m in re.finditer(
                r"@Test\b[\s\S]{0,200}?\bfun\s+(?:`([^`]+)`|([A-Za-z_][A-Za-z0-9_]*))\s*\(",
                text,
            ):
                fn_name = m.group(1) or m.group(2)
                for cls in class_matches or [primary_class]:
                    methods.add(f"{cls}.{fn_name}")

    return classes, methods, file_count


def index_python_tests() -> tuple[set[str], set[str], int]:
    files: set[str] = set()
    methods: set[str] = set()
    file_count = 0

    desk_tests = ROOT / "desktop" / "tests"
    if not desk_tests.exists():
        return files, methods, file_count

    for p in sorted(desk_tests.rglob("*.py")):
        file_count += 1
        rel = p.relative_to(ROOT).as_posix()
        files.add(rel)
        files.add(p.name)
        text = p.read_text(encoding="utf-8", errors="replace")
        current_class: str | None = None
        for line in text.splitlines():
            cls_m = re.match(r"^class\s+([A-Za-z_][A-Za-z0-9_]*)\b", line)
            if cls_m:
                current_class = cls_m.group(1)
                methods.add(f"{rel}::{current_class}")
                methods.add(f"{p.name}::{current_class}")
                continue
            fn_m = re.match(r"^\s+def\s+(test_[A-Za-z0-9_]+)\s*\(", line)
            if fn_m:
                fn_name = fn_m.group(1)
                methods.add(f"{rel}::{fn_name}")
                methods.add(f"{p.name}::{fn_name}")
                if current_class:
                    methods.add(f"{rel}::{current_class}::{fn_name}")
                    methods.add(f"{p.name}::{current_class}::{fn_name}")
                    methods.add(f"{current_class}.{fn_name}")

    return files, methods, file_count


KOTLIN_METHOD_RE = re.compile(r"\b([A-Za-z0-9_]*Test)\.([A-Za-z_][A-Za-z0-9_]*)\b")
KOTLIN_CLASS_RE = re.compile(r"\b([A-Za-z0-9_]+(?:Test|Suite))\b")
PYTEST_SPEC_RE = re.compile(r"\b((?:(?:scripts|desktop/tests)/)?test_[A-Za-z0-9_]+\.py(?:::[A-Za-z0-9_]+){0,2})\b")


def extract_citations(doc_path: pathlib.Path) -> list[tuple[int, str, str]]:
    """Returns list of (line_no, kind, token)."""
    citations: list[tuple[int, str, str]] = []
    lines = doc_path.read_text(encoding="utf-8", errors="replace").splitlines()
    for ln, raw in enumerate(lines, 1):
        # Inspect backticked spans and table cells where test names live
        for span in re.findall(r"`([^`]+)`", raw):
            for m in PYTEST_SPEC_RE.finditer(span):
                citations.append((ln, "python", m.group(1)))
            consumed: set[tuple[int, int]] = set()
            for m in KOTLIN_METHOD_RE.finditer(span):
                if m.group(2) == "kt":
                    continue
                citations.append((ln, "kotlin_method", f"{m.group(1)}.{m.group(2)}"))
                consumed.add((m.start(1), m.end(1)))
            for m in KOTLIN_CLASS_RE.finditer(span):
                if (m.start(1), m.end(1)) in consumed:
                    continue
                if m.group(1) in {
                    "androidTest",
                    "AndroidJUnit4",
                    "UnitTest",
                    "testDebugUnitTest",
                    "connectedDebugAndroidTest",
                    "assembleAndroidTest",
                    "assembleDebugAndroidTest",
                }:
                    continue
                if "." not in span[max(0, m.start(1) - 1) : m.start(1) + len(m.group(1)) + 1]:
                    citations.append((ln, "kotlin_class", m.group(1)))
    return citations


def main() -> int:
    kt_classes, kt_methods, kt_files_n = index_kotlin_tests()
    py_files, py_methods, py_files_n = index_python_tests()

    existing_docs = [p for p in DOC_PATHS if p.exists()]
    missing_citations: list[tuple[str, int, str, str]] = []
    total_citations = 0

    for doc in existing_docs:
        rel_doc = doc.relative_to(ROOT).as_posix()
        for ln, kind, token in extract_citations(doc):
            total_citations += 1
            norm = token.replace("\\", "/")
            ok = False
            if kind == "kotlin_method":
                ok = norm in kt_methods
            elif kind == "kotlin_class":
                ok = norm in kt_classes
            elif kind == "python":
                if norm.startswith("scripts/"):
                    ok = "::" not in norm and (ROOT / norm).is_file()
                elif "::" in norm:
                    ok = norm in py_methods
                else:
                    ok = norm in py_files
            if not ok:
                missing_citations.append((rel_doc, ln, kind, token))

    print("=== X3 Cited Test Existence Audit ===")
    print(f"Kotlin test files indexed: {kt_files_n} ({len(kt_methods)} @Test methods)")
    print(f"Python test files indexed: {py_files_n} ({len(py_methods)} unittest targets)")
    print(f"Documents scanned: {len(existing_docs)}")
    print(f"Total test citations checked: {total_citations}")
    print(f"Missing/unresolvable citations: {len(missing_citations)}")
    for rel_doc, ln, kind, token in missing_citations:
        print(f"  FAIL {rel_doc}:{ln} [{kind}]: `{token}` not found in test sources")

    if missing_citations:
        print("AUDIT RESULT: RED (FAIL)")
        return 1
    if total_citations == 0:
        print("AUDIT RESULT: RED (FAIL - 0 citations found)")
        return 1
    print("AUDIT RESULT: GREEN (PASS)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
