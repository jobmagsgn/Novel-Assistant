# Novel Assistant — Specification

> Single source of truth. Re-read this file and README.md at the start of every phase. Any agreed change is made here first.

## How to work with me (read first)
1. Save this entire prompt as SPEC.md in the repo root and commit it. It is the single source of truth. At the start of every phase, re-read SPEC.md and README.md before writing code. If we agree on a change, update SPEC.md first.
2. Plan before coding: for each phase, first show me your plan (files to create/change, schema changes, risks), then STOP and wait for my approval. Don't write code until I say "go".
3. Signing keystore (Phase 1): walk me step by step through generating a release keystore with keytool, base64-encoding it, and adding these GitHub repo secrets: KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD. Warn me clearly to back up the keystore and passwords somewhere safe outside the repo, because without them I can't install updates over the existing app. Never commit the keystore or passwords to the repo.
4. After each phase: confirm the CI build is green, tell me where to download the APK, and give me a short checklist of things to test manually on my phone.

Start with Phase 1.

You are building "Novel Assistant" : an offline-first novel-writing app for beginners. It ships on Android first, then on desktop (Windows/macOS/Linux) from the same codebase. Work in phases, commit after each one, and don't start the next phase until the current one builds and its tests pass.

## Tech stack (fixed)
- Kotlin Multiplatform + Compose Multiplatform. Put all business logic in a `shared` module (commonMain) so the desktop app reuses it unchanged. Make `androidApp` and `desktopApp` thin UI shells.
- SQLDelight for local storage, kotlinx.serialization, kotlinx.coroutines/Flow, Koin for DI.
- MVVM/unidirectional state. Repositories go behind interfaces.
- No account or server is required. All data stays on the device.
- GitHub Actions workflow that builds a signed release APK on every push to main and uploads it as an artifact (I sideload it). Read the keystore from repo secrets. Add a desktop packaging job (jpackage via Compose's `packageDistributionForCurrentOS`) in the desktop phase.

## Core data model
Project (novel) → Parts (optional) → Chapters → Scenes.
Each Scene/Chapter has: title, synopsis, POV character, status (idea / drafting / revising / done), word count, tags, notes, order index.
Story Bible: Characters, Locations, Items, Lore/Rules, Timeline events. Each entity has a name, aliases, typed attributes (e.g. eye colour = green, age = 34, status = dead as of Ch 12), relationships, and the chapters it appears in.

## Feature 1: Writing and drafts
- Rich-text editor (bold, italic, headings, scene breaks) stored as Markdown internally.
- Autosave every few seconds and on app background. Losing text must be impossible.
- Distraction-free/focus mode, typewriter scrolling, dark/sepia themes, adjustable fonts.
- Live word count for the chapter and the whole project.

## Feature 2: Unlimited revisions
- Every manual "Save revision" and every autosave checkpoint (throttled, e.g. every 10 min of active editing) creates an IMMUTABLE revision with timestamp, optional label ("Draft 2 – after beta feedback") and word-count delta.
- Unlimited revisions. Store text deltas or compress old revisions so storage stays small.
- Revision history screen: list, label, star, search.
- Side-by-side and inline diff between any two revisions (added text green, removed red).
- Restore any revision (restoring creates a new revision; history is never destroyed).
- Project-wide "milestone snapshots" (e.g. "Draft 1 complete") that freeze every chapter at once and can be compared later.
- The continuity checker (below) can also run against any past revision.

## Feature 3: Continuity checker
Build a rule-based engine in `shared` that runs on demand or in the background, plus an optional AI layer.
Rule-based checks:
- Name inconsistencies: near-miss spellings of known characters/places ("Katherine" vs "Catherine"), using edit distance against the bible and its aliases.
- Attribute contradictions: text says "her blue eyes" when the bible says green; age or height mismatches.
- Dead or absent characters acting after their exit point; characters in two places at once.
- Timeline issues: day/time/season references that go backwards, events out of order compared with the Timeline.
- POV slips (thoughts from a non-POV character in a scene) and tense shifts (past ↔ present).
- Dropped threads: setups, objects or subplots tagged as "open" that are never resolved.
- Changes between revisions: if a fact changed in a newer revision, flag the other chapters that still use the old fact.
Auto-extraction: suggest new bible entries from capitalised names and repeated nouns. The user confirms them; nothing is added silently.
UI: an Issues panel grouped by severity (error / warning / suggestion). Tapping an issue jumps to the exact text with it highlighted. Each issue can be fixed, ignored once, or "never flag this".
Optional AI layer (off by default): a pluggable `ContinuityAnalyzer` interface with (a) a local on-device model whose file the user downloads and selects, and (b) a user-supplied API key for a cloud LLM. When enabled, send scene text plus the relevant bible facts and get back structured JSON issues. The rule-based checker must work fully without it.

## Feature 4: Compile/combine the manuscript
- Choose chapters/scenes, reorder by drag-and-drop, include or exclude.
- Export a single document as DOCX (standard manuscript format: 12pt, double-spaced, chapter headings on new pages, title page with word count), PDF, EPUB, Markdown and plain text.
- Options: chapter numbering style, scene-break symbol, include synopses or not, front matter (title, dedication).
- Save to device storage and share via the Android share sheet.

## Feature 5: Beginner guidance (make it feel like a mentor)
- New-novel wizard: genre, premise in one sentence, target length, then pick an outline template: Three-Act, Save the Cat beat sheet, Hero's Journey, Snowflake Method, Seven-Point, or blank. The template generates empty chapter/scene cards with a short explanation of each beat.
- Character builder with guided questions (want vs need, flaw, backstory, arc, voice).
- Corkboard/index-card view of scenes plus an outline view, both reorderable.
- Craft tips library (show vs tell, dialogue, pacing, POV, openings, endings) with a contextual tip of the day.
- Writing prompts and "stuck?" helpers (what does the character want right now? what's the worst thing that could happen?).
- Prose hints, optional and dismissible: adverb overuse, passive voice, filter words (felt, saw, heard), repeated words nearby, dialogue-tag variety, sentence length, readability score.
- Goals: daily word target, deadline planner (words per day needed), streaks, writing-session timer and a stats dashboard.
- Research notes and image attachments per project, linkable to scenes.

## Feature 6: Safety and portability
- One-tap backup/restore of a whole project as a .zip (JSON + Markdown + attachments). Optional scheduled backup to a user-chosen folder (Storage Access Framework, so it can point at a synced Drive/Dropbox folder).
- Import from .docx, .txt and .md and split into chapters by headings.
- Full-text search across the whole project.

## Phases
1. Project scaffold (KMP, Android shell, CI APK build), data model, SQLDelight schema with migrations.
2. Project/chapter/scene management + editor + autosave.
3. Revision system + diff + restore + milestones.
4. Story Bible + Timeline.
5. Continuity checker (rule-based) + Issues panel.
6. Compile/export.
7. Beginner features (wizard, templates, character builder, tips, prose hints, goals).
8. Backup/import/search, polish, accessibility, performance with a 150k-word test novel.
9. Optional AI analyzer.
10. Desktop app: Compose Desktop shell over the same `shared` module, keyboard shortcuts, multi-pane layout (binder | editor | inspector), packaging in CI.

## Quality bar
- Unit tests for the revision engine, diffing, continuity rules and the exporters (golden-file tests for DOCX/EPUB).
- Never lose user text: write-ahead saves, crash recovery on next launch.
- Material 3, responsive for phones, tablets and later desktop.
- At the end of each phase, update README.md with what's done, how to build, and known gaps.

Start with Phase 1. First show me your plan and folder structure, then implement it.

---

## Decisions log
Agreed changes and clarifications. Each entry is recorded here before the code changes.

| Date | Phase | Decision |
|---|---|---|
| 2026-12-01 | 1 | Application ID `app.novelassistant` (debug builds: `app.novelassistant.debug`, so both can be installed side by side). Approved by owner. |
| 2026-12-01 | 1 | `minSdk` 26 (Android 8.0), `targetSdk` 36, `compileSdk` 37 (required by current Compose libraries). minSdk was proposed and not objected to. |
| 2026-12-01 | 1 | IDs are random UUID strings; timestamps are epoch milliseconds. This lets backup/import merge projects without ID clashes. |
| 2026-12-01 | 1 | Prose lives only in `scene.content_md`. Chapter word count = sum of its scenes' counts (derived, never stored). |
| 2026-12-01 | 1 | `shared` has an `android` target and a `jvm("desktop")` target from Phase 1, so tests run fast on the JVM and Phase 10 reuses it. Shared Compose UI lives in `shared` too; the app modules stay thin shells. |
| 2026-12-01 | 1 | Revision, milestone and issue tables are added in the phases that use them, via numbered SQLDelight migrations (`N.sqm`). Every released schema version is snapshotted as `databases/N.db` and verified in CI. |
| 2026-12-01 | 1 | R8/minification stays off until a phase that can test it on a device (see README known gaps). |
