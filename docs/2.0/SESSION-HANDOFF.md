<!-- VELOW_PRODUCTION_CHECKPOINT:START -->
**Checkpoint produksi terbaru:** source 68b7402b255862a79597a668a878e1048710f68b; merge diuji 189e78e9c61d901acab5cf0d6f7863c4a75299d7; [run 53308419707](https://github.com/VelowGaw/VelowClient/actions/runs/53308419707). Gate JAR produksi, 830 eksekusi Java dan 632 capture wajib lulus. Dua klien per engine; 146 PNG asli di docs/2.0/jakarta/, termasuk seluruh tampilan tambahan 1.21.4, 32 frame render sepuluh cape dan 39 capture cape depan/samping/belakang. Validasi piksel/hash lulus; review visual manual dan ketajaman font belum dinilai; rilis dan bukti GPU/HP fisik tetap belum terpenuhi. Commit dokumentasi arsip bukan source kode yang diuji.
<!-- VELOW_PRODUCTION_CHECKPOINT:END -->

# VelowClient 2.0 — session handoff

Updated 2 January 2027. Repository: VelowGaw/VelowClient; branch: feat/velowclient-2.0; draft PR: #3. Read remote AGENTS.md, PROGRESS.md and docs/2.0/feature-parity.json. All creation and editing uses GitHub APIs. All builds, tests and benchmarks run in GitHub Actions. Preserve the dirty Termux snapshot. Check the current remote parent before publishing a non-forced update.

## Current source and verification

This publication starts from d7836280ec399de5e3ab4ad3ec2e96979404896b and imports exactly the two driver blobs from tested3336fcf31da6be6d13d21fcf03a27b6b0e0616e9. Run53305372654 SUCCESS: normal/-O Python contracts, allfive builds/shared tests and actual games/peers, exact-JAR candidate gate. Long diagnostics/archive were skipped on the isolated dispatch. After publishing inspect the actual new feature head/development/PR Actions without duplicate dispatch.

The late1.21.11 driver failure at HudCheck.gameplay in originald783/run53300862474 came from skipping the new FPS-settings menu visit. Fix73e0306 adds that visit and measured drag/resize bounds, preserving persisted120%/allsettings assertions. Run53303253353 passed allfivegames and candidate:830Java executions(166x5),632required captures,twopeers perengine,32cape render+39volume frames each. Candidate18468062094/universal18468650282 contained1,818,029-byte JAR SHA2569a94c28a9303e784b8075f642deccd3b64f75b8ca5bfbfc5ab952aae3816a848. No physical-device or Android-loading fix follows from this.

Original native26.3 FPSsettings PNG had zero18D25A swatchpixels and defaults versus2116greenpixels(529step2) on older engines. Follow-up3336fcf strengthens sharedHudCheck: retain1920x1080 andsavedcontrols checks; require128step2customgreen pixels, otherwise delete/recapture withpageopen bounded100ticks. Allfiveactualgamejobs/candidate passed53305372654. No productionpublic testAPI added. Source runtime stilld783's FPScontrols/schema2/ambientlazy changes; these two fixes only improve driver coverage/evidence.

Original four-engine PNGs/raw60srecords/checksums/worldreports live under docs/2.0/fps-four-engines (archive5c2d0ef parentd783). Fourrecordstatistics/provenance were independently recomputed. Keep the nativeolddefaultcapture labelled, not deleted. Clear FullHD FPSsettings and smallnarrowMonitorfooter reviewed; expandedFPS panel intersects Vanillahealth/hunger withfixturebottom-right placement andall-onHUD hasmultiple overlaps. FullUIreadability stillopen. Further correctednative/late originalevidence is being finalized on evidence/fps-four-engines; inspect actualref before importing, do not invent a completed archive.

Originald783/run53300862474 bothlongSTACKS diagnostic jobs SUCCESS. They retain unfavorableaswellasfavorable timings versus earlierVelowd31 (notcleanMinecraft/1.6); technical comparison reports/rawdata remain in Actions. No cause/fix or physicalFPSgain established. FPSdescription/export math andpreflight details remain in docs/2.0/optimization/fps-recordings.md and ambient-forward.md.

## Isolated important features

Waypoints branch feature/waypoints currentlybe251e12689502c8d9763b230f2bce6eb85acb09: preflight53306904417SUCCESS and isolatedgame53306904480SUCCESS only1.21.4. Production source/adapters pinned to4a703fe29d63f8af1edb9a3ee34d6033b279dbe4 fromfiveenginepreflight53305538011; latercommits add dedicated own-entry -PwaypointCheck drivers/workflow. User-facing localmanager,server/save+dimensionpartitioned atomicstore, cached5nearestHUD; all41inventory retained,reference/deviceparitystillpartial. Read docs/2.0/features/waypoints.md, inspectactualsource/artifact/codeauditbefore integrating. No Waypointsmainfeatureedit in this publication.

BlockOverlay feature/visual-utilities currently4dcb3d55d49855a45a75838f8097eded7e4e625c; run53306430036: builds/contracts/universalSUCCESS, three older gamesSUCCESS,1.21.11/26.3FAILURE. Investigateexactlogs,donotweakenchecks. Opt-inRGB/opacity/resetselectedoutline preservesVanillatarget/shape/depth/highcontrast/debug; ownentry -PblockOverlayCheck drivers donotedit sharedIntegrationCheck/HudCheck. Coordinate additivebuild.gradle hookwithWaypoints. CurrentJAR1,834,285bytes SHA256cd6174fd05338fa04120ca5445e072528ecdfdc2da50bdd9eef7a25228376931. Keepfull41inventory; no general no-cheat guard exists inactualAGENTS, soFullbright/Hitboxremainpendingratherthandropped. No BlockOverlaymainfeatureedit in this publication.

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
