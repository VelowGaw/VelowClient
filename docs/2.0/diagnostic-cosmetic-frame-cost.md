# Isolated cosmetic whole-frame cost diagnostic

Branch: diagnostic/cosmetics-render-cost. Production base: 52bbd9ca8907f780e15d459ab1158a8fef83944b. This diagnostic branch is not a release candidate and must not be merged wholesale into the feature branch: its isolated test mod substitutes the cosmetics verification stage with an instrumented benchmark.

The actual frame methods were inspected in GitHub Actions run 53199355374 on all four API families: MinecraftClient.render(boolean) for 1.x, and Minecraft.runTick(boolean) for native 26.3. HEAD/RETURN mixins in the test mod enclose the actual renderer, including deferred mesh execution. A separate test mixin counts production CosmeticMeshPart.MeshCuboid draw overrides and emitted vertex counts; it does not modify production source or add production test counters.

The collector captures the owner Thread object and requires RenderSystem.isOnRenderThread(), independently of thread name. It records all 3,456 measured frames out of 4,896 total frames: three representative HEAD/BACK/WINGS loadouts (the third uses the largest vertex count per slot), three comparisons OFF/FULL, OFF/REDUCED, FULL/REDUCED, two rounds ABBA/BAAB, four phases, twenty warmup and forty-eight measured frames per phase. Each measured enabled frame must execute the exact expected mesh sections and vertices; OFF must execute zero. Full and reduced phases use the same deterministic per-frame animation clock. Timing arrays are preallocated; configuration and end-of-run serialization occur outside the measured wall interval. All original settings and fixture state are restored on completion or a hook assertion failure.

Raw wall time includes the whole Minecraft frame loop: client ticks, rendering, deferred execution, display/driver waits and instrumentation overhead. Render-thread CPU and allocated bytes are collected only when supported; unsupported values remain null. These are software-rendering CI measurements, not GPU duration, displayed FPS, device performance or proof that the client improves Android/desktop/laptop speed. No unfavorable raw samples are removed. Median/p95/p99 summaries retain separate loadout, comparison and mode groups.

The diagnostic workflow requires the source run ID and full production source SHA, matches the actual run head, compares nontruncated Git source trees for production sources/resources/adapters/resource generators, verifies the universal artifact checksum, rejects leaked diagnostic classes, and validates every raw sample's sequence, runtime, JAR hash and draw counts in Actions. Normal production release gates are unchanged on the feature branch.

Verified compilation: run 53200603242, driver commit c3172c4bbf6727e64a9ff137b16a2b9fc8d87343, all five engines passed. Later workflow/report-only revisions have their own Actions runs; no actual benchmark runtime or performance result is claimed until a valid production universal artifact is supplied and every draw assertion passes.

Next: dispatch cosmetics-render-cost.yml on this branch with universal_run_id and source_sha from a feature run that produced the universal artifact. Inspect all five cosmetic-frame-cost artifacts, cosmetics-frame-cost.json, cosmetics-frame-cost-summary.json and full logs. Fix real fixture/mapping failures without weakening draw counts or runtime/source identity. Before transferring to feature, isolate the implementation from this diagnostic replacement path and add permanent contract coverage.

## First runtime failure and isolated-package correction

Run 53201589067 compiled all five drivers, but every game failed before measurement. Fabric Mixin rejected ordinary classes such as BadgeRelay and SmokeClient because velow-cosmetic-cost.mixins.json claimed the entire io.github.velowgaw.velow package as a mixin package. No frame-cost report, draw-count result or performance conclusion exists from this run.

The diagnostic mixins now live under the dedicated io.github.velowgaw.velow.costmixins package. The collector remains an ordinary class outside that package. All frame-boundary injections, exact draw/vertex assertions, production source comparison, runtime checks and universal JAR identity remain unchanged. Rerun using source e55f65c35404bb3f9a176148ac0414fcae9dc02f and universal run 53200233329; its JAR SHA256 is 5937f56e3524d0786252cb1d263df301cf3d26feca08108c5d46942c6967f199. The correction itself awaits Actions/runtime verification.

## Inactivity limiter control

Package correction 0a34a28 ran successfully on all five engines in Actions 53206811712. The strict draw-count sequence completed 3,456 measured frames per engine with the exact e55 universal JAR. Original raw samples are retained. The 1.21.4 wall series developed a roughly 33.39 ms plateau in later phases, consistent with the known Vanilla idle cap; configured maxFps 260 alone is insufficient evidence of the actual active limit. These wall values must not support a throughput/FPS conclusion.

Schema 2 adds test-only input refresh before frame timing on engines with an inactivity tracker, checks the actual limit both before and after the full frame, and retains the actual limit/reason for every raw measured frame. Java 1.21.4 uses the same remapped limiter methods already exercised by stack diagnostics; 1.21.11 and 26.3 use their actual tracker APIs and require NONE/260. Older 1.20.1/1.21.1 retain explicit CONFIGURED_ONLY with null actual limit, alongside existing world/focus/menu/configured-cap checks. This affects the isolated test process only and does not change production frame limiting. All schema-2 changes await Actions; no new performance result is claimed.

## First active-limiter exact-draw result (old e55 mesh only)

Actions 53208423697 completed successfully on all five engines using driver f7e2cdee and the same e55 universal JAR. All 17,280 measured samples passed sequence and exact draw/vertex checks; 1.21.4 recorded ACTIVE_LIMIT_260/260, 1.21.11 and 26.3 NONE/260 for every sample. 1.20.1/1.21.1 retain CONFIGURED_ONLY/null. Complete raw and median/p95/p99 summaries with SHA256 provenance are preserved under frame-diagnostics/cosmetic-cost-e55-active; the preceding uncontrolled run remains preserved separately.

The first loadout is halo + jetpack + dragon (7 mesh sections, 3,312 vertices per enabled frame). This representative OFF/FULL comparison retains the higher enabled CPU and allocation values:

| Engine | Median wall ms OFF / FULL | Median CPU ms OFF / FULL | Median allocated B OFF / FULL |
| --- | --- | --- | --- |
| 1.20.1 | 14.615 / 16.088 | 1.015 / 1.603 | 83928 / 91480 |
| 1.21.1 | 14.209 / 15.280 | 1.514 / 1.967 | 82632 / 90304 |
| 1.21.4 | 18.012 / 19.141 | 1.773 / 2.215 | 84080 / 91704 |
| 1.21.11 | 27.554 / 28.922 | 8.666 / 9.185 | 144312 / 155596 |
| 26.3 | 25.831 / 28.370 | 9.678 / 10.483 | 166320 / 175440 |

These values describe this CI software-rendered scene, not device FPS, GPU duration or optimization speedup. The measured interval includes whole Minecraft frame work and instrumentation. FULL/REDUCED results and all unfavorable tails are retained in raw files. New production mesh or animation revisions must be benchmarked from their own exact universal JAR.

## New integrated production base

The diagnostic production source tree now matches 78982f609f7c48efc1eda3f7b481f37243340d34 exactly for src/main, src/platform, src/shared, late/src/main, next/src/main, production adapters/resource generators and gradle.properties. This includes the closed-wing redesign, cape lookup and visible jetpack animation. The isolated smoke adapters also retain that source’s staging/environment/player-pose corrections while adding only frame activity/limiter probes and the diagnostic collector substitution. Old e55 raw baselines remain separate.

Next: compile the five diagnostic adapters with universal_run_id=0. Only dispatch actual measurements after the new feature run publishes its exact universal artifact; pass that run ID and full source SHA. No runtime or cost result for this new geometry exists yet.

## Ornament and native convergence integration — 2 January 2027

The isolated diagnostic production tree is synchronized to feature source 52bbd9ca8907f780e15d459ab1158a8fef83944b, including the five ornamental refinements. Shared/native smoke adapters preserve the new bounded native bare-player convergence controls and diagnostic snapshots before entering the separate frame-cost collector. Source identity now compares the actual diagnostic GITHUB_SHA production tree with the supplied production source, rather than comparing a historical hard-coded base. All five engine runtime, exact-JAR checksum, limiter, sequence and actual draw/vertex gates remain mandatory.

Feature production run 53222894501 is the intended universal artifact source. Compilation and actual measurement for this synchronized diagnostic are pending; no new cost result or device/FPS improvement is claimed. Existing e55 controlled and uncontrolled raw evidence remains unchanged.
