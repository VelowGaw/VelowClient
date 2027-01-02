# VelowClient 2.0 — session handoff

Updated 2 January 2027. Continue VelowGaw/VelowClient, branch feat/velowclient-2.0, draft PR #3. Read remote AGENTS.md and PROGRESS.md before changing source. The full release goal remains active: release only after all features, cosmetics and UI are complete/stable, with evidenced optimization on physical Android phones and desktop/laptop hardware, and useful repository/release explanations.

## Current revision

This revision integrates four files from diagnostic/ornament-aesthetics checkpoint 19680041e4ae84c690cc29d45dd3142d05aa00e2: geometry, baked mesh, geometry tests and texture-generator parsing. Cat ears become closed beveled triangles; the headphone band stands vertically; banner cloth joins across its hinge; clockwork has eight teeth/hands; the shell has raised scutes. All six connected wing recipes, 32 IDs, four slots, saved 1.6 preferences and immutable caches remain. Isolated ornament compile/contracts passed; the combined revision still needs its own actual-game evidence.

The native-only bounded convergence gate and lighting/time/pose snapshots are test fixtures. After the existing 200-tick stage warmup, capture bare-player FRONT every 100 ticks; require three consecutive comparisons within the existing 96-pixel baseline limit, maximum 1,200 ticks, otherwise fail and retain frames. Keep all original 55 render, 76 temporal and 75 volume frames, RGB20 thresholds, restoration and visibility/equipment assertions. A restored comparison can still fail after convergence. Python contract jobs pin Temurin 17 for the actual Java state-machine harness. The production renderer has not been changed to hide a failure.

Workflow margin: 1.21.11 command 12 minutes/job 25 minutes, retaining its five-minute peer step and internal tick bound. Native 26.3 command 12 minutes/step 14 minutes/job 30 minutes accommodates bounded diagnostic work and peer/menu checks. Preserve long stack diagnostics; cancel-in-progress stays false in production.

## Last completed predecessor

Feature source 78982f609f7c48efc1eda3f7b481f37243340d34:

- Development 53209788733 SUCCESS; online contract stub 53209788713 SUCCESS; production 53209794528 FAILURE. Online success is not a deployed service.
- Real game jobs 1.20.1, 1.21.1 and 1.21.4 passed. Independent inspection of artifact 18431090959 found all 55 render and 75 volume report rows passed, with all 32 local items. Original Dragon/Feather BACK PNGs were shown unchanged to the user.
- 1.21.11 exited 124 at its external eight-minute command limit after reaching the active scene with limiter NONE/260. There was no new jetpack assertion.
- Native 26.3 failed restored-FRONT with 979 changed player pixels. Independent PNG decoding reproduced the count and bounds x879–1045, y575–653; most differences are increased brown/gold brightness. Broad sky/fog is not an established cause for this revision. Actual server time/weather and lighting snapshots were not pinned/recorded; cause remains unproved.
- Both long stack diagnostics succeeded; preserve raw results including regressions.
- Universal artifact 18429633383, JAR SHA256 dc7b06aabfcb66ca1fe2c1bffb705f5ffa70307e2d90d966132a95a12d8dbb76, belongs only to that predecessor. It is not the new ornament revision or an approved full candidate.

The older test JAR shared with the user was artifact 18426824299 from run 53202899213, SHA256 5937f56e3524d0786252cb1d263df301cf3d26feca08108c5d46942c6967f199. It has the older wing shapes. Never relabel an earlier artifact as the current source or a confirmed blackscreen fix.

## Next concrete work

Inspect this revision's automatic exact-SHA development/production Actions and record actual run IDs/results. Do not dispatch a duplicate full production workflow while the PR run is active. Retain cosmetic-stage-*.png and cosmetics-stage*.json on failure. Do not relax assertions to get a green build.

Sync diagnostic/cosmetics-render-cost and diagnostic/cosmetics-animation-clips to the exact integrated production tree without discarding isolated instrumentation. Their tree guards must compare the actual diagnostic checkout's production paths against the supplied source; keep source-run and JAR identity checks. Then dispatch one five-engine cost matrix (3,456 raw measured frames per engine) and one real 1.21.4 clip capture (26 clips ×120 frames). Clips contain two Vanilla controls and twelve FULL/twelve REDUCED models, with original 1920×1080 PNGs and actual render counters. Silent 60fps exports are presentation, never measured game FPS. Review all 32 models, depth/scale, motion, slot combinations and guards, then archive original evidence/provenance and share a test JAR only after runtime/candidate checks pass.

Cost baseline evidence is preserved on diagnostic/cosmetics-render-cost under docs/2.0/frame-diagnostics/cosmetic-cost-e55-uncontrolled/ and cosmetic-cost-e55-active/. Controlled e55 run 53208423697 passed all five engines, 17,280 samples. Example OFF/FULL CPU medians: 1.21.4 1.773/2.215 ms and 84,080/91,704 allocated bytes; 26.3 9.678/10.483 ms and 166,320/175,440 bytes. These quantify extra old-geometry work on software CI, not an optimization gain. New-geometry costs remain to be measured. Preserve negative timings, limiter metadata and raw samples.

## Full release blockers

- docs/2.0/feature-parity.json still has unfinished UI/module settings and features. Never remove entries or set release_ready merely because compile/cosmetics pass. Review the current inventory rather than relying on an old percentage.
- Local cosmetic renderers do not populate remote appearance. The user approved planning a Velow-owned official/offline account service, but the OIDC stub is dormant/undeployed: account UI, verified entity association, remote capes/accessories and cross-version/group proof remain incomplete. Do not use FastClient services or silently select a new endpoint/hosting. Compatible server/proxy support still matters.
- MojoExtended/MobileGlues 1.21.4 loading blackscreen remains unresolved. The prior log has external-mod/renderer conflicts but does not prove Velow innocent or fixed. Require controlled device retesting.
- No matched physical Android/PC/laptop ABBA FPS/frame-time/thermal results exist. CI llvmpipe and policy/allocation microbenchmarks cannot replace them. Older p99/menu/chunk/marks regressions remain until evidenced fixes.
- Keep PR #3 draft. No main merge, tag, public stable release or bypass of tools/release_readiness.py.

## Operating rules and continuity

Use GitHub APIs for all source creation/editing and GitHub Actions for every build, test and benchmark. Leave the unknown Termux snapshot unchanged; do not run local code generation/tests/builds or repair its broken Git/JDK setup. Use explicit remote-parent/hash checks and non-forced fast-forward ref updates. Never commit credentials or temporary investigation files. Runtimes are Java17 for 1.20.1, Java21 for 1.21.x and Java25 for 26.3; 1.21.11 builds with 25 but launches on 21.

Update this handoff with exact source/CI/evidence and next steps before a session transition. The user requested rollover around 100 assistant replies, real screenshot previews and useful English/Indonesian repository documentation without installation walkthroughs. No recurring automatic rollover mechanism has been configured. Use a supported continuation tool when needed and carry the active full release goal forward; never claim completion, universal hardware support, FPS gains, dates or percentages without evidence.
