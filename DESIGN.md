# Design System Pointer - djlibandro & DJ Crate

Canonical sources (authoritative; this file summarizes and links them):
- Mobile tokens & dimensions: [`docs/design/tokens.md`](docs/design/tokens.md) (`app/src/main/java/com/djlibandro/ui/theme/`)
- Aesthetic direction: [`docs/design/apple-music.design.md`](docs/design/apple-music.design.md)
- Low-end Android GPU guardrails: [`.agent/skills/no-ai-slop/ANDROID-ADAPTATION.md`](.agent/skills/no-ai-slop/ANDROID-ADAPTATION.md)
- Desktop CSS tokens: [`desktop/web/style.css`](desktop/web/style.css)

## Core Tokens & Hard Rules

- **Surface & Text Palette (Apple Music Dark)**:
  - Canvas `#000000`, Surface `#1D1D1F`, Surface Raised `#2C2C2E`, Surface Card `#161618`
  - Hairline divider `#38383A` (`0.5.dp`) / subtle `#33FFFFFF`
  - Text primary `#F5F5F7`, secondary `#86868B`, tertiary `#6E6E73`
  - Single active accent: Apple Music Red `#FA243C` (deep container `#D6143A`)
- **Link Status Chips (Never Red)**:
  - `alive`: `#30D158` (green dot reserved strictly for live download links)
  - `dead`: `#636366` (strikethrough muted grey)
  - `unverified` (`Can't verify` / `blocked`): `#8E8E93`
  - `checking`: `#0A84FF`
- **Grid, Radii & Typography**:
  - 4dp spacing grid (`2/4/8/12/16/24/32.dp`), `LargeTitle` 34sp Bold, `NavTitle` 17sp SemiBold, `SectionTitle` 20sp Bold, body `15sp` / `13sp`, label `11sp` SemiBold.
  - Radii: `RowArtworkRadius` `6.dp`, `sm` `10.dp`, `md` `18.dp`, `lg` `30.dp`, `pill` `980.dp`.
- **Touch Targets & Motion Ceiling**:
  - Every interactive element enforces `>= 48.dp x 48.dp` touch target (`Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)`).
  - Input-driven animation ceiling `<= 300ms` (`PlayerSpringStiffness = 438.65f`, `PlayerSpringDampingRatio = 1f`).
- **Android GPU Performance Bans (historis dari J7 Prime, tetap dipertahankan di Poco X8 Pro 120Hz)**:
  - Zero `Modifier.blur()`, zero glassmorphism, zero stacked drop shadows (`elevation = 0.dp` on list rows), zero purple/cyan/neon gradients, zero emoji icons in navigation/buttons.
- **Anti-Slop Skill Mode**: `hybrid` per task (stated `during` for new UI, `after` for existing screens; never saved globally). Any skill recommendation requiring new colors, fonts, radii, dependencies, or motion >300ms closes as `REJECTED - TOKEN CONFLICT`.
