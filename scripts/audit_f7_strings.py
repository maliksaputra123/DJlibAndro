#!/usr/bin/env python3
"""
F7 / W4: Sink-wide audit for user-visible hardcoded UI strings in djlibandro.

Scans all Kotlin files in:
  - app/src/main/java/com/djlibandro/ui/ (excluding ui/theme/*, ui/DjViewModelFactory.kt,
    and ViewModel domain/business helpers without Context)
  - app/src/main/java/com/djlibandro/player/
  - app/src/main/java/com/djlibandro/Navigation.kt
  - app/src/main/java/com/djlibandro/MainActivity.kt

Explicit C13 / KM-01 exclusions (frozen Indonesian MyTag wizard content):
  - app/src/main/java/com/djlibandro/mytag/MyTagRules.kt
  - app/src/main/java/com/djlibandro/mytag/MyTagValues.kt (includes MyTagDescriptions)

Note: ui/mytag/MyTagSheet.kt chrome IS scanned and must use strings.xml.

Checks all user-visible string sinks (including multiline calls):
  Text, Toast.makeText, showSnackbar, contentDescription, label, placeholder,
  title, subtitle, actionText, actionLabel, errorMessage, AlertDialog,
  NotificationCompat / NotificationChannel / setContentTitle / setContentText,
  CustomAccessibilityAction, EmptyState, LargeTitle, SummaryLineRow, AccountRow,
  SegmentedControl, and enum/helper UI labels inside ui/ and player/.
"""

from __future__ import annotations

import pathlib
import re
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
JAVA_ROOT = ROOT / "app" / "src" / "main" / "java" / "com" / "djlibandro"
STRINGS_XML = ROOT / "app" / "src" / "main" / "res" / "values" / "strings.xml"
MANIFEST_XML = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"

# C13 / KM-01 frozen wizard content files (must NOT be altered without Malik's approval)
WIZARD_FROZEN_FILES = {
    "mytag/MyTagRules.kt",
    "mytag/MyTagValues.kt",  # contains MyTagValues & MyTagDescriptions
}

# Non-UI infra files under ui/ excluded from UI copy lint
EXCLUDED_UI_INFRA = {
    "ui/DjViewModelFactory.kt",
    "ui/theme/Color.kt",
    "ui/theme/Dimens.kt",
    "ui/theme/Shape.kt",
    "ui/theme/Theme.kt",
    "ui/theme/Type.kt",
    # ViewModels without Context (tested with unit assertions on raw strings; display chrome lives in Screen composables)
    "ui/crates/CratesViewModel.kt",
    "ui/inbox/InboxViewModel.kt",
    "ui/library/LibraryViewModel.kt",
    "ui/queue/QueueViewModel.kt",
    "ui/sources/SourcesViewModel.kt",
}

SINK_MARKERS = (
    "Text(",
    "LargeTitle(",
    "EmptyState(",
    "AccountRow(",
    "SummaryLineRow(",
    "SegmentedControl(",
    "Toast.makeText",
    "makeText(",
    "showSnackbar",
    "contentDescription",
    "label",
    "placeholder",
    "title",
    "subtitle",
    "actionText",
    "actionLabel",
    "errorMessage",
    "AlertDialog",
    "NotificationCompat",
    "NotificationChannel",
    "setContentTitle",
    "setContentText",
    "description =",
    "CustomAccessibilityAction",
    "playError(",
    "items =",
)

SKIP_LINE_MARKERS = (
    "Log.",
    "Timber.",
    "@Suppress",
    "SuppressLint",
    "@OptIn",
    "getSetting",
    "setSetting",
    "item(key =",
    "key =",
    "itemContentType",
    "SimpleDateFormat",
    "DateTimeFormatter",
    "Uri.parse",
    "Intent(",
    "Intent.",
    "intent?.action",
    "IntentFilter(",
    "testTag",
    "mimeType",
    "setMimeType",
    "application/",
    "text/plain",
)

ANIMATION_LABELS = {
    "spectrum",
    "phase",
    "playbackTrackHeight",
    "volumeTrackHeight",
    "artworkInset",
    "shadowElevation",
    "buttonScale",
    "labelScale",
    "circleAlpha",
}

TECH_ENUM_VALUES = {
    "inbox",
    "queue",
    "library",
    "likes",
    "reposts",
    "tracks",
    "download",
    "social",
    "download_button",
    "buy_link",
    "description",
    "alive",
    "dead",
    "blocked",
    "error",
    "checking",
    "unverified",
    "unchecked",
    "none",
    "all",
    "user",
    "playlist",
    "playlists",
    "true",
    "false",
    "wt",
    "UTC",
    "Untested",
    "DEPRECATION",
    "djlibandro.player",
    "TrackPlaybackLauncher",
    "PlaybackService",
    "android.media.VOLUME_CHANGED_ACTION",
}

STR_LITERAL_RE = re.compile(r'"((?:[^"\\]|\\.)*)"')


def strip_comments(lines: list[str]) -> list[str]:
    out: list[str] = []
    in_block = False
    for line in lines:
        res = []
        i = 0
        n = len(line)
        in_str = False
        while i < n:
            if in_block:
                if line[i : i + 2] == "*/":
                    in_block = False
                    i += 2
                else:
                    i += 1
            elif in_str:
                if line[i] == "\\" and i + 1 < n:
                    res.append(line[i : i + 2])
                    i += 2
                elif line[i] == '"':
                    in_str = False
                    res.append('"')
                    i += 1
                else:
                    res.append(line[i])
                    i += 1
            else:
                if line[i : i + 2] == "/*":
                    in_block = True
                    i += 2
                elif line[i : i + 2] == "//":
                    break
                elif line[i] == '"':
                    in_str = True
                    res.append('"')
                    i += 1
                else:
                    res.append(line[i])
                    i += 1
        out.append("".join(res))
    return out


def is_meaningful_ui_text(val: str) -> bool:
    if val in TECH_ENUM_VALUES or val in ANIMATION_LABELS:
        return False
    if val.startswith(("http://", "https://", "audio/", "com.", "playback_", "playlist_", "user_", "queue_", "library_", "inbox_", "accounts_", "date_")):
        return False
    # Ignore format placeholders-only strings like "${track.artist} — ${track.title}" or "$count"
    stripped = re.sub(r"\$\{[^}]+\}|\$[A-Za-z_]\w*", "", val)
    if not re.search(r"[A-Za-z]{2,}", stripped):
        return False
    # Ignore pure date format patterns
    if val in {"dd MMM, HH:mm", "yyyy-MM-dd HH:mm", "MMM d"}:
        return False
    return True


def collect_target_files() -> list[pathlib.Path]:
    files: list[pathlib.Path] = []
    for p in sorted((JAVA_ROOT / "ui").rglob("*.kt")):
        rel = p.relative_to(JAVA_ROOT).as_posix()
        if rel not in EXCLUDED_UI_INFRA:
            files.append(p)
    for p in sorted((JAVA_ROOT / "player").rglob("*.kt")):
        files.append(p)
    for extra in ("Navigation.kt", "MainActivity.kt"):
        ep = JAVA_ROOT / extra
        if ep.exists():
            files.append(ep)
    return files


def scan_file(path: pathlib.Path) -> tuple[int, int, list[tuple[int, str, str]]]:
    raw_lines = path.read_text(encoding="utf-8").splitlines()
    clean_lines = strip_comments(raw_lines)
    sink_calls = 0
    violations: list[tuple[int, str, str]] = []

    # Track recent sink context across lines for multiline calls like:
    # Text(\n text = "Foo"\n ) or Toast.makeText(\n context,\n "Foo",\n ...
    active_sink: str | None = None
    paren_balance = 0

    for idx, line in enumerate(clean_lines, 1):
        s = line.strip()
        if not s or s.startswith(("package ", "import ")):
            continue

        matched_sinks = [m for m in SINK_MARKERS if m in line]
        if matched_sinks:
            sink_calls += len(matched_sinks)
            active_sink = matched_sinks[0]
            paren_balance = line.count("(") - line.count(")")
        elif active_sink is not None:
            paren_balance += line.count("(") - line.count(")")

        if any(skip in line for skip in SKIP_LINE_MARKERS):
            if paren_balance <= 0:
                active_sink = None
                paren_balance = 0
            continue

        for m in STR_LITERAL_RE.finditer(line):
            val = m.group(1)
            if not is_meaningful_ui_text(val):
                continue
            sink_name = active_sink or "ui_literal"
            violations.append((idx, sink_name, val))

        if active_sink is not None and paren_balance <= 0:
            active_sink = None
            paren_balance = 0

    return len(raw_lines), sink_calls, violations


def check_unused_strings() -> tuple[int, list[str]]:
    tree = ET.parse(STRINGS_XML)
    string_keys = [el.attrib["name"] for el in tree.getroot().findall("string")]
    plural_keys = [el.attrib["name"] for el in tree.getroot().findall("plurals")]
    all_sources = "\n".join(
        p.read_text(encoding="utf-8")
        for p in sorted((ROOT / "app" / "src" / "main").rglob("*"))
        if p.is_file() and p.suffix in {".kt", ".xml"}
    )
    unused = [k for k in string_keys if f"R.string.{k}" not in all_sources and f"@string/{k}" not in all_sources]
    unused += [f"plurals/{k}" for k in plural_keys if f"R.plurals.{k}" not in all_sources and f"@plurals/{k}" not in all_sources]
    return len(string_keys) + len(plural_keys), unused


def main() -> int:
    targets = collect_target_files()
    total_lines = 0
    total_sinks = 0
    all_violations: list[tuple[str, int, str, str]] = []

    for p in targets:
        rel = p.relative_to(JAVA_ROOT).as_posix()
        lines_n, sinks_n, vlist = scan_file(p)
        total_lines += lines_n
        total_sinks += sinks_n
        for ln, sink, val in vlist:
            all_violations.append((rel, ln, sink, val))

    strings_count, unused_keys = check_unused_strings()

    print("=== F7 / W4 Sink-Wide UI String Audit ===")
    print(f"Files inspected: {len(targets)}")
    print(f"Lines scanned: {total_lines}")
    print(f"Sink calls inspected: {total_sinks}")
    print(f"Exemptions (C13/KM-01 frozen wizard): {', '.join(sorted(WIZARD_FROZEN_FILES))}")
    print(f"strings.xml entries: {strings_count}, unused: {len(unused_keys)}")
    if unused_keys:
        print("Unused strings.xml keys:")
        for k in unused_keys:
            print(f"  - {k}")
    print(f"Violations found: {len(all_violations)}")
    for rel, ln, sink, val in all_violations:
        print(f"  FAIL {rel}:{ln} [{sink}]: \"{val}\"")

    if all_violations or unused_keys:
        print("AUDIT RESULT: RED (FAIL)")
        return 1
    print("AUDIT RESULT: GREEN (PASS)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
