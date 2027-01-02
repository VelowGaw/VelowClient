# VelowClient: persistent project guidance

## Start here in a new session

1. Read [`PROGRESS.md`](PROGRESS.md), [`docs/2.0/SESSION-HANDOFF.md`](docs/2.0/SESSION-HANDOFF.md), then the parity inventory and current PR checks. Do not depend on the previous chat.
2. Continue **`feat/velowclient-2.0`**, PR **#3**, in `VelowGaw/VelowClient`. Check the remote head before editing or publishing. Preserve the existing local snapshot and do not overwrite somebody else's work.
3. Keep the handoff current after substantial work: implemented changes, exact verification scope, pending CI, remaining blockers and the next concrete task. Never mark unrun checks as passed.

## Current user scope (2 January 2027)

- The user explicitly removed every cosmetic except capes. Keep the ten existing capes and Vanilla cape motion; do not resume head/back/wing models, accessory PBR or accessory animations. Current priority is optimization and important features. Retire removed accessory code/assets/UI rather than merely hiding it. Preserve saved LOCAL_CAPE preferences, unrelated UI/features and remaining release/performance checks.

## User priorities and release boundaries

- Continue toward a complete 2.0, not merely a successful build. Prioritize actual rendering/CPU/allocation work for both Android Java launchers and desktop/laptop hardware, not FPS caps disguised as throughput gains.
- User feedback: some benefit on a phone; no noticeable PC/laptop benefit yet. No matched physical-device measurements have been supplied. Never invent hardware results, universal FPS gains, completion percentages or release dates.
- Update the GitHub development branch and English/Indonesian documentation. Explain important changes, evidence and limitations clearly and compactly; omit installation walkthroughs.
- Do not merge main, create public tags/releases, bypass `release_readiness.py`, remove unfinished inventory entries, or mark 2.0 stable merely because CI passes. Ask for any changed release scope instead of silently weakening the requirements.
- Preserve Velow branding and saved 1.6 preferences. Gameplay/chat modules stay opt-in; performance profiles must not enable them. Do not contact FastClient's external membership/account/cosmetic services or add a replacement endpoint without approval.

## Session continuity and requested release goal

- User request (1 January 2027): provide real in-game screenshot previews and FPS/frame-time evidence, labeled with source JAR, engine and measurement limits. Repository explanations should cover purpose, features, previews and meaningful results; omit installation walkthroughs.
- Before a session approaches its response/context limit, persist the exact remote head, uncommitted work, CI run IDs/status, evidence and next concrete task in the handoff. The user requests automatic continuation into a new session around 100 assistant replies. Use the available session-creation tool when a transition is needed and supported; never claim an automatic trigger or scheduled continuation was configured without an actual mechanism.
- In the next continuation session, create the user-requested tracked goal: "Release VelowClient 2.0 only when all features, cosmetics and UI are complete and stable, with strong evidenced optimization on Android phones and desktop/laptop hardware; explain purpose, features, screenshots, measured performance and important limits in the GitHub repository and final release notes." Keep release readiness and required service approval intact. A new task must read this guidance and current handoff before changing anything.

## Architecture and verification

- `src/shared/java`: Minecraft-independent policy/state and shared tests in `src/test/java`.
- `src/main/java` + `src/platform/*`: Yarn engines 1.20.1/1.21.1/1.21.4. `late/`: 1.21.11. `next/`: native 26.3.
- `tools/port-12111.py`, `tools/port-tools26.py`, `tools/port-ui26.py` generate adapters. Edit the source/adapter, **not generated build output**. Source substitutions must handle JVM descriptors before unqualified class names.
- User request (1 January 2027): perform **all creation, editing, builds, tests and benchmarks through GitHub**. Use the GitHub API for repository changes and GitHub Actions for execution. Do not edit, generate, build or test in Termux/the local workspace. Leave pre-existing local changes untouched. Persist progress on GitHub. Development compile is not production launch approval. `.github/workflows/build.yml` runs the exact universal JAR using isolated test drivers on five versions; retain this separation.
- Java runtimes: 17 for 1.20.1, 21 for 1.21.x, 25 for 26.3. The 1.21.11 build's Gradle runtime uses 25 but the production game must use 21.
- Run Python contracts normally and with `-O`; shared Java tests; all five production launches; exact-JAR evidence/candidate gate. Before a public release, feature parity, newer-engine peer/scene coverage and physical-device checks must also pass `python3 tools/release_readiness.py`.
- `particle-benchmark.json` measures render-thread factory calls/allocations, **not FPS/GPU time**. Menu comparison pins published 1.6. Keep unfavorable timings and raw samples instead of presenting only improvements.
- Temporary investigation files and credentials must not be committed. A Termux snapshot may have no `.git`, broken `git`, and no local Java/Python; do not repair the whole environment or overwrite the snapshot as a shortcut. Use authenticated GitHub APIs with explicit remote-parent checks and non-forced fast-forward updates for the current GitHub-only workflow.


