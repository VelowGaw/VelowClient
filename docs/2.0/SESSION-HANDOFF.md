<!-- VELOW_PRODUCTION_CHECKPOINT:START -->
**Checkpoint produksi terbaru:** source 4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b; merge diuji 6eb93506b3dacd89c5fb45175d95245f409d610f; [run 53230712715](https://github.com/VelowGaw/VelowClient/actions/runs/53230712715). Gate JAR produksi, 760 eksekusi Java dan 627 capture wajib lulus. Dua klien per engine; 145 PNG asli di docs/2.0/jakarta/, termasuk seluruh tampilan tambahan 1.21.4, 32 frame render sepuluh cape dan 39 capture cape depan/samping/belakang. Validasi piksel/hash lulus; review visual manual dan ketajaman font belum dinilai; rilis dan bukti GPU/HP fisik tetap belum terpenuhi. Commit dokumentasi arsip bukan source kode yang diuji.
<!-- VELOW_PRODUCTION_CHECKPOINT:END -->

# VelowClient 2.0 — session handoff

Updated 2 January 2027. Repository VelowGaw/VelowClient, feature feat/velowclient-2.0, draft PR #3. Read remote AGENTS.md. Change source through GitHub APIs and run builds/tests/benchmarks in GitHub Actions; preserve the Termux snapshot.

## Current scope and priority

The user explicitly removed every cosmetic except capes, then made optimization and important features the immediate priority. Do not resume accessory/PBR redesign or the former 32-item target. Keep the ten existing cape IDs, texture paths, LOCAL_CAPE values and VANILLA restoration. Unfinished features/UI, Android loading, remote cape/account synchronization and physical-device performance still block stable release. Keep PR #3 draft; no main merge, public tag or stable release.

## Cape-only integration

Base: 52bbd9ca8907f780e15d459ab1158a8fef83944b. Integrated policy b2fa314aac9ae22bcc2f8839707d723e5ce14b02, UI 99f97cdd8b4e4d30b77552405574c57a485cc2fb and evidence 9c4e26fcfd57d2b982416d28d86ec146f73b2cc6, plus runtime/packaging changes.

Catalog now has only Slot.CAPE. Geometry, mesh, accessory animation, custom renderer/MeshPart classes, startup feature registration and 22 generated 256×256 accessory textures are removed. Settings ignore and clean retired accessory keys. Legacy reduced-motion signatures are harmless no-ops. Wardrobe rotation, equip, restore and failed-save rollback remain. Packaging requires ten cape textures plus two atlases and rejects retired accessory classes or extra textures, including stale output. The dormant online service uses cape-only schema 2; it is not deployed.

Evidence now requires 32 original cape/pose/guard frames and 39 three-angle frames. All ten BACK views must be visible; FRONT/SIDE occlusion is recorded. Pixel/hash/CRC/exact-JAR checks, native StageConvergence and unrelated peer/optimizer/UI checks remain. Accessory-only animation evidence is retired, never labelled passed.

Preflight 53230385872 at exact source 75f53fd4a5a0636fb56640f962851c5ec61a572c succeeded: 162 Python contracts normally and 162 with -O, production/smoke compilation and shared Java tests on all five engines. The first preflight found one stale screenshot-count assertion in a release-boundary test; it was corrected to the cape-only frame count and the full preflight passed. Online run 53230325364 passed nine service tests, Java 17 compilation, template validation and container build (same production source; only a Python test differs). This is not service deployment or remote rendering. This feature revision copies the verified integration source and excludes its diagnostic-only workflow. Inspect its automatic exact-JAR production Actions before claiming runtime/candidate approval.

## Last measured predecessor: 52bb

Development 53222890073 succeeded. Production 53222894501 failed: all five builds and universal packaging passed; game jobs 1.21.1, 1.21.4, 1.21.11 and 26.3 passed. The 1.20.1 independent peer step failed after its main game checks. Guest verified host, but host never verified guest before timeout. Three unchanged focused peer runs later passed in diagnostic 53227223150; this does not establish a root cause or a fix.

Native 26.3 stage converged after 400 ticks/four controls (5, 1, 5 changed pixels); 55 render, 76 temporal and 75 volume frames passed. These are historical 32-item results, not evidence for the cape-only revision.

Old universal artifact 18434623769 contains JAR SHA256 d7c0f8589de6e27a8f6dc7f4f8f30406475efea799ff54314f33f6e4142f4daf (2,574,341 bytes). Do not share it as the cape-only build. Its game-1.21.4 preview artifact is 18434548949. Five-engine frame-cost run 53226916801 succeeded, with 3,456 raw samples per engine; artifacts 18437136114, 18436936318, 18436497227, 18436317718 and 18435924156. Root has not independently archived/recomputed these outcomes. No hardware FPS gain follows. Animation capture 53226907996 was still running at the last check; its accessory scope is historical.

Stack diagnostics: 1.21.4 succeeded; native 26.3 failed only its separate current-profile process at BOOST repetition 0, phase 1, sample 11, with copies=0 and duplicates=0. Both native timing processes completed 24×600 samples; retain all outcomes. Counter reset/HUD ordering is a hypothesis, not a proven optimizer bug. A separate test-mod-only trace is live on diagnostic/native-stack-counter-order at 629689989624be92daf45e4d878d76bcb998ad72, run 53230117219. It uses the unchanged 52bb production JAR with bounded test-mod instrumentation. Inspect that run before redispatching. Preserve the original production JAR and assertions.

## Next work

The integrated preflight passed and this revision publishes its production source. Inspect the automatic feature production Actions, fix actual failures, and preserve one complete exact-JAR result. Investigate the native STACKS trace and preserved p95/p99/allocation regressions before changing optimizer policy. Prioritize measured hot-path work. Android MojoExtended/MobileGlues 1.21.4 blackscreen remains unconfirmed fixed. Physical Android/desktop/laptop ABBA measurements are absent. Account UI, verified remote cape transport and service deployment remain incomplete. Keep unfinished inventory entries; accessories were explicitly retired by the user. Never invent percentages, ETA, device compatibility or FPS gains.
