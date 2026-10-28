# MASTER SPECIFICATION & EXECUTION PROMPT
## Commercial-Grade Hardening, Zero-Assumption Refinement, Multi-Agent Coordination, and Root-Cause Bug Resolution for djlibandro (Android) & DJ Crate (Desktop)

> **Execution Context:** Place this prompt at `D:\08_VIBECODE_PROJECT\djlibandro\PENYEMPURNAAN_PROMPT.md`.
> **Prerequisites:** Samsung Galaxy J7 Prime connected via USB (USB debugging enabled, screen awake, notifications cleared).
> **Operating Agent:** Antigravity (Google DeepMind Agentic Coding System).
> **Invocation Directive:** *"Read `ACUAN.md`, `desktop\ACUAN.md`, `docs\LOG-SESI.md`, `docs\design\tokens.md`, and execute `PENYEMPURNAAN_PROMPT.md` autonomously from Phase 0 to Phase 8."*

---

### EXECUTIVE MISSION STATEMENT
Transform **djlibandro (Android)** and **DJ Crate (Desktop)** into rock-solid, commercial-grade audio curation software. Eliminate all visual stutter, layout shifts, unhandled gestures, and dropped inputs on resource-constrained hardware (Samsung Galaxy J7 Prime, Android 8.1.0, 3 GB RAM). Resolve reported user bugs (B1: Inbox swipe row flicker; B2: MyTag wizard unresponsive tap and step skips) down to their mathematical and architectural root causes with strict TDD and regression proof. Ensure 100% code coverage accounting across both platforms, full documentation parity, and a clean repository structure.

---

## 0. PRE-FLIGHT VERIFICATION & ENVIRONMENT CHECK

Before any code, script, or configuration is examined or altered, the agent must execute and log the following checks:

### 0.1 Critical File Existence Audit
The agent must verify that all foundational source files and assets exist:
1. `ACUAN.md` & `desktop\ACUAN.md` (System Specifications & Architectural Invariants)
2. `PRD.md` & `RENCANA_FITUR_BARU.md` (Product Requirements & Feature Freezes)
3. `docs\design\tokens.md` & `apple-music.design.md` (Design System & Color Tokens)
4. `docs\LOG-SESI.md` (Historical Session Worklogs)
5. `Screenshot_2026-10-28_212316.105.mp4` (Malik's Ground Truth Bug Recording: 42s video showing B1 and B2)
6. `app\build.gradle.kts` & `gradle.properties` (Build Tooling & Signing Configs)

*Failure Action:* If any file is missing, halt immediately, log the missing path in `docs\koordinasi\BASELINE.md`, and report to Malik. Do not attempt to guess or synthesize missing architectural files.

### 0.2 Hardware & ADB Connectivity Audit
1. Run `adb devices -l` to verify exactly one physical device is attached: `SM-G610F` / `Samsung Galaxy J7 Prime`.
2. Run `adb shell getprop ro.build.version.release` -> Must return `8.1.0` (API 27).
3. Run `adb shell getprop ro.product.cpu.abi` -> Must return `armeabi-v7a` or `arm64-v8a`.
4. Run `adb shell dumpsys battery` -> Ensure battery level >= 30% or AC powered.
5. Record currently installed APK package metadata:
   ```powershell
   adb shell dumpsys package com.djlibandro | Select-String "versionCode|versionName"
   ```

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

### 1.1 Rollback & Safeguard Protocol
If a code modification causes unexpected regressions, build breaks, or performance degradation:
1. Revert exclusively the files touched in that specific subtask using targeted Git checkout for those specific paths: `git checkout HEAD -- <path/to/file>`.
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

## 8. STEP-BY-STEP EXECUTION ROADMAP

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
   - Canonical markdown specs: `README.md`, `ACUAN.md`, `PRD.md`, `CHANGELOG.md`, `RENCANA_FITUR_BARU.md`, `PENYEMPURNAAN_PROMPT.md`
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

## 12. FINAL DEFINITION OF DONE & VERIFICATION CHECKLIST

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
