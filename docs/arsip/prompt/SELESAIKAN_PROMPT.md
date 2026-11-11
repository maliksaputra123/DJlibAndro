# SELESAIKAN — CYCLE 4: Close every open item left by Cycles 1–3 (djlibandro Android + DJ Crate Desktop)

> **Use:** put at `D:\08_VIBECODE_PROJECT\djlibandro\SELESAIKAN_PROMPT.md`. New Antigravity conversation (strongest model, Teamwork enabled). Say: *"Read `ACUAN.md`, `desktop\ACUAN.md`, `docs\design\tokens.md`, `docs\koordinasi\*`, then `TOTAL_AUDIT_PROMPT.md` Part 0.D (Rule Charter) and Part I §1–§2 (laws, gates), then execute `SELESAIKAN_PROMPT.md` from X0 to X5. Report to Malik in simple Indonesian."*
> **Governance:** this file **adds work items and four small rules (X1–X4); it changes no law.** All laws, gates G1–G8, locked decisions, the Rule Charter (precedence ladder **C0**, Decision Protocol, C1–C38), squads (Part 0.B), evidence paths (C5), commit prefixes (Law 5: `PN`, `AU`, `CM`, `DOC`), metric definitions (C15) and the skills rules (Part II) in `TOTAL_AUDIT_PROMPT.md` stay in force. If anything here seems to conflict, follow C0, record it in `docs\koordinasi\CONFLICTS.md`, keep working. Do not edit `TOTAL_AUDIT_PROMPT.md` except to append a "Cycle 4 completed items" table at its end (`DOC-` commit).
> **Priority (Malik):** UI/UX smoothness > bug-free/stable > J7 speed/battery > docs/tidiness — applied only among options that pass the L1 hard gates (data loss, security/privacy, crash, locked decisions, safety bans).
> **Why this cycle exists:** Cycle 3's last report was honest about many gaps, but an independent reading of the code and report found: a **65.72 % janky-frame result on the J7's main scroll screen that was not flagged as a failure**, seam "proofs" that are single-layer tests (some with test names that do not exist), roll-up statuses better than their children, a lint rule switched off to pass the build, a hard-coded UI string after "0 hard-coded" was claimed, six requested skills never installed, an implementer-written audit standing in for the independent one, and several documents never created.

## 1. Starting facts (read from snapshot `djlibandrobest.zip`, HEAD `718e7b2` + the final commit(s) of Cycle 3) — **re-verify each in X0**

| Fact | Source / how to re-check |
|---|---|
| Release `1.6.0 (22)`; JVM tests 381, androidTest 19, desktop 52 (51 pass + 1 skipped `test_t5_tagged`) | count `@Test` / `def test_`; run suites |
| **Inbox scroll on PHY-J7: 776 frames, 510 janky (65.72 %), p50 19 ms, p90 25 ms, p95 28 ms.** Open player 3.49 %, toggle shuffle 0.84 %, tab switch 0.21 % | `_uji_adb\total_audit\2026-11-01\phy_j7\j7_gfxinfo_*.txt` |
| Shuffle build for 10 000 ids on PHY-J7: **67.30 ms** (spec: ≤ 20 ms on JVM; main-thread budget ≤ 8 ms, Part I S13); `ShuffleOrder.kt`/`PlaybackContext.kt` contain **no** dispatcher/thread hop | `s13_performance_benchmark.txt`; `grep Dispatchers` |
| `app\build.gradle.kts:90` `lint { disable += "LocalContextGetResourceValueCall" }` (KM-06) | file |
| `Navigation.kt:238` `Toast.makeText(context, "Unable to open link", …)` hard-coded; `audit_f7_strings.py` did not catch it | file + script |
| `AndroidManifest.xml` `PlaybackService` has `exported="true"` while `GATE-STATUS.md` and Part IV.6 say "not exported" | manifest, `git log -p -- app\src\main\AndroidManifest.xml` |
| `docs\audit\SEAMS-I1-I12.md` maps seams to tests that are **single-layer**, and to names not found in code: `LinkValidatorTest.testValidSoundCloudUrls`, `desktop\tests\test_crate_store.py` (file is `test_store.py`), `TestCrateFile::test_roundtrip`, `TestCrateStore::test_crud` | `grep -rn` each name |
| `docs\audit\L1.md`…`L9.md` are ≈ 400 bytes each; `L1-L9-CONSOLIDATED-AUDIT.md` calls itself `UNPROVEN`; `BUG-REGISTER.md` last dated 2026-10-28 (B1/B2 "ready to fix", no `AU-` rows) | `wc -c`, file |
| `.agent\skills` holds only caveman, no-ai-slop (with a custom `ANDROID-ADAPTATION.md`), ponytail, superpowers, ui-ux-pro-max. **Not present:** taste-skill (`design-taste-frontend`), anti-slop, impeccable, humanizer, stop-slop, avoid-ai-writing; no `.impeccable`, `DESIGN.md`, `PRODUCT.md`. `SKILLS.md` = all K0–K7 `UNPROVEN` | `find` |
| Missing docs: `SYSTEM-MAP.md`, `LISENSI.md`, `RISIKO.md`, `TEAMWORK.md`, `CONFLICTS.md`; `AUDIT-A7.md` (independent) does not exist (`SELFCHECK-IMPLEMENTER.md` is the implementer's own) | `ls` |
| Repo root strays: `shuffle\ids_played.txt` (**tracked by git**), `test_diag.ab` (47 B), `test_diag2.ab` (0 B) = failed backups, `PENYEMPURNAAN_PROMPT_V2.md` | `git ls-files`, `ls` |
| LinkValidator has no private/loopback host refusal; desktop `index.html` has no CSP | `grep` |
| The agent pressed the phone's "Back up my data" confirmation **by scripted tap** `(810,1837)` (admitted) | Cycle-3 report §10 |
| Devices: PHY-J7 `3300dae0968f937b` (SM-G610F, API 27, armeabi-v7a, 1080×1920 @480 dpi); AVD-J7 `emulator-5554` (x86, API 27); AVD-36 `emulator-5556` (x86_64, API 36); adb path from `ANDROID_HOME` | `adb devices -l` |

## 2. Four additional rules for this cycle (X1–X4; they refine, never relax, the master)

- **X1 Consent prompts are Malik's.** Anything that asks the *user* to consent on PHY-J7 (backup confirmation, permission dialogs, install prompts) is tapped by **Malik**, never by script. Scripts print "Tap *Back up my data* on the phone, then press Enter" and wait. This is an L1 safety rule (Law 3/4 family).
- **X2 Status roll-up = worst child.** A parent status (`U4a–U4c`, `F5`, `U6`…) may be `PROVEN` only if **every** child item is `PROVEN`; otherwise it takes the worst child label (`PENDING-PHY` / `UNPROVEN`). Roll-ups are written by a role who has read the children, never by a script (Law 13).
- **X3 Every test name cited must exist.** A script `scripts\verify_cited_tests.py` (Q-DOC/A5) extracts every test name/path from `SEAMS-I1-I12.md`, `GATE-STATUS.md`, `METRICS.md`, `BUKU-CAKUPAN.md` and fails (exit 1) if one is missing in the code. It must be proven by a planted bad name (red) then fixed (green). Run it in X4 and in the final report.
- **X4 A check that cannot fail is a defect.** Audit scripts (strings, seams, links, backup) must report **how many items they inspected** and must go red on a planted violation before they are trusted (see F5 in master Part IV).

## 3. Work items (priority → squad). Every item ends with proof under `_uji_adb\total_audit\<date>\<area>\<id>\` and a commit per Law 5.

### P1 — user-visible quality and false claims

**W1 — Inbox scroll jank (65.72 % on PHY-J7) — Q-UI + Q-DOM, A3-style measurement by A5**
- *Reproduce first (Law 1/C2):* **official release APK** on PHY-J7, same Wi-Fi state and brightness, battery temperature noted; scenario = fling-scroll Inbox account list (≈ 1 170 tracks) 30 s via `adb shell input swipe` loop with fixed durations; `dumpsys gfxinfo com.djlibandro reset` before, `framestats` after; **3 runs**, report median + p90/p95/p99 and janky %. Repeat for **Library, Queue, Crate detail, MyTag sheet scroll**. Also record the **pre-fix commit** the same way as baseline. State build type + method in every number (C15).
- *Hypotheses to confirm or refute by experiment (change one thing, re-measure; keep a table `hypothesis → experiment → result`):*

| H | Suspect | Experiment |
|---|---|---|
| H1 | Artwork request size vs. displayed size (large decode per row on a 3 GB / Cortex-A53 phone); bitmap config policy (C19) | log requested vs. displayed px; request the smaller SoundCloud artwork size; A/B screenshots for quality; `meminfo`/GC |
| H2 | Recomposition of **all** visible rows when any shared state changes (selection, playing id, shuffle) | Compose compiler reports (`reportsDestination`) for unstable parameters; recomposition counters (debug-only); pass stable/immutable models and `key`/`contentType` |
| H3 | Ambient animation behind the list (`GradientField`, 18 s loop) or other infinite animations (C17) | disable temporarily; measure; if it is the cause → pause when scrolling/not resumed, or reduce frame rate; decide by Decision Protocol (UX vs battery) |
| H4 | Overdraw / alpha / shadow layers per row | GPU overdraw debug, remove `alpha`/shadow experiments |
| H5 | Text layout cost (long titles/emoji, `maxLines` + ellipsis) | measure with truncated test data |
| H6 | Custom pointer-input gesture added by the B1 fix competing with scroll on every row | temporarily swap for a no-op detector; measure |
| H7 | Baseline Profile stale for current classes / R8 settings | regenerate or verify profile; compare cold start and scroll |
| H8 | Allocation/GC pressure per frame | `dumpsys meminfo`, GC logs during scroll |
- *Fix* the proven causes only (Law 14: no speculative refactor). **Pass (C15):** janky-frame rate ≤ **5 %** on every list scenario, release build, PHY-J7 (the old baseline is 65.72 %, so the absolute 5 % applies); layout-jump count 0 on the 20-swipe test. If a cause cannot be fixed to ≤ 5 % without changing the design, do **not** weaken the target: queue options (simpler rows, smaller art, ambient animation off on low-RAM devices) with scores in `KEPUTUSAN-MENUNGGU.md`.
- *Regression test:* where possible a JVM/Compose test for the structural fix (e.g. stable item model, row recomposition count ≤ 1 on selection change); otherwise the measurement script with the observation count (X4).

**W2 — Shuffle: main-thread cost + external controls — Q-PLAY**
- Build order off the main thread (inject a dispatcher into `PlaybackContext`/controller so tests are deterministic) or reduce cost (profile the artist-spread pass at 10 000 ids). **Pass:** main-thread work for the **real library size (≈ 1 717)** and for 10 000 ids ≤ 8 ms on PHY-J7, total build time reported; JVM test ≤ 20 ms stays; add a test proving the build is not executed on the caller's thread (or a StrictMode-style guard).
- **S12 on PHY-J7:** automatable part — `adb -s <PHY> shell input keyevent KEYCODE_MEDIA_NEXT/PREVIOUS/PLAY_PAUSE` with shuffle ON: log played ids (≥ 30 transitions, 0 repeats), screen off ≥ 10 min with playback continuing; notification/lock-screen buttons via `uiautomator dump` + taps (not consent prompts). Headset-jack unplug and Bluetooth stay **PERLU MALIK**. Record observation counts (X4).

**W3 — Lint rule disabled (KM-06) — A0 (Gradle) + Q-UI**
- Remove `disable += "LocalContextGetResourceValueCall"`; fix every flagged call (hoist `stringResource(...)`/`LocalContext.current` out of event lambdas, or read once with `rememberUpdatedState`); `gradlew lint` must give **0 errors** with the rule **enabled**; record new warning count vs. 114 (before) and `HardcodedText`. Close KM-06 in `KEPUTUSAN.md`.

**W4 — "0 hard-coded UI strings" is false — Q-COPY**
- Scan **all** user-visible sinks, not only `Text("…")`: `Toast.makeText`, `Snackbar`/`showSnackbar`, `contentDescription = "…"`, `label`, `placeholder`, `title =`, `AlertDialog` texts, notification text, `stateDescription`. Fix `Navigation.kt:238` and every other hit → `strings.xml` (English, G1/G2 friendly wording); keep the **MyTag wizard content** as per C13/KM-01. Rewrite `audit_f7_strings.py` so it covers these sinks and prints inspected/hit counts; prove it red with a planted literal, then green (X4). Correct every document that said "0 hard-coded" or "ExpandablePlayer.kt:184".

**W5 — `PlaybackService` exported? — A0 + Q-PLAY (Decision Protocol, record `DR-nnn`)**
- Find when/why `exported` changed (`git log -p`). Options: (a) `exported="false"`; (b) keep `true` with a written reason. **Test (a) first** on AVD-J7, AVD-36 and PHY-J7: notification buttons, lock-screen controls, headset media keys, resume after process death. If everything works → choose (a) (security). If a feature breaks → (b) plus a manifest comment, `KEPUTUSAN.md` entry, and correct `GATE-STATUS.md`. Never leave a document claiming the opposite of the manifest.

### P2 — integration truth, security, documentation truth

**W6 — Real vertical-slice seams I1–I12 — A5 + owning squads**
- Replace the table in `SEAMS-I1-I12.md`. Each seam = **real Room (in-memory or on-device) + real repository/ViewModel (+ Compose UI where it is a UI flow); only the outer boundary is faked** (MockWebServer for SoundCloud, test provider for SAF, injected clock); ≥ 3 failure injections; required environments listed; **observation counts**.

| Seam | Minimum slice and assertions |
|---|---|
| I1 Scan | MockWebServer pages → scanner → Room → Flow → Inbox list: counts equal source; dedupe across accounts; **429 mid-scan**, malformed JSON, cancel → DB consistent, old data kept |
| I2 Link validation | extractor + validator + Room + badge state: statuses persist; HEAD refused→GET; redirect loop; **private/loopback host refused** (W7) |
| I3 Inbox→Queue | Compose test: swipe-select → *Move to Queue* → row appears in Queue and leaves Inbox → **Undo** restores exact prior state (order, tags) — atomic transaction |
| I4 Queue Done/Not done | state machine in Room; counts equal DB; survives process death (`am kill`) |
| I5 MyTag | wizard → rules → tags in Room → chips in Library/Queue/Crate → present in export |
| I6 Crates | create/rename(40)/delete/add/remove; no orphan rows (`PRAGMA foreign_key_check`); Library vs Download crates stay separate |
| I7 Playback | fake resolver + real controller/ShuffleOrder/player: next/prev/auto-advance/failure-skip; adb scenario with notification/headset keys (W2) |
| I8 Settings/Diagnostics/Haptics | toggles persist and take effect at once; Diagnostics view/copy/purge really deletes; 7-day retention with an injected clock |
| **I9 Android→Desktop** | **export a real `.djcrate` from PHY-J7** (SAF; file picker taps are allowed, consent prompts are not — X1), pull it, commit a **sanitized** copy to `desktop\tests\fixtures\`, desktop import test compares **every field** (Unicode, emoji, long titles, tags, order); hostile variants rejected |
| I10 Desktop internals | `app.js`↔`Api`↔`CrateStore`↔files↔`opener`: hostile fixture renders as text; Open-all confirmation + pacing; corrupted store recovers; two instances |
| I11 Lifecycle | rotation, background/foreground, `am kill`, low memory (`am send-trim-memory`), airplane mode, font scale, density |
| **I12 Upgrade** | automated: build the APK of the commit that shipped 1.5.0 (`git archive` to temp, never `reset`), install on AVD-J7 with seeded data, install 1.6.0 over it → row counts + checksums equal. **Also record the existing manual PHY-J7 upgrade (1 717 → 1 717) as PHY evidence** |
- Run `scripts\verify_cited_tests.py` (X3). Seams may be `PROVEN` only on all their required environments; otherwise `PENDING-PHY`/`UNPROVEN` (X2).

**W7 — Security leads still open — Q-BE + Q-DESK**
- **LinkValidator:** `http/https` only; refuse loopback, private (RFC 1918), link-local and non-routable IPs **after resolving the host and on every redirect hop**; response-size cap; tests with IP literals, decimal/hex IP forms, `localhost`, redirects to private hosts.
- **Desktop:** add a restrictive CSP `<meta>` to `index.html`; hostile `.djcrate` fixture (`<img onerror>`, `"><script>`, `javascript:` URL, 10 000-char title, control chars, duplicate ids, huge/deep JSON, unknown spec version) → test that the page renders text only and no `Api` method is invoked (use the existing WebView2 harness / `evaluate_js`); extend path-safety probes to **import/rename/list**; atomic write + corrupted-store recovery; single instance; missing-WebView2 message; Open-all count confirmation. For every L6 bullet in master Part III write `DONE (proof)` or implement it.
- Close the "XSS" and "LAN-steering" leads in `RISIKO.md` with proof.

**W8 — Make the audit documents true — A6 + each squad**
- Rewrite `docs\audit\L1.md`…`L9.md` to the master's Part III §III.3 structure (scope, method, **raw tool output**, findings table, fixes with commit hashes, residual risks, `TIDAK TERBUKTI`) — a stub of ~400 bytes is not an audit. Read the files; if you find no bug in a layer, say "no finding after reading lines X–Y" per file (Law 13) and show the hostile inputs tried.
- Rebuild `BUG-REGISTER.md` to today's truth: B1/B2/B3 status with commits and tests, every finding from X0–X4 as `AU-<layer>-<n>` (severity, class, evidence, commit).
- Create `docs\audit\SYSTEM-MAP.md` (Mermaid + tables, each box `file:line`), `docs\audit\AUDIT-TOTAL.md` (index), `docs\LISENSI.md`, `docs\RISIKO.md` (SoundCloud unofficial API/`client_id`, WebView2, J7 end-of-support, keystore loss), `docs\koordinasi\TEAMWORK.md` (how the Teamwork skill was used, or the fallback), `docs\koordinasi\CONFLICTS.md`; update `PANDUAN-PENGGUNA.md` (Indonesian) for Shuffle, Settings, Diagnostics, haptics; `CHANGELOG.md` entry for 1.6.0/RC.
- **Fix every contradiction (X2/X3):** connected tests 15 vs 19, strings "150+" vs 91, `PlaybackService`, "0 hard-coded", `U4a–U4c`/`U5`/`U2` roll-ups; U2 does **not** depend on skills.
- Re-derive `GATE-STATUS.md` from evidence; `PROVEN` only with an existing path.

**W9 — Skills K0–K7 (Part II) — A0 + Q-COPY + Q-DESK/Q-UI**
- Execute master **Part II exactly** (decisions D1–D3 stay: hook ON after review; hybrid anti-slop mode; approval-gated Indonesian rewrites): the **six missing** skills are installed **globally** as modules of the master skill `semua` by `MASTER_SKILL_PROMPT.md` (SHAs in its `MODULES.lock.md`; proof: `verify_master.py` PASS and T1-T4). Do **not** install them again into `.agent\skills\` (a project copy overrides the global one by name). W9 still does, per project: hook review (C27) and enable per D1/R7 (the impeccable README lists no hook for Antigravity: if the installer offers none, record `N/A - no hook for this harness`), `DESIGN.md` and `PRODUCT.md`, calibration on real material, conflicts log; pin repo + commit SHA; read every script/hook (`npm pack` first for `npx` tools, C27); decide whether `.agent\skills\no-ai-slop` is the `petergyang/no-ai-slop` skill (compare `SKILL.md` and SHA; keep the Android adaptation file, document it); `DESIGN.md` (thin pointer to the token files) and `PRODUCT.md`; hook review + enable; activation matrix; calibration runs on **real** material (English strings from `strings.xml`, `desktop\web`, three Android screens via AVD screenshots); conflicts log. Add this line to `docs\koordinasi\CONFLICTS.md` (created in W8): `R3 (project scope) overridden for the master skill `semua` only, by Malik (L0, 2026-11-10). Intent kept: no djlibandro-specific content in the global folder, no saved anti-slop mode (R8), no global hook or pointer (D1/R7 stay per project).`
- Evidence under `_uji_adb\total_audit\<date>\skills\<skill>\`; `SKILLS.md` rewritten with a status per skill and per K-step. Findings from skills enter `BUG-REGISTER.md`; token conflicts close as `REJECTED – TOKEN CONFLICT`.
- Only after calibration passes: the full comment pass (`CM-` commits, comment-only, diff-filter proof).

**W10 — Repository tidy — A6 (Charter C28)**
- Move (never delete): `shuffle\ids_played.txt` → evidence folder (and `git rm --cached` it), `test_diag.ab`/`test_diag2.ab` → evidence folder with a note "failed backup test", `PENYEMPURNAAN_PROMPT_V2.md` → `docs\arsip\prompt\`. Never move `.agent\`, `.agents\`, `.git\`. `git ls-files` must list no `.ab`, `.mp4`, keystore or evidence file. Final `git status --short` empty.

**W11 — Desktop closure — Q-DESK**
- Open `DJCrate.exe` from the portable zip in a clean folder (still open from V0): screenshot **opened and described** (tags, chips, Open/Copy buttons, version, ellipsis, no horizontal scroll at 800–2560 px, DPI 100–200 %); `Create-Shortcut.ps1` works; record why `test_t5_tagged` is skipped; desktop tests ≥ 52 with the skip documented.

### P3 — final verification and hand-off

**W12 — PHY-J7 verification of the new build — A0 + A5 (X1 applies)**
- Build the candidate from a clean tree: `versionName 1.6.0`, **`versionCode 23`** (or higher; C14); `apksigner verify`; ARM-only, no seeder; keep R8 `mapping.txt`.
- Safety net: Malik taps the backup confirmation (X1); file > 1 KB; then `install -r`.
- Run **every** scenario of W1/W2/W6 on the **official release** on PHY-J7, 3 runs each; battery: `batterystats` over a 30-min scripted session vs. baseline (Malik's real-use battery impression is separate); memory `meminfo` at start and after 30 min.
- Never on PHY-J7: seeder, debug install of the real app, `pm clear`, uninstall, real phone calls; `connectedAndroidTest` only the `EmulatorGuard` challenge class.

**W13 — Independent A7 hand-off — A0 prepares, Malik runs**
- When W1–W12 are done, write `docs\koordinasi\A7-PACKET.md`: commit hash, how to open a **fresh conversation**, the Appendix B text, list of artefact paths. The implementer **must not** write or edit `AUDIT-A7.md` (Law 12/C22). A7's findings are then fixed under the same rules.

**W14 — Malik decisions and actions (never blocked on; queue in `KEPUTUSAN-MENUNGGU.md`)**
- **KM-01** approve the wizard translation table → agent applies it (keys in `strings.xml`, tests untouched, rule logic untouched) → G1 `PROVEN`.
- **KM-02** optional keystore password rotation (the old password is in git history; the `.jks` itself is untracked, so risk is low). Agent prepares exact `keytool` commands; Malik runs them locally; never commit secrets. **KM-03** back up `release.jks` + `keystore.properties` to external media. **KM-05** shuffle target on J7 (decided by W2 numbers). **KM-04** feel checks (below).

## 4. Order of work (squads in parallel where paths are disjoint; A0 sole committer, Gradle under `KUNCI_GRADLE.txt`, per Part 0.A)

| Phase | Items | Checkpoint |
|---|---|---|
| **X0 Verify** | re-verify §1 facts (one command each), `git status`, suites green, devices; write `docs\koordinasi\CYCLE3-REPROOF.md` | every §1 row `PROVEN`/`REJECTED`/`UNPROVEN`; changed facts reported |
| **X1 P1 fixes** | W3, W4, W5, W2 (code part), then **W1** (needs W3/W4 merged to avoid conflicts) | each item red→green; W1 numbers ≤ 5 % or options queued |
| **X2 Truth & security** | W6, W7, W11 | seams per environment; hostile fixtures inert; scripts X3/X4 green |
| **X3 Skills & docs** | W9, W8, W10 (comment pass only after calibration, per module frozen — C23) | `SKILLS.md`, L1–L9, registers, missing docs, root tidy |
| **X4 Phone** | W12 | RC candidate; roll-ups per X2; `verify_cited_tests.py` green |
| **X5 Hand-off** | W13, W14 | `A7-PACKET.md`; Malik list |

## 5. Definition of Done — Cycle 4 (in addition to master §12, II.5, III.10, IV.7 and the Charter DoD)
- [ ] §1 re-verified; `CYCLE3-REPROOF.md` complete.
- [ ] **W1:** janky-frame rate ≤ 5 % on all list scenarios (PHY-J7, release, 3 runs, median) — or options queued with Malik's decision and the item labelled `PENDING-PHY`, not `PROVEN`.
- [ ] **W2:** shuffle main-thread cost ≤ 8 ms (real library and 10 000 ids) on PHY-J7; media-key scenario ≥ 30 transitions, 0 repeats; S12 manual parts listed for Malik.
- [ ] **W3:** lint 0 errors with `LocalContextGetResourceValueCall` enabled. **W4:** sink-wide scan 0 hits, script proven red→green. **W5:** manifest and documents agree, decision recorded.
- [ ] **W6:** each of I1–I12 is a real slice with failure injections and observation counts; `verify_cited_tests.py` exit 0; I9 uses a real J7-exported file; I12 automated + manual evidence.
- [ ] **W7:** private-host refusal, CSP, hostile fixtures, import/rename path safety — all with tests.
- [ ] **W8:** L1–L9 real, `BUG-REGISTER`, `SYSTEM-MAP`, `AUDIT-TOTAL`, `LISENSI`, `RISIKO`, `TEAMWORK`, `CONFLICTS`, user guide, changelog; no contradictory number anywhere.
- [ ] **W9:** six skills present as `semua` modules (SHAs copied from `MODULES.lock.md`), hook reviewed/enabled or recorded N/A, calibration evidence, `SKILLS.md` complete.
- [ ] **W10:** root tidy, `git status` empty, nothing sensitive tracked. **W11:** desktop closure proofs.
- [ ] **W12:** RC built from a clean tree (`versionCode` ↑), full suite on the official release on PHY-J7. **W13:** `A7-PACKET.md` ready; no implementer-written `AUDIT-A7.md`.
- [ ] Roll-up statuses obey X2; no label without an existing evidence path.

## 6. Report to Malik (simple Indonesian, no opening pleasantries; labels `PROVEN`, `REJECTED`, `UNPROVEN`, `PENDING-PHY`, `IMPLEMENTED-EXCEPT-WIZARD`)
Table `item → label → alasan satu kalimat → jalur bukti`; then: W1 before/after table (device, build type, method, runs), hypotheses confirmed/refuted, seams per environment with observation counts, skills installed (SHA), commits (hash), `git status --short`, the output of `verify_cited_tests.py`, and **PERLU MALIK**: (1) tap the backup confirmation when asked, (2) feel checks on the J7 — swipe, first-tap wizard, shuffle variety/seamless toggle, headset unplug, haptics strength, Diagnostics readability, battery over a normal day, (3) KM-01…05 decisions, (4) keystore backup, (5) open a fresh conversation for the independent A7 with `A7-PACKET.md`.
