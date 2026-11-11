# Skill & Precedence Conflicts Log (K5 / W9)

Authoritative Precedence Ladder (Charter C0):
`L0 Malik > L1 Hard Gates (no data loss, security/privacy, no crash/ANR, locked decisions §2.1, safety bans) > L2 TOTAL_AUDIT_PROMPT.md & SELESAIKAN_PROMPT.md > L3 ACUAN.md & desktop/ACUAN.md > L4 docs/design/tokens.md & DESIGN.md > L5 third-party skill text`

## Project Scope & Override Record

R3 (project scope) overridden for the master skill `semua` only, by Malik (L0, 2026-11-10). Intent kept: no djlibandro-specific content in the global folder, no saved anti-slop mode (R8), no global hook or pointer (D1/R7 stay per project).

---

## Inter-Skill & Skill-vs-Token Conflict Matrix (K0-K12 & K5)

| ID | Conflicting Rules / Skills | Resolution Applied | Evidence / Target Affected |
|---|---|---|---|
| **K0** | Module guidance (`SKILL.md`, `taste-skill`, `impeccable`) vs project rules & tokens | Project tokens (`DESIGN.md`, `docs/design/tokens.md`, `ANDROID-ADAPTATION.md`) override module defaults (`L4 > L5`). | `C:\Users\BAJAK-LAUT\.gemini\config\skills\semua\CONFLICTS.md` |
| **K1 / K5** | `stop-slop` (strict ban on all adverbs & dashes) vs `no-ai-slop` (keep natural author voice) | Combine filters on prose; ban em dashes across reports, commits, and UI copy; preserve negations (`not`, `never`, `only`), numbers, paths, error strings, and code identifiers. `no-ai-slop` owns minimum edits on UI copy; `stop-slop` gates at `>= 35/50`. | `k4_writing_calibration.md`, `strings.xml` |
| **K2 / R4** | Multiple copywriting skills (`no-ai-slop`, `humanizer`, `avoid-ai-writing`, `stop-slop`) vs "one rewriter per text" | One producer rewrites (`no-ai-slop` for concise UI strings / Malik prose; `humanizer` for long English prose); `avoid-ai-writing` (`patterns.js`) & `stop-slop` act solely as non-rewriting detectors/gates (max 2 passes). | `k4_writing_calibration.md` |
| **K5 (Lang)** | English-calibrated prose detectors applied to Indonesian docs (`docs/`, `PANDUAN-*`) | `R5 / D3`: English UI strings may be rewritten (`W4`); Indonesian docs run detect/advise only with manual `before -> after` preservation of digits/backticks/paths. | `docs/koordinasi/CONFLICTS.md`, `W8` |
| **K8** | `ponytail` (shortest diff) vs `superpowers` (TDD, full verification) | Keep shortest sound fix WITHOUT dropping validation, security boundary hardening, accessibility targets, or TDD verification (`ponytail` requires one runnable check per non-trivial change). | `AU-SEC-1`, `AU-SEAM-1` |
| **K9 (Tokens)** | `taste-skill` / `impeccable bolder` (drop shadows, gradient heroes, web display fonts, blur/glassmorphism) vs Apple Music Dark + J7 Mali-T830 GPU tokens | Closed as **`REJECTED - TOKEN CONFLICT`**: `#000000` canvas, single `#FA243C` accent, `#30D158` green strictly for live download links, `0.dp` row elevation, zero blur, zero external fonts, motion `<= 300ms`. | `k4_desktop_web_audit.md`, `k4_android_ui_audit.md` |
| **K10 (Platform)** | Web skills (`taste-skill`, `impeccable` CSS/JSX rules) vs Jetpack Compose (`AVD-J7`) | Never install global/project duplicate modules; `taste-skill` restricted to Desktop multi-width inspect only (no site build); Android UI audited via real AVD screenshots + Compose code rules (`antislop-ui/-human/-layoutmobile`). | `k4_android_ui_audit.md` |
| **K11 (Hooks & Mode)** | `anti-slop` interactive mode prompt & global `%APPDATA%\antislop\settings.json` vs `R8 / D2`; `impeccable` hooks vs Antigravity harness | `antislop` stated per task (`during` / `after`) with zero saved global file (`%APPDATA%\antislop` verified absent). `impeccable` has NO hook for Antigravity (`N/A - no hook for this harness`); no binary downloaded into `%USERPROFILE%\.impeccable`. | `desktop_web_static_scan.txt`, `SKILLS.md` |
