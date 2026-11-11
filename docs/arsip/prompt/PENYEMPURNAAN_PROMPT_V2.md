# MASTER SPECIFICATION & EXECUTION PROMPT — CYCLE 2 (V2)
## Verify Cycle 1 · Emulator Lab · Spotify-style Shuffle · Close Gate Gaps · Commercial-Grade Release for djlibandro (Android) & DJ Crate (Desktop)

> **Execution Context:** Place this file at `D:\08_VIBECODE_PROJECT\djlibandro\PENYEMPURNAAN_PROMPT_V2.md`. Move the previous `PENYEMPURNAAN_PROMPT.md` to `docs\arsip\prompt\` at the start (it is fully merged here; do not run it separately).
> **Devices (all connected at once):** Samsung Galaxy J7 Prime (physical, USB), AVD `J7Prime_API27` (to be created, §0.3), AVD `Medium Phone` Android 16 / API 36 (already exists in the Antigravity Device Hub). **Every adb command MUST use `-s <serial>`** (§0.2).
> **Operating Agent:** Antigravity. Use the strongest available model for A7 (§3.2, Appendix B).
> **Invocation Directive:** *"Read `ACUAN.md`, `desktop\ACUAN.md`, `docs\LOG-SESI.md`, `docs\design\tokens.md`, `docs\koordinasi\*`, then execute `PENYEMPURNAAN_PROMPT_V2.md` autonomously from Cycle-2 Phase C0 to C7. Report to Malik in simple Indonesian."*
> **Priority order (Malik):** (1) UI/UX smoothness, (2) bug-free & stable, (3) fast & battery-friendly on J7, (4) documentation & clean code. Higher beats lower when they conflict.

### WHY CYCLE 2 EXISTS
Cycle 1 (Phases 0–8, HEAD `72d23da`) reported everything as done. Reading that report against this prompt shows **claims without evidence paths, several mandated items never mentioned (G1/G3/G4/G6/G7), no version bump, no re-run of the adb suite on the release build, and an "independent" audit written by the implementer.** Cycle 2 therefore (a) **re-proves or rejects** every Cycle-1 claim, (b) closes the gaps, (c) adds the Spotify-style shuffle, and (d) uses an emulator lab so tests are repeatable and destructive tests are safe. **Nothing from Cycle 1 is trusted until re-proven (Law 11).**

### EXECUTIVE MISSION STATEMENT
Transform **djlibandro (Android)** and **DJ Crate (Desktop)** into rock-solid, commercial-grade audio-curation software. Eliminate visual stutter, layout shifts, unhandled gestures and dropped inputs on resource-constrained hardware (Samsung Galaxy J7 Prime, Android 8.1.0, 3 GB RAM). Keep B1/B2 fixed **with proof**, ship shuffle that behaves like Spotify's, and make the whole project documented, tested and tidy.

---

## 0. PRE-FLIGHT VERIFICATION & ENVIRONMENT CHECK

Before any code, script, or configuration is examined or altered, the agent must execute and log the following checks:

### 0.1 Critical File Existence Audit
The agent must verify that all foundational source files and assets exist:
1. `ACUAN.md` & `desktop\ACUAN.md` (System Specifications & Architectural Invariants)
2. `PRD.md` & `RENCANA_FITUR_BARU.md` (Product Requirements & Feature Freezes)
3. `docs\design\tokens.md` & `apple-music.design.md` (Design System & Color Tokens)
4. `docs\LOG-SESI.md` (Historical Session Worklogs)
5. `Screenshot_2026-10-28_212316_105.mp4` (Malik's ground-truth bug recording, 42 s, B1+B2; note the **underscore** before `105`; look in the repo root, then `_uji_adb\penyempurnaan\2026-10-28\bukti_malik\`)
6. `app\build.gradle.kts` & `gradle.properties` (Build Tooling & Signing Configs)
7. Cycle-1 artifacts: `docs\koordinasi\{BASELINE,PAPAN,CHECKPOINT,AUDIT-A7,BUKU-CAKUPAN}.md`, `docs\bug\*`, `desktop\evidence\2026-10-29\VERIFIKASI_2R.md`, `_uji_adb\penyempurnaan\*`. A missing Cycle-1 artifact is **not** a halt condition: record it as `CLAIM UNPROVEN` (§4.4).

*Failure Action:* If any file is missing, halt immediately, log the missing path in `docs\koordinasi\BASELINE.md`, and report to Malik. Do not attempt to guess or synthesize missing architectural files.

### 0.2 Device Matrix & ADB Rules
Run `adb devices -l`. Expect up to three entries. Record each serial in `docs\koordinasi\BASELINE.md`:

| Env | Serial (example) | Identify with | Role |
|---|---|---|---|
| **PHY-J7** | `<R58...>` | `getprop ro.product.model` = `SM-G610F`, `ro.build.version.release` = `8.1.0`, ABI `armeabi-v7a`/`arm64-v8a` | Final truth for jank, battery, memory, OEM behaviour, real feel. Real data of Malik lives here |
| **AVD-J7** | `emulator-55xx` | AVD name `J7Prime_API27` (`adb -s <serial> emu avd name`) | J7-profile emulator: functional/gesture/layout regression, destructive tests, seeded data |
| **AVD-36** | `emulator-5554` | AVD name `Medium Phone`, API 36 | Behaviour of `targetSdk=36` (edge-to-edge, notification permission, predictive back, FGS rules) |

Rules: (1) **every** adb/gradle-connected command carries `-s <serial>` (or `$env:ANDROID_SERIAL`); a bare `adb ...` with several devices attached is a violation. (2) Device lock (§3.2) is **per serial**. (3) On PHY-J7 also check `adb -s <serial> shell dumpsys battery` (level ≥ 30 % or AC) and record installed `versionName/versionCode` (`dumpsys package com.djlibandro | Select-String "versionCode|versionName"`). (4) Evidence files are prefixed `PHY_`, `AVDJ7_` or `AVD36_`.

### 0.3 Emulator Lab (Antigravity Device Hub / Android SDK) — build it in Phase C1
**What the emulator can and cannot prove (write this table into `docs\uji\PANDUAN-UJI-ADB.md`):**

| Can prove | Cannot prove (mark `PHY-J7 ONLY`) |
|---|---|
| Logic, state, gesture handling, layout shifts/flicker caused by recomposition or padding changes, Android 8.1 API behaviour, destructive tests (`uninstall`, `pm clear`, process kill, low-memory), seeded 10k-track data, Compose instrumentation tests, API 36 behaviour | Absolute speed/jank numbers (host-accelerated CPU/GPU), battery, thermals, Samsung OEM killers/Smart Manager, real Bluetooth, real touch feel. **Jank targets are judged on PHY-J7 only.** Emulator gfxinfo is recorded but labelled `EMULATOR-NOT-VALID-FOR-TARGET` |

**Step 1 — read the real phone profile** (save to `_uji_adb\penyempurnaan\<date>\C1\device_profile_j7.txt`):
```powershell
$p = "-s <PHY-J7 serial>"
adb $p shell wm size ; adb $p shell wm density
adb $p shell getprop ro.build.version.sdk ; adb $p shell getprop ro.product.model
adb $p shell getprop dalvik.vm.heapsize ; adb $p shell getprop dalvik.vm.heapgrowthlimit
adb $p shell "cat /proc/meminfo | head -n 1" ; adb $p shell getprop ro.product.cpu.abilist
```
Do **not** assume the screen size: expected ≈ 1080×1920 and ≈ 3 GB, but the measured values win. (Cycle-0 scripts that hard-code `720x1280` are wrong until verified against `wm size`.)

**Step 2 — create the AVD** (if the Device Hub UI can create it, use identical values):
```powershell
sdkmanager "system-images;android-27;google_apis;x86" "emulator" "platform-tools"
avdmanager create avd -n J7Prime_API27 -k "system-images;android-27;google_apis;x86" -d pixel_2 --force
# then edit %USERPROFILE%\.android\avd\J7Prime_API27.avd\config.ini (values from Step 1):
#   hw.lcd.width=<W>  hw.lcd.height=<H>  hw.lcd.density=<measured density>
#   hw.ramSize=3072   vm.heapSize=<measured heapgrowthlimit, MB>  hw.cpu.ncore=4
#   disk.dataPartition.size=8G  hw.keyboard=yes  hw.gpu.mode=auto  showDeviceFrame=no
```
If that system image is unavailable, use `default` instead of `google_apis` and log it. Boot once, then `adb -s <serial> shell getprop ro.build.version.release` must be `8.1.0`.

**Step 3 — ABI trap.** The app currently sets `abiFilters = armeabi-v7a, arm64-v8a` (`app\build.gradle.kts:31-32`) and API 27 x86 images have **no ARM translation**; an APK with native ARM libs fails with `INSTALL_FAILED_NO_MATCHING_ABIS`. After G7 (dead `analysis`/Essentia code removed) the APK should contain no `lib\` folder: prove with `tar -tf app-release.apk | findstr "lib/"` (or `apkanalyzer files list`). If a native lib remains, A0 adds a **debug-only** `x86` ABI via a Gradle property (`-PemulatorAbi=x86`) that can never reach the release variant; prove it with the same listing on the release APK.

**Step 4 — seed data without SoundCloud.** Add a **debug-only** seeder (`app\src\debug\...` or test fixtures; never `main`) that fills Room with 200 / 2 000 / 10 000 synthetic tracks (long titles, emoji, missing artist, 1-artist-heavy sets for shuffle tests, duplicates of title, tracks with no link). Prove it is absent from release: `apkanalyzer dex packages app-release.apk | findstr -i seed` returns nothing. Take a snapshot after seeding: `adb -s <serial> emu avd snapshot save clean_seeded`; restore between destructive tests with `adb -s <serial> emu avd snapshot load clean_seeded`.

**Step 5 — what is allowed on emulators.** Law 3's prohibition list **does not apply** to AVD-J7/AVD-36 (they hold no real data): `adb uninstall`, `pm clear`, fresh-install and upgrade-install (install 1.5.0 → install new, to prove **Room migration with data**) are required tests there. Privacy law 4 is relaxed (no personal notifications), but still no real account names in committed evidence. Evidence on PHY-J7 stays under all original laws.

**Step 6 — run order for every bug/feature:** AVD-J7 first (fast, repeatable, snapshot) → AVD-36 (version behaviour) → PHY-J7 last (truth + jank numbers). A result is `PROVEN` only when its required environments all pass; emulator-pass + phone-fail = `FAIL`.

**Step 7 — API 36 specifics to test on AVD-36:** edge-to-edge is enforced for `targetSdk ≥ 35` (status/navigation-bar insets on Inbox, Queue, sheets, mini/full player, snackbars); runtime `POST_NOTIFICATIONS` prompt and playback notification; predictive back on every screen and sheet; foreground-service `mediaPlayback` start/stop; media controls on lock screen; rotation. Findings are classified per §6.3 (many will be *Defect* on newer Android that Malik's J7 never shows).

---

## 1. NON-NEGOTIABLE OPERATIONAL LAWS & SAFETY PROTOCOLS

Every agent role must adhere strictly to these 10 inviolable laws:

1. **Evidence Precedes Implementation (Root Cause Mandatory):** No production code may be changed based on assumptions or surface symptoms. Every bug must have: (a) raw logcat trace, (b) isolated reproducing test, and (c) frame-by-frame video/screencap proof of failure before a fix is applied.
2. **Raw Command Outputs as Ground Truth:** Statuses such as `PASSED`, `FAILED`, or `VERIFIED` are invalid without raw terminal output or `file_path:line_number`. Any status lacking raw evidence will be stamped `UNPROVEN`.
3. **Zero-Data-Loss Backup Protocol:** Prior to any `adb install -r`, the database and app data must be safely backed up:
   ```powershell
   adb backup -f _uji_adb\penyempurnaan\$(Get-Date -Format yyyy-MM-dd)\backup_pre_install.ab -noapk com.djlibandro
   ```
   **Strictly Prohibited Commands:** `adb uninstall`, `pm uninstall`, `pm clear`, `run-as`, `git checkout -- .`, `git reset --hard`, `git clean -fd`, and `git push --force`.
   *Emulator exception:* on AVD-J7 / AVD-36 only, the adb prohibitions above are lifted (§0.3 Step 5). Git prohibitions still apply everywhere.
4. **Privacy & Screen Recording Cleanliness:** Before capturing screens or video via ADB, verify that the notification shade is cleared. Any media containing personal messages, contact names, or private notifications must be deleted and replaced with `uiautomator dump` or synthetic fixtures. Turn off `show_touches` upon completion.
5. **Atomic Commits & Green Pipeline:** Exactly one commit per verified subtask:
   `PN-<phase>-<n>: <concise description>`
   Every commit must have all unit and Compose tests passing. Committing with `--no-verify` is strictly forbidden.
6. **Strict Test-Driven Development (TDD):** Business logic requires JVM unit tests; UI states, gestures, and bottom sheets require Compose/Instrumentation tests. A bug fix is invalid unless accompanied by a test that demonstrably failed before the fix and passes afterward.
7. **Zero-Assumption Principle:** Every unwritten edge case must follow the Pre-Resolved Gate Decisions (§2). If an edge case is undefined and outside §2, escalate to Malik via formal prompt question.
8. **Strict Design Token Enforcement:** Zero arbitrary hexadecimal color codes (`#...`), custom pixel dimensions, or unsanctioned third-party libraries. All colors, radii, paddings, and typography must reference `docs\design\tokens.md` and `apple-music.design.md`.
9. **Subjective "Feel" Deferred to Malik:** Aesthetic fluidity, tactile satisfaction, and animation naturalness cannot be claimed by the AI. The AI measures quantifiable metrics (frame rendering time in ms, dropped frames, memory allocations). Final feel sign-off belongs exclusively to Malik.
10. **Deterministic Evidence Hierarchy:** All outputs must be saved strictly to:
    - Mobile: `_uji_adb\penyempurnaan\<YYYY-MM-DD>\<subtask_id>\`
    - Desktop: `desktop\evidence\<YYYY-MM-DD>\`

### 1.0 Additional Laws for Cycle 2 (11–15)
11. **Cycle-1 claims are untrusted.** Every "done/verified/0 jumps" statement from the previous report is `UNPROVEN` until re-proven with a raw command output or a file path that exists (§4.4). A claim that fails re-proof is `CLAIM REJECTED` and its item is reopened.
12. **A7 must be independent.** The implementer may not write or approve `AUDIT-A7.md`. A7 runs in a **fresh conversation/context** (Malik opens *New Conversation* in Antigravity; use Appendix B text, ideally on the strongest available model), reads the repo and evidence directly, and is **not** given the implementer's conclusions first. A7's file lists the claims it re-checked and the raw output of each check.
13. **No script-generated sign-offs.** Scripts may *list* files (e.g. build the skeleton of `BUKU-CAKUPAN.md`) but may never write a `DITINJAU`/`PASSED`/`LULUS` status. A status is written by a role after reading the file/evidence, with a one-line finding (or "no finding after reading lines X–Y") and the reviewing role.
14. **Feature mandate.** Only features explicitly specified in this document may be added (Shuffle §4.3, Diagnostics G3, haptics G4, shortcuts G6). Anything else goes to `RENCANA_FITUR_BARU.md` as a proposal, not code.
15. **Honest scope.** Anything that cannot be tested in the current lab (other OEMs, other Android versions, real Bluetooth, thermals, feel) is written `TIDAK TERBUKTI` or `PERLU MALIK`. Never claim "no bug possible".

### 1.1 Rollback & Safeguard Protocol
If a code modification causes unexpected regressions, build breaks, or performance degradation:
1. Revert exclusively the files touched in that specific subtask using targeted Git checkout for those specific, **uncommitted** paths: `git checkout HEAD -- <path/to/file>` (never for committed work; a committed regression is fixed with a new commit).
2. Do not use global reset or stash.
3. Log the failed hypothesis, the error output, and the rollback rationale in `docs\koordinasi\PAPAN.md`.

---

## 2. PRE-RESOLVED DECISIONS & GATE REQUISITES (G1 – G8)

The following architectural and product decisions have been ratified by Malik and are locked into the system. The agent must proceed without pausing for re-confirmation:

| Gate | Domain | Decision | Operational Mandate |
|---|---|---|---|
| **G1** | Language & Localization | **English for App UI; Indonesian for Documentation** | All in-app strings, buttons, dialogs, toasts, and accessibility labels must reside in `strings.xml` in clear, idiomatic English. All technical docs, architecture notes, and progress logs remain in Indonesian. |
| **G2** | Error Handling | **Friendly, Actionable Messages (No Tech Slop)** | Never display raw exceptions, HTTP 500/404 codes, or stack traces in UI components. Provide clear, empathetic, user-facing instructions (e.g., *"Connection lost. Tap to retry"* instead of *"SocketTimeoutException: failed to connect"*). |
| **G3** | Crash Telemetry | **Local Diagnostics Screen (Offline & Private)** | Build a lightweight Diagnostics screen (accessible via Settings/About). Retain crash logs locally for 7 days with options to View, Copy, or Purge. Zero external analytics or network transmission. |
| **G4** | Haptics | **Subtle Haptic Feedback (User-Toggleable)** | Add light, crisp haptic feedback (`HapticFeedbackType.TextHandleMove` or short tactile tick) on swipe-to-select and primary button taps. Provide a global toggle in app settings to disable haptics. |
| **G5** | Desktop Theme | **Dark Mode Only (1:1 Mobile Parity)** | DJ Crate (Desktop) must strictly adhere to the Apple Music dark theme defined in `docs\design\tokens.md` (`#000000` canvas, `#1D1D1F` surface, `#F5F5F7` text). Do not implement Windows light theme. |
| **G6** | Desktop Packaging | **Portable Directory + Desktop Shortcut** | Package DJ Crate as a clean portable zip containing the standalone executable and web assets, paired with a PowerShell shortcut generator (`Create-Shortcut.ps1`). |
| **G7** | Legacy Code Pruning | **Clean Removal of Dead Audio Analysis Code** | Remove any residual build references, unused dependencies, or dead packages related to legacy BPM/Key analysis (`analysis\*`, native build flags) to minimize APK size and memory overhead. |
| **G8** | Final Sign-off | **Continuous Verification (No Artificial Wait)** | Mark rilis final as soon as all adb automated test suites, Compose tests, and Definition of Done checklists pass 100%. No 7-day waiting period. |

### 2.0 Gate implementation status (Cycle 1 reported none of G1, G3, G4, G6, G7 by name)
Phase C3 must produce `docs\koordinasi\GATE-STATUS.md`: for each of G1–G8 → `IMPLEMENTED` (with `file:line` / command output) or `MISSING` (then implemented in C3). Minimum proofs: **G1** `Text("` literal count and `strings.xml` key count before/after (old snapshot had 35 literals), no mixed language visible on any screen; **G3** Diagnostics screen reachable from Settings/About, view/copy/purge, 7-day retention, no network call (grep + manifest); **G4** haptic on swipe-select and primary buttons + a Settings toggle persisted across restart; **G5** desktop colours from tokens only; **G6** portable zip + `Create-Shortcut.ps1` produced and tested on a clean folder; **G7** `analysis\*`, `native\essentia-lite`, native build flags, unused dependencies removed, APK size/method-count/RAM before/after; **G8** n/a (no wait period).

### 2.1 Flexible Locks Clause
The following structural decisions are locked by default:
- BPM and Key fields remain deleted and must not be restored.
- Track completion triggers immediate playback of the next sequential track.
- The Scan action within an account continues to scan all configured sources.
- No automated backup/restore for the main Library database.
- Crate downloads remain separate from Library crates.
- SQLite Room migrations must remain explicit and non-destructive (no `fallbackToDestructiveMigration`).

*Adjustment Protocol:* If an agent determines that modifying a locked decision is mathematically or architecturally necessary to resolve a critical flaw, it must draft a formal RFC in `docs\koordinasi\RFC-<topic>.md` detailing the problem, proposed solution, and blast radius. The change may only proceed after Malik signs off.

---

## 3. MULTI-AGENT ARCHITECTURE & AUTONOMOUS COORDINATION

Execution is orchestrated across 8 specialized agent roles. All inter-agent communication is written and asynchronous, logged to `docs\koordinasi\PAPAN.md`.

```mermaid
flowchart TD
    A0["A0: Coordinator & Integrator\n(Owns Gradle, Builds, Commits, ADB Locks)"]
    A1["A1: Android Bug Hunter\n(Root Cause, Logcat, BUG-REGISTER.md)"]
    A2["A2: Motion & UI/UX Engineer\n(Compose State, Gestures, Tokens)"]
    A3["A3: J7 Performance Specialist\n(Baseline Profiles, Memory, Jank, GC)"]
    A4["A4: Desktop Parity Specialist\n(DJ Crate, WebView2, PyInstaller)"]
    A5["A5: QA & Test Automation\n(JVM, Compose Tests, ADB Automation)"]
    A6["A6: Documentation & Sanitizer\n(Docs, Archival, Link Integrity)"]
    A7["A7: Adversarial Red Team\n(Challenges Hypotheses, Edge Case Attacks)"]

    A0 --> A1
    A1 -->|Bug Dossier & Failing Test| A2
    A2 -->|Implementation & Compose Test| A5
    A5 -->|Regression Proof| A7
    A7 -->|Audit Approval / Challenge| A0
    A0 -->|Performance Budget Check| A3
    A0 -->|Desktop Verification| A4
    A0 -->|Documentation Review| A6
```

### 3.1 Role Directory & Ownership Matrix
- **A0 (Coordinator & Release Engineer):**
  - *Exclusive Ownership:* `build.gradle.kts`, `settings.gradle.kts`, `app\build.gradle.kts`, `docs\koordinasi\PAPAN.md`, `docs\koordinasi\CHECKPOINT.md`, final Git commits, and all ADB installation routines.
  - *Duty:* Maintains synchronization, assigns lock tickets, validates that all checklist criteria are satisfied before advancing phases.
- **A1 (Android Bug Hunter):**
  - *Read-only on source code; writes to:* `docs\bug\*`, `BUG-REGISTER.md`.
  - *Duty:* Reconstructs bugs from video/logcat, isolates exact code lines, formulates falsifiable hypotheses, writes reproduction steps.
- **A2 (Motion, Gesture & UI/UX Android Specialist):**
  - *Exclusive Ownership:* `app\src\main\java\com\djlibandro\ui\inbox\*`, `ui\components\*`, `ui\mytag\*`, `ui\theme\*`.
  - *Duty:* Re-architects Compose states, eliminates recomposition churn, repairs swipe gestures, implements token-accurate Apple Music styling.
- **A3 (J7 Hardware Performance & Battery Specialist):**
  - *Exclusive Ownership:* Baseline Profiles, `LazyColumn` item recycling, image downsampling bounds, GC pause analysis, `docs\performa\*`.
  - *Duty:* Ensures zero frame drops (>16ms) on Exynos 7870, reduces cold-start overhead, bounds Coil disk cache to 25 MB RGB_565.
- **A4 (Desktop Parity Specialist):**
  - *Exclusive Ownership:* `desktop\web\*`, `desktop\core\*`, `desktop\tests\*`.
  - *Duty:* Executes Appendix A (Desktop 2R verification), guarantees visual/behavioral token parity with mobile, audits PyInstaller security.
- **A5 (QA & Automation Engineer):**
  - *Exclusive Ownership:* `app\src\test\*`, `app\src\androidTest\*`, `scripts\uji_adb\*`.
  - *Duty:* Authors automated PowerShell ADB test drivers, validates edge cases, enforces TDD discipline.
- **A6 (Documentation & Repository Sanitizer):**
  - *Exclusive Ownership:* `docs\*`, `README.md`, `CHANGELOG.md`, `_arsip\*`.
  - *Duty:* Migrates obsolete prompts and uncommitted tools to `_arsip\`, verifies every markdown hyperlink, maintains `BUKU-CAKUPAN.md`.
- **A7 (Adversarial Red Team / Quality Auditor):**
  - *Read-only on all files; writes to:* `docs\koordinasi\AUDIT-A7.md`.
  - *Duty:* Attacks all proposed bug fixes, tests for boundary breaks (e.g., rapid multi-finger taps, zero-byte files, DNS drops), challenges A1's hypotheses.

### 3.2 Coordination Protocols & Hardware Locking
1. **Device Lock Ticket:** Only one agent may interact with the physical Samsung device at any given moment. An agent must create `docs\koordinasi\KUNCI_HP.txt` containing its role ID and timestamp before running ADB commands, and delete it immediately upon test completion.
2. **File Isolation:** No two agents may modify the same source file concurrently.
3. **Session Checkpoint Protocol:** At the conclusion of each subtask, A0 updates `docs\koordinasi\CHECKPOINT.md`:
   ```markdown
   # SESSION RESUME CHECKPOINT
   - Last Active Phase: Phase 2 (Bug Reproduction)
   - Completed Commits: PN-0-1, PN-0-2, PN-2-1
   - Current Task: B1 Compose gesture reproduction
   - Device Status: J7 Prime connected, APK v1.5.0 build 21 installed
   - Active Lock: None
   - Blocking Issues: None
   ```

---

## 4. DETAILED BUG DOSSIERS & ROOT-CAUSE RESOLUTION

> **Cycle-2 status:** B1 and B2 are *claimed fixed* in Cycle 1 (commit `edbaed8`: custom horizontal pointer drag, padding decoupled, wizard state in Compose snapshot state + `rememberSaveable`, 200 ms debounce). The "Verified in Code" statements below were **hypotheses written before proof**; the dossiers `docs\bug\B1-DOSIER.md` / `B2-DOSIER.md` must show the actual proof. Acceptance criteria below stay valid and must be re-proven on AVD-J7, AVD-36 **and** PHY-J7 (§4.4 V1–V2). New code in the fix (custom gesture) gets its own edge-case review: multi-finger, fling, RTL, TalkBack swipe actions, scroll-vs-swipe conflict, accidental diagonal drags.

### 4.1 Bug B1: Inbox Row Swipe-to-Select Layout Shift & Visual Jitter
- **Symptom Analysis (from Malik's 42s video recording):**
  In the Inbox account drill-down, performing consecutive leftward swipes on track rows causes the list to jump erratically, flash black background seams, truncate track typography (e.g., rendering fragmented strings like *"OVE FOUND LOVE"*), and shift the list viewport unexpectedly. The selection bottom bar (*"N selected / Move to Queue"*) pops in and out jerkily.
- **Root-Cause Architectural Breakdown (Verified in Code):**
  1. `app\src\main\java\com\djlibandro\ui\components\SwipeSelectRow.kt`:
     Uses `SwipeToDismissBox` with `confirmValueChange = { ... false }`. In Material3, returning `false` forces the dismiss state to snap back. However, the internal snap-back animation conflicts with the pointer input velocity tracker, resulting in a sudden, un-interpolated positional snap.
  2. `app\src\main\java\com\djlibandro\ui\inbox\InboxScreen.kt` (lines 408–413):
     ```kotlin
     val listBottomPadding = LocalListBottomInset.current + if (selectedIds.isNotEmpty()) 64.dp else 0.dp
     LazyColumn(
         state = listState,
         contentPadding = PaddingValues(bottom = listBottomPadding),
         modifier = Modifier.fillMaxSize()
     )
     ```
     When the first item is selected, `selectedIds` transitions from empty to non-empty. This immediately updates `listBottomPadding` by +64dp, forcing a full measure-and-layout pass on the `LazyColumn` in the exact frame where the user's finger is completing the swipe gesture!
  3. **Recomposition Cascades:**
     `TrackRow` observes `selectionActive` (derived from `selectedIds.isNotEmpty()`). Changing selection state re-evaluates every visible item, altering row horizontal constraints to display checkboxes and shifting text boundaries.
- **Required Architectural Remedy:**
  - Decouple `LazyColumn` content padding from transient selection counts. Reserve constant bottom inset buffer or animate padding using layout-safe offset modifiers.
  - Replace the hacky `SwipeToDismissBox(confirmValueChange = false)` with a dedicated, custom pointer-input modifier (`Modifier.pointerInput`) or a stable horizontal drag state with spring interpolation that never alters underlying layout bounds.
  - Implement stable item keys and isolate selection state reading down to the individual `TrackRow` checkbox without invalidating the parent item slot.
- **Definition of Done for B1:**
  - 20 consecutive swipes (alternating fast/slow, top/middle/bottom of list, with audio playing, during active scroll deceleration) produce **0 dropped frames > 16ms** and **0 layout jumps**.
  - Frame-by-frame video verification confirms zero text truncation or background flickering.
  - Compose UI test asserts that toggling selection does not trigger recomposition of non-targeted rows.

---

### 4.2 Bug B2: MyTag Genre/Vocal Wizard First-Tap Freeze & Multi-Step Skip
- **Symptom Analysis (from Malik's video recording):**
  When opening the MyTag bottom sheet for a track, tapping **Ya (Yes)** or **Tidak (No)** on the Genre wizard yields no visual response on the first touch (the button ripple fires, but the question text remains static). After repeated taps, the wizard abruptly skips multiple steps or jumps directly to the energy/summary screen with unpredictable tag assignments.
- **Root-Cause Architectural Breakdown (Verified in Code):**
  1. `app\src\main\java\com\djlibandro\ui\mytag\MyTagSheet.kt` (lines 130–135 & 250–270):
     ```kotlin
     val genreWizard = remember { GenreWizard() }
     // ...
     onClick = {
         genreWizard.answer(false)
         if (genreWizard.result != null) {
             selectedGenre = genreWizard.result
         }
     }
     ```
     `GenreWizard` is a plain Kotlin class holding mutable internal properties. It is NOT backed by Compose `State` or `SnapshotStateList`.
     When `genreWizard.answer(true/false)` is called on questions 1 and 2, `genreWizard.result` is still `null`. Therefore, **no Compose state variable changes value**.
     Compose sees zero snapshot state modifications and skips recomposition entirely! The UI remains frozen displaying question 1. The user, assuming the tap failed, taps repeatedly. When an unrelated recomposition eventually fires (or `result != null` is reached), all accumulated state advances trigger simultaneously, skipping steps.
  2. **Touch Competition in ModalBottomSheet:**
     The `Column` inside `ModalBottomSheet` has `.verticalScroll(rememberScrollState())`. On Android 8.1, vertical scroll gesture recognition intercepts the initial touch-down event, causing tap delays.
- **Required Architectural Remedy:**
  - Elevate wizard state into an observable Compose state model: either embed observable `mutableStateOf` / `StateFlow` inside a ViewModel or wrap wizard progression in a dedicated `rememberSaveable` state holder with a custom `Saver`.
  - Ensure every tap on `answer()` synchronously emits a new immutable state containing the incremented question index, updated breadcrumbs, and selected tag.
  - Add tap debounce protection (disallowing duplicate click events within 200ms) while guaranteeing instantaneous visual response (<=50ms button press animation).
  - Verify identical patterns in `VocalWizard`, `EnergySelection`, and all bottom-sheet dialogs across the codebase.
- **Definition of Done for B2:**
  - Compose test verifies: Tapping Ya on question 1 synchronously updates the question text to question 2 in the very next composition frame.
  - Screen rotation / configuration change while wizard is half-answered preserves all answers without resetting.
  - 30 consecutive ADB tap cycles yield 100% deterministic progression matching `MyTagRules.kt` tables with zero skipped questions.

---

### 4.3 Feature S — Spotify-style Shuffle (mandated by Malik)

**Honesty note:** Spotify's internal algorithm is proprietary. This spec reproduces its *observable behaviour*; do not claim to replicate their code.

**Verified facts about the current code (re-verify at the start of C4):** playback is **index-based over the visible list**, not an ExoPlayer playlist. `player\PlaybackOrder.kt` has `nextPlayIndex(ids, currentId, lastIndex)` / `previousPlayIndex(...)`; `player\DjForwardingPlayer.kt` forwards `seekToNext/Previous` and returns `hasNextMediaItem() = true`; `AudioPreviewPlayer.kt` handles `STATE_ENDED` (auto-play next is a **locked** decision, §2.1); `TrackPlaybackLauncher.play(track)` resolves the stream then calls `playPreview`. No shuffle/repeat exists (grep `shuffle|repeat` returned only UI animation code). Find all call sites with `grep -rn "nextPlayIndex\|previousPlayIndex"` and list them in the dossier.

**Ratified behaviour (S1–S15):**

| ID | Rule |
|---|---|
| S1 | **Toggle** in the full-screen player (≥ 48 dp, token accent when ON **plus** a small dot so state is not colour-only, `Role.Switch`/toggleable semantics, `contentDescription` "Shuffle on/off", haptic per G4, animation ≤ 150 ms). Also a **Shuffle** button at the top of **Queue** and **Crate detail** (starts shuffled playback of that list). No toggle on the mini player; nothing on desktop (S15) |
| S2 | **Scope = the playback context**: the list playback started from (Inbox account list with its active filters, Queue, Crate, Library list). Never global |
| S3 | Tapping a specific track while shuffle is ON plays **that track first**, then the rest in random order. The list-header Shuffle button starts with a random track |
| S4 | **No repeats within a pass** (shuffle bag): Fisher–Yates over the remaining ids with an **injectable `Random`** (seeded in tests) |
| S5 | **Artist spread (best effort):** avoid the same artist back-to-back whenever another artist remains; never block (if impossible, allow). Deterministic for a given seed. Document the algorithm in `docs\ARSITEKTUR.md` |
| S6 | **Next** = next id in the shuffled order. **Previous** = last **actually played** track (history stack); keep the existing "restart current track" semantics of Previous (read `DjForwardingPlayer`/`AudioPreviewPlayer` first and reuse them); empty history → restart current |
| S7 | **End of pass:** bag exhausted → playback ends exactly like end-of-list does today (locked decision unchanged). **Repeat modes are out of scope**; write a proposal in `RENCANA_FITUR_BARU.md` |
| S8 | **Toggle mid-play:** ON → the current track keeps playing (no restart/seek/flicker) and becomes position 0; all *other* context tracks are shuffled (including ones played earlier). OFF → current keeps playing; "next" is the item after it in the **original** list order |
| S9 | **Persistence:** ON/OFF survives app restart and process death using the project's existing preference mechanism (no new dependency). The shuffled order is regenerated, never stored |
| S10 | **Live list changes:** tracks removed (Done / Not done / Move to Queue / delete / filter change) leave the bag without reordering the others; newly appeared tracks are inserted at a random position among the unplayed; if the **current** track disappears, continue with the next bag item (no gap, no repeat, no skip of a different track). Sequential mode keeps its existing `lastIndex` logic |
| S11 | **Failures:** an unplayable track shows one friendly message (G2) and auto-skips; after **3 consecutive** failures stop with a clear message — never an infinite loop |
| S12 | **External controls obey shuffle:** notification, lock screen, `KEYCODE_MEDIA_NEXT/PREVIOUS` (headset/Bluetooth) all go through the same order logic. Expose `shuffleModeEnabled` coherently through the Media3 session if feasible (`COMMAND_SET_SHUFFLE_MODE`); if not, document why |
| S13 | **Performance:** building the order for 10 000 ids ≤ 20 ms on JVM; measure on PHY-J7 and record (proposal ≤ 100 ms; move off the main thread if > 8 ms); O(n) memory |
| S14 | Strings in `strings.xml` (English, G1): "Shuffle", "Shuffle on", "Shuffle off" |
| S15 | **Out of scope:** repeat modes, "smart shuffle"/recommendations, queue-reorder UI, desktop. (Adding any of them violates Law 14) |

**Architecture:** a pure-Kotlin, Android-free `player\ShuffleOrder.kt` (+ `PlaybackContext` glue) with an immutable-snapshot API (`start(ids, currentId, random)`, `next()`, `previous()`, `onListChanged(ids)`, `setEnabled(...)`) so it is 100 % JVM-testable. `PlaybackOrder.kt` stays untouched for sequential mode; call sites choose the strategy. One source of truth for "what plays next" for UI buttons, notification, headset keys and auto-advance.

**Tests (write first, see them fail, then implement — Law 6):**
- *JVM unit:* output is a permutation of the context; no repeats in a pass; current track first after toggle ON; OFF resumes original order from current; Previous reverses history exactly; seeded determinism; artist-spread holds when feasible and degrades safely when not (e.g. one artist = 80 % of tracks); list mutation cases (remove current / remove played / remove unplayed / add / filter shrink to 0, 1, 2); duplicates in ids; 0/1/2-track contexts; 3 consecutive failures stop; 10 000 ids timing; statistical position-uniformity of a fixed track over 5 000 seeded shuffles within a stated tolerance (fixed seeds, never flaky).
- *Compose (androidTest):* toggle semantics and `contentDescription`, state survives rotation, button ≥ 48 dp, list-header Shuffle starts playback.
- *adb scenarios (all three environments):* seeded 200-track Queue: shuffle ON, 50× `KEYCODE_MEDIA_NEXT` via `adb shell input keyevent`, log the played ids → assert 0 repeats; toggle OFF/ON 20× while playing without audio glitch; kill process → restart → toggle state restored; remove current track while shuffled; notification next/previous; screen off 10 min with shuffle ON (PHY-J7); rapid next 10×/s and toggle 20×/s (A7 attack); stream-failure chain.
- *Evidence:* ids played, screen recording of the toggle and of list-header Shuffle, `gfxinfo` before/after on PHY-J7 (shuffle must not add jank).

**Definition of Done S:** all tests above green; 0 repeats in 50 consecutive nexts on 200 tracks (all 3 envs); toggle never restarts the current track; shuffle state restored after process death; no new jank vs baseline on PHY-J7; `PERLU MALIK`: does the shuffle *feel* like Spotify (Malik's call).

### 4.4 Cycle-1 Claims Audit (Phase C2) — re-prove every row

Result per row: `CONFIRMED` (raw proof attached) / `CLAIM REJECTED` (reopen + fix) / `UNPROVEN`. Write to `docs\koordinasi\CLAIMS-AUDIT.md`.

| ID | Cycle-1 claim / gap seen in the report | How to re-prove |
|---|---|---|
| V1 | B1: "20 swipes on J7: 0 layout jump" — **no evidence path given** | Re-run 20 swipes (fast/slow, top/mid/bottom, audio playing, during fling) on AVD-J7, AVD-36, PHY-J7; per-frame analysis; show a Compose/instrumentation test and prove it **fails on the pre-fix commit** and passes now (extract the pre-fix commit with `git archive`, never `stash/reset`) |
| V2 | B2: "30 taps: sync < 50 ms" — no evidence path | Same method; additionally rotate and kill process mid-wizard; check `VocalWizard`/Energy/Status steps and **every** `remember { <mutable object> }` in the repo (list them) |
| V3 | "337 JVM tests pass (+4)" — only 4 tests added for 2 bugs, no Compose/androidTest run reported | `gradlew test` raw count; `gradlew connectedDebugAndroidTest` on AVD-J7; list the 4 new tests and what each asserts |
| V4 | "Jank 2.63 %" — scenario, build type, device, baseline unstated | 3 runs each on PHY-J7: Inbox fling, swipe-select, wizard; report median and 90/95/99th percentile + "Janky frames"; baseline from the pre-fix commit built the same way |
| V5 | "Book of Coverage 100 %, 106 source files" — a `generate_buku_cakupan.py` script produced it; old snapshot had 108 `.kt` in `main` alone | Recount with `git ls-files` per category and reconcile to the number; confirm each row has a human finding + reviewer (Law 13); A7 deep-checks ≥ 20 random rows |
| V6 | Seven docs created in one batch (README, CHANGELOG, ARSITEKTUR, PERJALANAN, LAPORAN, PANDUAN-UJI, PANDUAN-PENGGUNA) | Trace every number/fact to a source: LAPORAN figures → evidence files; PERJALANAN → `git log`; ARSITEKTUR → code; run an **independent** link checker (not the agent's own script) |
| V7 | `ACUAN.md` was edited in Phase 7 | `git diff 1764128..HEAD -- ACUAN.md desktop\ACUAN.md`; link-only edits are fine; any semantic change needs an RFC + Malik |
| V8 | G1, G3, G4, G6, G7 not mentioned in the report | §2.0 `GATE-STATUS.md` |
| V9 | Release APK still **v1.5.0 build 21**; Phase 8 shows only install + launch + package info (no re-run of adb suite); build needed many retries and a cleaned `packageRelease` | Prove APK built from clean HEAD (`git status`, `apkanalyzer manifest print`, version); keep R8 `mapping.txt`; run the **whole** adb suite on the *release* APK (R8 can break serialization/reflection); the new release is **v1.6.0** (shuffle) with a higher `versionCode` |
| V10 | `AUDIT-A7.md` written by the implementer in one step | Replace with a fresh-context audit (Law 12, Appendix B) |
| V11 | Manifest/security not mentioned | `allowBackup="true"` with empty `data_extraction_rules.xml`; `PlaybackService exported="true"`; permission list; decide, document, test |
| V12 | Desktop Phase 6 | `VERIFIKASI_2R.md` has the 52-row table, `app_window_v3.png` was **opened and described** (a–g), R2 table incl. 11 payloads, **import** fuzzing (huge/deep/invalid JSON, unknown spec version, 10 000-char title, duplicate ids), "Open all" count confirmation, missing-WebView2 message, single instance, real J7-exported `.djcrate` fixture in `desktop\tests\fixtures\` |
| V13 | Evidence hygiene | Scan `_uji_adb\` for recordings with personal notifications/names; delete or replace (Law 4); heavy files ignored by git |
| V14 | Emulator never used | Everything above re-run on AVD-J7/AVD-36 where applicable |

---

## 5. EXTENDED ANTI-SLOP & COMMERCIAL POLISH DIRECTIVE

The following 12 specific defects (observed in previous automated sessions) are strictly classified as AI Slop and must be actively audited and eradicated:

1. **Sluggish Animations:** Any transition or easing duration exceeding 300ms is forbidden. Use snappy 150–250ms curves (`FastOutSlowInEasing`).
2. **Color Incoherence:** Reject any hardcoded colors or off-palette grays. Strictly enforce the Apple Music palette: `#000000` (Canvas), `#1D1D1F` (Surface), `#2C2C2E` (Raised Surface), `#38383A` (Hairline Divider), `#FA243C` (System Red Accent).
3. **Layout Shift (Jank):** Elements popping into place, shifting list heights, or pushing adjacent icons when data loads or status updates.
4. **Toast/Snackbar Cascades:** Avoid stacking multiple toasts. Use a single, coordinated `SnackbarHost` with explicit dismiss actions.
5. **Touch Target Violations:** Any interactive component with touch bounds smaller than 48dp x 48dp (`Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)`) is a build violation.
6. **Text Truncation without Ellipsis:** Never allow text to clip awkwardly. Always set `maxLines` and `overflow = TextOverflow.Ellipsis`.
7. **Blank / Uncommunicative Loading States:** Never display empty black screens while data fetches. Provide subtle shimmer skeletons or token-styled progress indicators.
8. **Erratic Scroll Physics:** Prevent scroll containers from hitching or fighting nested scroll modifiers (e.g. nested vertical scroll inside swipe-to-dismiss).
9. **Abrupt Visibility Transitions:** Never let elements pop in/out without a crisp 150ms alpha fade (`AnimatedVisibility` with fade in/out).
10. **Font Size & Weight Chaos:** Adhere strictly to the typography scale in `tokens.md` (Headline: 32sp SemiBold, Title: 20sp SemiBold, Body: 15sp/13sp Regular).
11. **Inconsistent Padding & Margins:** All padding must conform to the 4dp grid (4dp, 8dp, 12dp, 16dp, 24dp, 32dp).
12. **Unprompted Feature Creep:** Agents must NEVER add unsolicited UI widgets, tabs, or settings not explicitly mandated by this document or PRD.

### 5.1 Tag & Status Badge Visual Specification
Status chips on both Mobile and Desktop must strictly match:
- `Proven`: White text on dark gray surface with `★` symbol.
- `Flopped`: Light gray text on dark gray surface with `✕` symbol.
- `Untested` / Custom: Subtle neutral gray with `•` symbol.
- **Absolute Rule:** Never render status text in green or red. Green is reserved solely for live download links (`#30D158`), and red is reserved solely for active Apple Music accents (`#FA243C`).

---

## 6. SYSTEMATIC FAULT ISOLATION, EDGE-CASE SCENARIOS & RECOVERY

The agent must execute systematic automated testing across these stress scenarios:

### 6.1 SoundCloud API & Network Resilience
- **Scraper Invalidation:** Inject mock responses simulating rotated SoundCloud API keys, HTTP 401 Unauthorized, HTTP 429 Too Many Requests, and Cloudflare challenge HTML.
- **Resilience Mandate:** The application must never crash or wipe cached track data. It must set scan status to `Error: Rate Limited` or `Error: Authorization Expired`, preserve existing database records, and allow user-initiated retry.
- **Link Validator Hardening:** Validate handling of redirect loops, soft-404 deletion landing pages, zero-byte audio streams, and dropped Wi-Fi connections midway through a 500-track scan.

### 6.2 Hardware Edge Cases & Samsung OEM Constraints
- **Low-Memory Killer (LMK):** Simulate OS memory reclamation (`adb shell am send-trim-memory com.djlibandro COMPLETE`) while the track list and player are active. Verify seamless state restoration via `rememberSaveable` and Room cache.
- **Background Audio Endurance:** Test continuous playback for >= 10 minutes with screen locked (`adb shell input keyevent 26`). Verify ExoPlayer service is not killed by Samsung Smart Manager / Battery Saver.
- **Audio Focus Interruption:** Inject incoming phone call simulations (`adb shell am start -a android.intent.action.CALL ...`) and verify audio pauses smoothly and resumes appropriately upon call termination.

### 6.3 Classification of Defect Findings
Every discovery must be categorized in `BUG-REGISTER.md` under one of four unambiguous headers:
1. **Defect (Bug):** Direct deviation from ACUAN/PRD specifications or data integrity violation. -> *Must be resolved with root-cause fix and regression test.*
2. **Design Flaw:** Code adheres to existing spec, but induces user friction or cognitive errors. -> *Documented, escalated to Malik, modified only with approval.*
3. **Spec-Compliant Behavior:** Expected application functionality working as originally engineered. -> *Recorded in register; no code changed.*
4. **Hardware Boundary (Device Limit):** Fundamental constraint of the Exynos 7870 SoC / 3 GB RAM on Android 8.1.0 (e.g. hardware decoder concurrency limits). -> *Mitigated via memory optimization and documented as known platform boundary.*

---

### 6.4 Checks lost or thinned during editing — restored

- **Manifest & security:** `allowBackup="true"` with a placeholder `data_extraction_rules.xml` → write real rules (exclude the Room DB if Malik does not want cloud backup; note it does not conflict with the "no Library backup feature" lock); `PlaybackService` `exported="true"` → prove it is required or set `false`; permission list is the minimum; no token/URL secrets in release logs; `keystore.properties`/`release.jks` untracked.
- **Static quality:** `gradlew lint` with no errors; StrictMode in debug (no disk/network on main thread); every `!!`, `TODO`, empty `catch`, `Log.*` reviewed (old snapshot: 24 empty catches, 4 `!!/TODO`, 7 `Log.*`, 35 string literals); Compose stability report skimmed for unstable parameters in list rows.
- **Display matrix (reversible):** `wm size`/`wm density` overrides and font scale 0.85×/1.3×/2×, gesture-nav vs 3-button, on-screen keyboard over the genre sheet; always restore (`wm size reset`, `wm density reset`, `settings put system font_scale 1.0`).
- **Storage & scale:** DB with 10 000+ tracks (file size, query time, `VACUUM` need), low-storage device, Coil cache stays ≤ 25 MB.
- **Dependencies & licences:** `docs\LISENSI.md` (name, version, licence), unused dependencies removed, outdated/vulnerable noted.
- **External risk register:** `docs\RISIKO.md` — SoundCloud endpoints/`client_id` scraping are unofficial and can break or violate terms at any time; Windows/WebView2 changes; J7 will not get updates.
- **Upgrade path:** install v1.5.0 → upgrade to the new build **with seeded data** on AVD-J7 → Room migration succeeds, data intact (this is the only safe place to test it).
- **Ruthless input:** 10 taps/s on every button, two simultaneous gestures, sheet open/close spam, back button during every animation.

---

## 7. DESKTOP INTEGRATION & APPENDIX A EXECUTION (DJ CRATE)

Execute Desktop validation strictly during Phase 6.

### 7.1 Appendix A: DESKTOP 2R Verification Suite
- **R1: Post-D2-R1 Visual Proof & Window Metrics:**
  1. Generate synthetic test fixture containing tracks with extreme metadata (ultra-long custom status >= 40 chars, combined genre+energy+vocal chips > 240px width, null tags, long titles).
  2. Launch DJ Crate in temporary isolated directory; capture WebView2 window rendering to `desktop\evidence\<date>\app_window_v3.png`.
  3. Validate DOM metrics via JavaScript evaluation:
     - `document.documentElement.scrollWidth <= document.documentElement.clientWidth` (zero horizontal window scrollbar).
     - Overlong chips correctly display CSS text ellipsis (`text-overflow: ellipsis`) and full text in tooltip `title`.
     - Verify status text colors do NOT use green or red.
- **R2: Security & Path Traversal Probe:**
  - Execute automated security test suite probing `get_crate(id)` and `delete_crate(id)` with adversarial payloads: `../../evil`, `..\..\evil`, `con`, `NUL`, empty string `""`, 65-character strings, `.hidden`.
  - Assert that all malicious requests return `None` or `False` safely without unhandled exceptions, and verify sibling crate files remain untouched.
- **R3: Test Accounting & Binary Verification:**
  - Audit all 52 unit tests in `desktop\tests`. Produce the exact 52-row accounting table comparing results against baseline commit `e9fe942`.
  - Check PyInstaller executable timestamp against source file modification times (`Get-Item dist\DJCrate\DJCrate.exe`).

### 7.2 Desktop ↔ Android Data Contract Verification
Export a genuine `.djcrate` file from the Samsung J7 Prime via SAF. Import it directly into DJ Crate Desktop. Verify that track titles, artist names, tags, Unicode characters, and download URLs deserialize with 100% fidelity without data loss or corruption.

---

## 7A. CYCLE 2 ROADMAP (this is the roadmap to execute)

```mermaid
flowchart LR
    C0["C0 Preflight\n+ device matrix"] --> C1["C1 Emulator Lab\n(AVD-J7, AVD-36)"]
    C1 --> C2["C2 Claims Audit V1-V14\n(re-prove Cycle 1)"]
    C2 --> C3["C3 Close gaps\nG1 G3 G4 G6 G7 + manifest"]
    C3 --> C4["C4 Shuffle S1-S15\n(TDD)"]
    C4 --> C5["C5 Regression matrix\nAVD-J7 > AVD-36 > PHY-J7"]
    C5 --> C6["C6 Docs + repo tidy\n+ release 1.6.0"]
    C6 --> C7["C7 Independent A7\n(fresh context)"]
```

| Phase | Work | Checkpoint (objective) |
|---|---|---|
| **C0** | `git status`, `git log -5` (expect HEAD `72d23da`), `gradlew test`, desktop `unittest` (52), §0.1 file check, §0.2 device matrix; move the old prompt to `docs\arsip\prompt\` | `BASELINE.md` updated with serials and counts; if `git status` is dirty or HEAD differs, report before continuing |
| **C1** | Build the Emulator Lab (§0.3 Steps 1–7), seed fixtures, snapshots, ABI check, `scripts\uji_adb\*.ps1` take `-Serial` | `AVD-J7` boots as 8.1.0 with the measured resolution/density/RAM; app installs and launches on both AVDs; evidence of each |
| **C2** | `CLAIMS-AUDIT.md` (§4.4) | Every V-row `CONFIRMED` / `CLAIM REJECTED` / `UNPROVEN`; rejected rows become tasks |
| **C3** | `GATE-STATUS.md`; implement every `MISSING` gate; manifest/security (§6.4); lint/StrictMode; reopened V-rows | Each gate has file:line or output proof; `gradlew test` green per commit |
| **C4** | Shuffle (§4.3) strictly test-first | S-DoD met in all three environments |
| **C5** | Re-run B1, B2, shuffle and the §6 scenarios on AVD-J7 > AVD-36 > PHY-J7; upgrade-path test; display matrix; performance table (PHY-J7 only) | `BUG-REGISTER.md` current; every row has env-tagged evidence; no unexplained difference between environments |
| **C6** | Docs update (§9; add shuffle, emulator lab, GATE-STATUS, CLAIMS-AUDIT, LISENSI, RISIKO); repo tidy (§10); bump to **1.6.0 / higher versionCode**; `CHANGELOG.md`; clean rebuild; `apksigner verify`; full adb suite **on the release APK** | Release APK built from a clean tree; suite output attached; links 0 broken (independent checker) |
| **C7** | Malik opens a fresh conversation with Appendix B; A7 audits independently; fixes for A7 findings; final report (Appendix C) | `AUDIT-A7.md` authored by the independent run; DoD (§12) all checked |

The Cycle-1 roadmap below is kept for history; its phases are **complete but unverified**.

---

## 8. CYCLE-1 ROADMAP (historical)

```mermaid
flowchart LR
    P0["Phase 0\nPre-Flight Audit"] --> P1["Phase 1\nBaseline & Setup"]
    P1 --> P2["Phase 2\nBug Hunt & Reproduction"]
    P2 --> P3["Phase 3\nClassification & Registry"]
    P3 --> P4["Phase 4\nRoot-Cause Resolution"]
    P4 --> P5["Phase 5\nCommercial Polish"]
    P5 --> P6["Phase 6\nDesktop Appendix A & Parity"]
    P6 --> P7["Phase 7\nDocs & Repo Sanitization"]
    P7 --> P8["Phase 8\nFinal DoD Verification"]
```

### Phase 0: Pre-Flight Audit & Baseline Recording
- Run §0 checks (hardware connectivity, critical files existence).
- Execute `.\gradlew test` (assert baseline 333 tests pass).
- Execute `python -B -m unittest discover tests` in `desktop` (assert 52 tests pass).
- Log baseline figures to `docs\koordinasi\BASELINE.md`.
- Initialize `docs\koordinasi\BUKU-CAKUPAN.md` listing every source file in the repository.

### Phase 1: Baseline Recording & Environment Setup
- Embed pre-resolved decisions G1–G8 into `docs\KEPUTUSAN.md`.
- Initialize `docs\koordinasi\PAPAN.md` and set active task to Phase 2.
- Generate pre-install ADB backup of `com.djlibandro`.

### Phase 2: Bug Evidence & Systematic Reproduction
- **For B1:** Isolate `SwipeSelectRow.kt` and `InboxScreen.kt`. Capture baseline `gfxinfo` and frame-by-frame screencaps demonstrating the jump. Write failing Compose test reproducing the layout jump.
- **For B2:** Isolate `MyTagSheet.kt`. Write failing Compose test proving that calling `genreWizard.answer()` fails to trigger recomposition on question 1.
- Log findings in `docs\bug\B1-DOSIER.md` and `docs\bug\B2-DOSIER.md`.

### Phase 3: Systematic Classification & Bug Register
- Run deep hunting scenarios (§6) across Inbox, Queue, Player, and Network.
- Populate `docs\bug\BUG-REGISTER.md` with every discovered defect classified under §6.3.
- Red Team (A7) signs off on reproduction validity.

### Phase 4: Architectural Root-Cause Resolution
- Apply fixes adhering strictly to §4.1 and §4.2.
- Verify failing tests now pass green.
- Re-run automated ADB test cycles on J7 Prime:
  - 20 consecutive swipes for B1 -> 0 layout jumps.
  - 30 wizard cycles for B2 -> 0 dropped taps or skipped steps.
- Commit fixes atomically: `PN-4-1: ...`, `PN-4-2: ...`.

### Phase 5: Commercial Standard Hardening & Performance Optimization
- Eliminate the 12 AI Slop anti-patterns (§5).
- Verify minimum 48dp touch targets across all screens.
- Run `dumpsys gfxinfo` during high-speed list scrolling; ensure jank percentage is <= 5%.
- Validate Coil disk cache limits (25 MB RGB_565).
- Audit and resolve all empty catch blocks and hardcoded text strings (moving UI strings to `strings.xml`).

### Phase 6: Desktop Verification (Appendix A) & Parity Hardening
- Execute Appendix A requirements (R1, R2, R3).
- Verify 1:1 token styling parity between Desktop and Mobile.
- Validate error resilience: missing WebView2 runtime prompt, single-instance enforcement, and corrupt `.djcrate` handling.

### Phase 7: Documentation Architecture & Repository Sanitization
- Complete all architectural and user documentation in `docs\` (§9).
- Clean repository root (§10): Move legacy prompts and untracked tools into `_arsip\`.
- Execute automated markdown link checker; confirm 0 broken links.

### Phase 8: Final Independent Audit & Release Sign-Off
- Full clean rebuild: `.\gradlew assembleRelease`.
- Verify release APK signature with `apksigner`.
- A7 conducts adversarial final audit across all acceptance criteria.
- Produce comprehensive final report (§12).

---

## 9. DOCUMENTATION ARCHITECTURE (OWNED BY A6)

All documentation must be drafted in clear, professional Indonesian (per Decision G1) and based solely on proven repository facts:

| Document | Path | Mandatory Scope |
|---|---|---|
| Master Readme | `README.md` | Architecture summary, folder structure, build & test guide, setup instructions. |
| Project Journey | `docs\PERJALANAN-PROYEK.md` | Chronological evolution from FIX 1 to current release, rationale, resolved bugs, version tags. |
| Technical Architecture | `docs\ARSITEKTUR.md` | Android layering, Room v1–v5 migration history, Media3 architecture, Compose state model, Desktop WebView2 architecture. |
| Decision Register | `docs\KEPUTUSAN.md` | Formal log of all architectural decisions, including Gate G1–G8 resolutions. |
| Bug Dossiers | `docs\bug\BUG-REGISTER.md` & `B-<id>.md` | Exhaustive defect register with symptoms, root-cause proofs, and regression commits. |
| Performance Benchmark | `docs\performa\LAPORAN.md` | Before/after cold-start timings, gfxinfo jank metrics, and memory footprints. |
| ADB Test Manual | `docs\uji\PANDUAN-UJI-ADB.md` | Step-by-step instructions for executing automated PowerShell test harnesses on J7 Prime. |
| User Guide | `docs\PANDUAN-PENGGUNA.md` | Clear, jargon-free manual for Malik covering curation, tags, and export workflows. |
| Desktop Manual | `desktop\README.md` | Setup, testing, and `.djcrate` specification reference. |
| Release Changelog | `CHANGELOG.md` | Keep-a-Changelog formatted release history. |

---

## 10. REPOSITORY ARCHIVAL & SANITIZATION PROTOCOL

To achieve commercial-grade repository cleanliness without losing valuable historical artifacts, the agent must adhere to the following file relocation protocol:

1. **Inventory Audit:** A0 and A6 audit all files in the repository root and document their usage in `docs\koordinasi\INVENTARIS.md`.
2. **Archival Movement (Never Delete History):**
   - Tracked files are moved using `git mv`.
   - Untracked directories and external tool bundles (e.g., `skills\`, `caveman-*`, `superpowers-*`, `ui-ux-pro-max-*`, `*.zip`) are moved using `Move-Item` to `_arsip\alat\`.
   - Historical prompts (`FIX-*_PROMPT.md`, `DESKTOP-*_PROMPT.md`) are moved to `docs\arsip\prompt\`.
   - Update `.gitignore` to reflect the new `_arsip\` location.
3. **Target Root Directory Layout:**
   Upon completion, the repository root must contain exclusively:
   - Source modules: `app\`, `desktop\`, `native\`, `gradle\`, `scripts\`
   - Documentation & archives: `docs\`, `_uji_adb\`, `_arsip\`
   - Configuration files: `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradlew`, `gradlew.bat`, `.gitignore`, `.gitattributes`
   - Canonical markdown specs: `README.md`, `ACUAN.md`, `PRD.md`, `CHANGELOG.md`, `RENCANA_FITUR_BARU.md`, `PENYEMPURNAAN_PROMPT_V2.md` (older prompt versions live in `docs\arsip\prompt\`)
4. **Link Integrity Check:** Run a validation script ensuring no document in `docs\` contains broken relative markdown links.

---

## 11. BOOK OF COVERAGE (§15 SPECIFICATION)

To prevent superficial fixes, the agent must enforce 100% file coverage accounting in `docs\koordinasi\BUKU-CAKUPAN.md`. Every source file in Android (`app\src\main\java\**\*.kt`, layout XMLs, manifests) and Desktop (`desktop\core\*`, `desktop\web\*`, `main.py`) must be cataloged:

| File Path | Core Responsibility | Used in Production? | Audited By | Findings / Remediation | Covering Tests | Status |
|---|---|---|---|---|---|---|
| `.../SwipeSelectRow.kt` | Swipe gesture wrapper | Yes | A2 / A7 | Fixed snap animation jump | `SwipeSelectRowTest.kt` | `DITINJAU` |
| `.../MyTagSheet.kt` | Tagging wizard sheet | Yes | A2 / A7 | Replaced unobserved class with Compose State | `MyTagSheetTest.kt` | `DITINJAU` |

*Status Rules:* A file may only be marked `DITINJAU` (Audited), `TIDAK DIGUNAKAN` (Unused - verified and scheduled for removal), or `DITUNDA` (Deferred - requires Malik's explicit written approval). Zero rows may remain blank upon final submission.

---

## 12. FINAL DEFINITION OF DONE & VERIFICATION CHECKLIST (CYCLE 2 — all items from Cycle 1 plus the following)

The entire mission is officially complete when, and only when, every item below is verified and checked:

- [ ] **B1 Resolution Verified:** 20 consecutive swipe selections on Samsung Galaxy J7 Prime yield 0 layout shifts, 0 text clippings, and 0 dropped frames (>16ms).
- [ ] **B2 Resolution Verified:** 30 consecutive MyTag wizard progressions yield immediate visual response (<=100ms) on first tap with 0 skipped steps.
- [ ] **Automated Test Suite Green:** `>= 333` Android JVM unit tests pass; new Compose gesture/state tests pass; 52 Desktop unit tests pass.
- [ ] **Appendix A Complete:** Desktop 2R verification executed; R1 visual proof, R2 security probe, and R3 test accounting fully documented.
- [ ] **Zero AI Slop:** All 12 anti-patterns eliminated; all touch targets >= 48dp; typography and colors match `docs\design\tokens.md` 100%.
- [ ] **Code Sanitization:** All dead BPM/Key analysis code removed; empty `catch` blocks properly handled or logged; zero hardcoded raw user-facing strings.
- [ ] **Book of Coverage 100%:** Every Kotlin and Python source file reviewed and signed off in `docs\koordinasi\BUKU-CAKUPAN.md`.
- [ ] **Repository Sanitized:** Root folder pristine; obsolete prompts and tools safely archived under `_arsip\`; `.gitignore` updated; zero broken document links.
- [ ] **Signed Release Build:** Release APK successfully built with R8 minification enabled (`.\gradlew assembleRelease`), signed via `release.jks`, and verified with `apksigner`.
- [ ] **A7 Red Team Final Sign-off:** Independent adversarial audit signed off in `docs\koordinasi\AUDIT-A7.md`.

**Cycle-2 additions (all must be checked):**
- [ ] **Claims Audit complete:** every V1–V14 row has a result and raw proof; no row left `UNPROVEN` without Malik's written acceptance.
- [ ] **Emulator Lab operational:** `J7Prime_API27` matches the measured phone profile; seeded snapshot exists; scripts take `-Serial`; evidence is env-tagged.
- [ ] **Shuffle S1–S15 delivered:** tests green on JVM + Compose + adb in all three environments; 0 repeats in 50 nexts (200 tracks); toggle never restarts the playing track; state survives process death; no new jank on PHY-J7.
- [ ] **Gates G1–G8** each `IMPLEMENTED` with proof in `GATE-STATUS.md`.
- [ ] **API 36 behaviour** (edge-to-edge insets, notification permission, predictive back, FGS) tested and classified.
- [ ] **Upgrade path** v1.5.0 → new build with data intact (Room migration) proven on AVD-J7.
- [ ] **Release 1.6.0**: higher `versionCode`, R8 `mapping.txt` stored, built from a clean tree, the **full adb suite re-run on the release APK**.
- [ ] **Independent A7 audit** produced in a fresh conversation (Law 12); implementer did not edit it.
- [ ] **Manifest/security decisions** documented (`allowBackup`, exported service, permissions); `LISENSI.md`, `RISIKO.md` exist.
- [ ] **No auto-generated sign-offs** (Law 13): sampled rows of the Book of Coverage hold up under A7's deep check.
- [ ] **Honest limits written:** every `PHY-J7 ONLY`, `TIDAK TERBUKTI`, `PERLU MALIK` item listed in the final report.

---

## APPENDIX B — Prompt for the independent A7 (paste into a NEW conversation)

> You are A7, an adversarial auditor with **read-only** intent. Repository: `D:\08_VIBECODE_PROJECT\djlibandro`. Read `PENYEMPURNAAN_PROMPT_V2.md` §0–§4, §12 and `docs\koordinasi\CLAIMS-AUDIT.md`. Do **not** trust any summary; re-run commands yourself (`gradlew test`, desktop `unittest`, `git log`, `git ls-files`, `apkanalyzer`, `apksigner verify`, adb with explicit `-s <serial>` on the emulators). Tasks: (1) re-verify ≥ 10 random `CONFIRMED` rows of the Claims Audit with your own raw output; (2) deep-check ≥ 20 random rows of `BUKU-CAKUPAN.md` by reading the actual files; (3) attack B1, B2 and Shuffle with the hostile inputs listed in §4.3 and §6.4; (4) verify Gate proofs G1–G8; (5) confirm the release APK version, signature and that the seeder is absent. Write `docs\koordinasi\AUDIT-A7.md`: per check → command → raw output → verdict (`PASS/FAIL/UNPROVEN`), then a list of findings ranked by severity. Do not fix code; do not soften findings.

## APPENDIX C — Final report format and "PERLU MALIK"

**Report to Malik in simple Indonesian, no opening pleasantries:** one table `item → LULUS / GAGAL / TIDAK TERBUKTI / PHY-J7 ONLY → alasan satu kalimat → jalur bukti`; then: Claims Audit summary (how many confirmed/rejected/unproven and what was reopened), shuffle results (ids-played proof), per-environment performance table (PHY-J7 numbers only count), list of commits (hash), `git status --short`, and the **PERLU MALIK** list below.

**PERLU MALIK (feel tests agent cannot sign off):** (1) swipe-select on the J7: smooth, no flicker; (2) genre wizard: first tap responds instantly; (3) shuffle: does the order *feel* like Spotify (variety, artists not clumped), does toggling mid-song feel seamless; (4) list-header Shuffle buttons placement/readability; (5) haptics strength and the Settings toggle; (6) Diagnostics screen clarity; (7) desktop usability with mouse/keyboard at your usual window size. Agent prepares a one-page checklist; Malik reports findings; each becomes a `BUG-REGISTER.md` entry with a regression test before it is closed.
