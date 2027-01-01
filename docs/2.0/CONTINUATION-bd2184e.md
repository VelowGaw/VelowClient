# Continuation checkpoint — 1 January 2027

Read the development branch AGENTS.md, PROGRESS.md and docs/2.0/SESSION-HANDOFF.md first. This additional checkpoint is on preview/velowclient-2.0-ui-15912d4 so saving it does not cancel the production run on feat/velowclient-2.0.

## Latest update — current tracked goal and downloadable test build

The user explicitly requested a test build while stable2.0 remains in progress. Shared this verified Actions artifact (not a public tag/release): https://github.com/VelowGaw/VelowClient/actions/runs/53156132616/artifacts/18407904160 . Extract VelowClient-2.0.jar. Current source bd2184eed2d66c3dced55892598d34c25a827467, tested merge6130c8c30134ec527ade308ffeeb54711bc7a17a, JAR SHA-2563895eead4f2bbc60450baf6cddd2fdb51f6fddfa0d37e8d5990b7ee29b78084a. Five actual launches, two peers per engine,700 Java executions,242 captures and candidate job164609573779 PASSED. Development53156125729 PASSED. Long diagnostics in production53156132616 still RUNNING; avoid development pushes until both finish and archive job completes. Current artifact IDs: release-candidate18407904160, universal18408622151, game1.21.4=18408886329, game1.21.11=18408986229, game26.3=18408172942. Retrieve latest statuses after this checkpoint.

User asked whether optimization is mature: answered it has favorable CI workloads but remains unfinished with regressions, no physical HP/PC proof. Current candidate short fixture BOOST1.21.4 p50 9.206->6.844ms, p95 11.560->8.866ms, p99 12.200->10.091ms. STACKS1.21.4 p99 worsened13.878->19.265ms, repeat12.480->16.355ms. Keep those, not just gains. Menu CPU p95 regressed in1.20.1,1.21.4,26.3. Full evidence is in release-candidate/release-evidence.json.

The user insisted on percentage/forecast. Answered precise component coverage:13/41=31.7% modules have code status implemented (19 partial),4/32=12.5% cosmetic collection. No valid overall percentage; do not turn these into overall release completion. Rough full-scope planning scale: several weeks of active work or longer, HIGH uncertainty, not a promised date. Current build-test estimate30-60minutes was conditional on no new CI failures, not a stable-release forecast.

Attempted mcp__codex_tui__create_thread per requested continuity. It FAILED: "MCP tool call requires approval, but approval policy is never". No new session was created and no approval config was changed. Explained block. As an explicit fallback consistent with their requested goal, created the tracked release goal in THIS session; goals__create_goal returned ACTIVE for thread01a2d142-1881-7a43-bafa-00a6cce22573. The external_goal_objective user message confirms the exact objective. Use goals__get_goal, keep it active and continue; do not create another goal in this same thread. Never mark complete merely because CI or a test artifact passes. No exact100-response scheduler exists.

## Live state

Repository VelowGaw/VelowClient, draft PR #3. Development head bd2184eed2d66c3dced55892598d34c25a827467, parent 41b438aeb0af6ad4d775a302b56e1847e56999c2 (automatic archive of source 15912d4). All source changes are committed through the GitHub API; no uncommitted source patch remains from this task. Preserve the stale local checkout and its pre-existing edits.

Development run 53156125729 PASSED all five compile/test jobs and contracts. Production run 53156132616 is RUNNING: all five builds and universal assembly passed; actual launches on all five engines and diagnostics 1.21.4/26.3 are in progress. Exact-JAR candidate and fullUI archive follow. Do not push the development branch while diagnostics are running; new commits cancel the run. Archive job may advance the branch when done; re-read head and documents before publishing, use force:false only.

Previous source 15912d46ff840738d7216b8a5881c75f28a2f86c, merge 996881d60bc45baeec859da4be2091c561e64736: development 53149779843 passed. Production 53149786237 completed FAILURE only at the separate 1.21.4 diagnostic: IntegrationCheck 6000-tick guard fired at stage 9 despite completed handoff while STACKS advanced. All five actual production launches, two peers per engine, 700 Java executions, 242 required captures and candidate gate passed. Native 26.3 diagnostic PASSED baseline-timing/current-timing/current-profile; artifact 18408011126 (10,765,862 bytes). The archive bot committed 20 original Modules/Optimizer PNGs at 41b438ae.

## Changes in bd2184e

- Legacy IntegrationCheck grants diagnostics 60000 ticks; normal smoke remains 6000, guard remains before done. Process 17-minute / job 60-minute bounds unchanged.
- HudEditorScreen measures Grid/Snap/Guides translated titles, allows wider buttons and uses compactTitle on narrow viewports. This fixes the visible Guides ellipsis and accounts for Indonesian labels. Inspect actual new HUD screenshots before calling it fixed in production.
- tools/archive_ui_evidence.py retains 20 cross-engine screenshots and adds 48 representative 1.21.4 originals = 68 PNG, preserving bytes/hashes/source/dimensions. Tests updated; development contracts passed. Actual archive publication is still pending production.
- docs/2.0/ui contains 52 original 1.21.4 captures from source 15912d4/run 53149786237 with metadata, not mockups. README English/Indonesian link Home/Cosmetics/HUD/settings/8 themes and status. Memory/progress updated, PR description rewritten around current scope.

The production JAR on source 159 was c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178, BYTE-IDENTICAL to baseline d31baaff20530f9cb7671a3ae82572e4bbd3fcba. Previous diagnostic baseline/current comparisons are measurement controls, not evidence of new optimizer gains. bd2184e changes a production HUD class, so obtain its NEW JAR checksum from the current run; never assume c8 applies.

## Previews and visual review

Full gallery now on development: docs/2.0/ui/README.md. Immutable initial preview commit 6747856936b082d7498ca18902ffa79ebd503568 is also available, on this preview branch. Main gallery has 52 captured states: Home, Cosmetics, Mods, Modules/Optimizer, presets, HUD editor/gameplay/sizes, four implemented module settings, Monitor, Players/badges,8 themes and 11 crosshair states. Four local capes only, not 32 cosmetics.

Reviewed limited original Home/Cosmetics/HUDeditor/Modules 1080p 1.21.4. Guides was visibly truncated before the fix. Reviewed Modules/Optimizer 720p/1080p on 1.20.1, 1.21.1, 1.21.4, 1.21.11. Old 1.21.11 black 720p pair is FIXED: fresh captures are distinct and painted. 1.20.1 small description text still appears small/thin; do not mark all fonts perfect. Reviewed 26.3 two 720p originals; 1080p remains unreviewed due tool-output transport truncation (the PNGs themselves are valid). Full 52/settings/theme visual review is incomplete. Keep visual_reviewed=false for the full gallery.

## Existing native diagnostic report

Artifact 18408011126 contains diagnostics/comparison.md, baseline-timing/report.md, current-timing/report.md, current-profile/report.md, separate JFR/GC logs and raw JSON. Current timing three repetitions, OFF -> ON:

STACKS p95:54.040->49.544,52.827->48.854,49.848->46.112ms; p99:59.478->55.786,62.589->53.990,59.487->53.365ms. Repeat 1 max worsens66.678->87.970ms. CPU p95 falls15.527->13.680,15.469->13.278,15.075->12.964ms; allocation p95 falls from~1.43MB to~0.79MB/frame. BOOST p95:48.915->33.729,50.662->35.145,54.778->35.489ms; p99:57.071->38.374,57.509->39.396,62.994->42.130ms. These are Linux SOFTWARE rendering fixtures, not phone/laptop/PC GPU FPS. Baseline/current use same c8 bytes; some baseline/current p95/p99 regressions remain in comparison. Profile samples must stay separate. Reports are archived with this checkpoint on the preview branch in docs/2.0/frame-diagnostics/26.3-15912d4/; the development branch does not yet contain these reports. JFR summary duration 814s, 177 GC events; summary alone cannot establish stall cause.

## Next concrete work

1. Wait current production 53156132616 without cancelling. Inspect failures and fix their causes without loosening assertions. Confirm new legacy long diagnostic, native repeat, five actual launches, peer checks and candidate gate.
2. After full run/automatic archive, read live head and archive verification, confirm 68 PNG provenance. Retrieve original new hud-editor.png and inspect full English/Indonesian labels; inspect newer 26.3 Full HD without truncating base64 transport (split API .content into safe chunks while retaining all characters). Update docs/handoff with exact run/source/merge/JAR/status, not just latest green workflow.
3. Archive the diagnostic reports/provenance and accurately explain existing favorable AND unfavorable results. Diagnose remaining real p99/max frame stalls with raw phase/GC/JFR alignment; do not claim causation from p99 or samples alone. MARKS 1.21.4 extended diagnostics is a logical next workload after STACKS/BOOST.
4. Continue the entire authorized feature/UI/cosmetics/optimization scope. Inventory 41 modules: 13 implemented(code exists), 19 partial, 8 pending, 1 external-service. Local cosmetics 4 of target 32 (10 capes, 8 head, 8 back, 6 wings); sync/group/latejoin/crossversion and newer-engine terrain remain. No valid overall completion% or stable date. Do independent work while physical device/approved-service evidence is absent; do not ask for it prematurely.

## User and session continuity

User speaks casual Indonesian. They want all UI/cosmetics previews, actual FPS scope, purpose/features/important docs without installation instructions. They asked to leave the agent running while playing and asked about auto-approval. Environment is read-only; do not change/bypass permission configuration. We explained that auto-review must be selected by the user in Codex /permissions if available. It has NOT been enabled by us. Do not ask for routine permission again, but respect required tool escalation.

User explicitly requested new sessions/memory around 100 assistant responses and a tracked goal in the NEXT continuation session. This handoff exists for that transition. There is no exact 100-response scheduler; do not claim one. Original requested goal (now ACTIVE in this current session after session creation was blocked):

"Release VelowClient 2.0 only when all features, cosmetics and UI are complete and stable, with strong evidenced optimization on Android phones and desktop/laptop hardware; explain purpose, features, screenshots, measured performance and important limits in the GitHub repository and final release notes."

Use the spelling VelowClient 2.0 as VelowClient 2.0 in the goal. Keep PR draft. No merge/tag/public release until actual readiness passes. No new endpoint or FastClient service. All edits via GitHub API; all builds/tests/benchmarks only GitHub Actions. Never overwrite/reset/push the stale Termux snapshot. GitHub authenticated VelowGaw had repo admin/maintain/push/pull/triage, not unrestricted whole-account access. Continue autonomously; save fresh memory before further transitions.
