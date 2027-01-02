# VelowClient 2.0 — session handoff

Updated 2 January 2027. Repository: VelowGaw/VelowClient; branch: feat/velowclient-2.0; draft PR: #3. Read remote AGENTS.md, PROGRESS.md and docs/2.0/feature-parity.json. All creation and editing uses GitHub APIs. All builds, tests and benchmarks run in GitHub Actions. Preserve the dirty Termux snapshot. Check the current remote parent before publishing a non-forced update.

## Current source: production verification pending

This publication starts from archive 3b1f3a389b45dd79e63cd925fbd8967aa030972f. Its combined source/test preflight is 7179ed963df4026acff4ae7313d4fd3a3fd2cb04 on integration/fps-and-ambient. Run 53300017099 succeeded: Python contracts normally and with -O, plus production builds, shared JUnit and isolated-driver compilation on all five engines. Earlier combined bc779157/run 53299330596 also passed. The later 7179 change affects three test drivers. The isolated preflight workflow is excluded from this publication; other production source/test/tool blobs match that tested tree. Documentation changes do not establish runtime approval.

Inspect the new feature head's actual development and production run IDs. No new production launch, screenshot, JAR hash or FPS improvement has been verified for this revision yet.

Implemented changes:

- Ambient camera direction and dot product are prepared only when BEHIND is enabled and squared distance exceeds 64. Existing particle admission, density, quotas, near/combat safeguards and counters remain. Isolated source bb63c61f/run 53297338252 passed behavioral boundary/switch/exceptional-value/lifecycle tests and five-engine preflight. Measured impact is unknown; this does not explain the earlier STACKS regression.
- FPS HUD settings expose current, rolling average/minimum, background/opacity and theme/custom/dynamic colors. Existing BUDGET history and tick-owned Readouts are reused. Up to 30 one-second gameplay readings may span pauses. Source d81fca7/run 53298372733 passed isolated preflight; docs checkpoint 6947a41 changes documentation only.
- Monitor displays FPS. Its optional 60-second schema 2 export adds elapsed-weighted average, instantaneous minimum/peak, and the reciprocal mean of the slowest ceil(N/100) intervals. Original raw intervals and percentile fields remain. Runtime metadata is copied on start: OS/Java, JVM-visible processors, heap separately from OS-reported memory, optional CPU/GL facts, loaded mods and the outer Velow JAR hash. Unknowns remain null. Inspection/hashing occurs on start, sorting/statistics/writing on save. Source 71ddb6b/run 53298341754 passed preflight and independent arithmetic/metadata review.
- Current candidate collection requires schema 2 and the matching JAR hash. Standalone verification still reads historical schema 1. Every engine must provide an original 1920×1080 fps-settings.png; 1.21.4's image is archived unchanged. Legacy artifact upload includes it. Smoke uses the new Save FPS record label. HUD drag/resize uses measured production bounds while retaining the persisted 120% scale assertion. A bounded wait verifies the actual screenshot dimensions. No production public test API was added.

Next: follow the new head's actual Actions without dispatching duplicates. Fix observed failures without relaxing checks. Verify five actual game launches, both separate long diagnostics, the exact-JAR candidate gate, schema 2 exports and FPS-settings screenshots. Review original FPS settings, HUD and Monitor images, particularly the narrow 720×480 Monitor. Record exact source/run/artifact/JAR identities before sharing a new test build. Do not share the old artifact as this revision.

## Last verified full production

Before this runtime change, source a6215f4b797c74cb2d2544e2a93b40ffbff0b47b passed production 53293634293, all 16 jobs, tested merge 4981e230ccc26ba9197b890f60d320c0f33e5d9c. Development 53293629526 passed. Archive 3b1f3a3 changes documentation/PNGs only.

Candidate artifact 18464197239 contains the 1,781,886-byte JAR, SHA-256 0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8. It is byte-identical to the earlier cape-only 4ffacfb/run 53230712715 build. It does not contain the new FPS/ambient changes.

That run had 760 Java executions, 627 required captures and two independent clients per engine. Each engine passed 32 cape render and 39 three-angle frames; the archive has 145 original PNGs and exact-JAR manifests. Representative review of seven earlier images from the identical JAR found conventional cape proportions and readable main labels; small footer text remained thin. This is not approval of every image, motion or physical-device readability. Old 98ea run 53235108377 awaited approval with zero jobs; it is historical. The a621 production run completed successfully.

## User scope and full release goal

Keep only the ten existing capes. User removed every head/back/wing accessory and custom accessory animation/PBR/mesh, then prioritized optimization and important features. Preserve cape IDs/textures, LOCAL_CAPE, saved 1.6 preferences, Vanilla cape motion/restoration and Velow branding. Gameplay/chat remain opt-in. Do not contact FastClient services or select replacement external endpoints.

Latest clarification: explain performance in FPS. The nine outstanding items are not done. Inventory remains 41 entries: 13 implemented, 19 partial, 8 pending and 1 external-service. These are code statuses, not a completion percentage. FPS stays partial until remaining runtime/device parity is established. Do not delete unfinished entries or weaken release_readiness.py.

The goal remains complete and stable features/UI/capes, strong evidenced optimization on physical Android and desktop/laptop hardware, useful GitHub explanations, original screenshots, measured results and important limits. No main merge, public tag or stable release while requirements remain unmet. No whole-project percentage, release date or universal hardware guarantee is established.

## Preserved optimization evidence

The pinned 4ffacfb report in docs/2.0/optimization/cape-only-4ffacfb.md retains favorable and adverse results. The controlled Boost scene improved, but menu CPU p95 worsened on three engines, first 1.20.1 STACKS worsened and repeated 1.21.11 STACKS worsened. These remain open. Newer-engine HUD callbacks do not establish terrain coverage.

The labelled historical FPS example is in fps-recordings.md with pinned 98ea raw data: 1.21.4 average 82.1→108.7, instantaneous minimum 52.3→70.9 and peak 91.6→124.9. Each condition has only 120 pooled intervals totalling 1.462/1.104 seconds. Conditions: 720×480, render distance 3, simulation distance 5, VSync off/cap 260, Java 21, Ubuntu 24.04.5/Xvfb software rendering, no Sodium/Lithium/Iris. OFF still includes Velow. CPU model, physical RAM and exact GL identity were not recorded for that short job. Do not substitute a different diagnostic's specifications or call this sustained physical-device FPS/new-source results.

Long 4ff STACKS artifacts 18440031139/18439243822 compare earlier Velow d31baaf JAR c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178, not published 1.6. All 24 phases × 600 intervals remain. BOOST_ON CPU p95 on 1.21.4 is about 4% higher across three repetitions; allocation is almost flat. No cause/fix is established.

JFR postprocessing is complete. Branch diagnostic/stack-jfr-attribution ends at dad79a68c7d220021571fe7a3cfce3172b9fdbd6; execution source is 2aeea74. Successful analyses: 53292199087 (historical 52bb), 53292334972 (current 1.21.4), 53292339283 (current 26.3). Full reports and compact summary.json are archived there; do not repeat analyses or copy 19 MB into feature. Current-only profiles lack a matched profiled baseline. Pooled quad/matrix allocation samples mostly describe OFF/STACKS and do not explain BOOST regression. No retained Velow allocation samples does not mean zero overhead.

Historical native 52bb failure at BOOST rep 0/phase 1/sample 11 remains unexplained. Trace 6296899/run 53230117219 passed unchanged assertions, but retained only final OFF and a postcleanup scene. Isolated collector ad8d5a3/run 53292838309 passed preflight and retention negatives; it records bounded phase-local events and deep snapshots before failure/cleanup. No new game launch or production patch followed. Keep it isolated until a specific failure needs it; avoid speculative fixes and duplicate expensive runs.

## Remaining requirements

Complete important features, remaining settings and full UI/input/font/blur parity/readability. Preserve the complete inventory. Remote cape entity association, account UI and verified official/offline group/cross-version transport remain incomplete. The schema 2 OIDC/appearance service is dormant and undeployed; no endpoint is selected. Loopback tests prove neither hosting nor all-server compatibility.

Android MojoExtended/MobileGlues 1.21.4 loading blackscreen is not confirmed fixed. Matched physical Android/desktop/laptop ABBA measurements, temperatures, settings/route and actual hardware evidence are missing. The recorder helps collect them; it does not create them. Render/simulation distance, graphics/resource packs and route are not automatically exported and still need controlled records. Newer-engine terrain coverage and the full release-readiness audit remain required. Automated candidate approval is not stable release approval.

The tracked release goal already exists and remains active. Tools and authenticated GitHub operations were available in this continuation; the old tool-unavailable chat-summary blocker is obsolete. The user requested memory/new sessions around 100 replies; no exact-count automatic trigger is configured. Persist exact heads, changes, live handles and limits before transition. Never invent a running process, schedule or completed handoff.
