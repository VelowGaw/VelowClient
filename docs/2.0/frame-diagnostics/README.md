# FPS and frame stability diagnostics / Diagnostik FPS dan kestabilan frame

VelowClient reduces redundant render work while preserving the underlying game state. This investigation targets recurring slow frames that a high average FPS can hide. The CI-only driver is separate from the distributed mod and does not add a gameplay feature or change saved preferences.

VelowClient mengurangi kerja render berulang tanpa mengubah simulasi atau jumlah barang. Tahap ini menelusuri frame lambat berulang; bukan menambah pembatas FPS atau menyatakan 2.0 sudah stabil.

## Original UI preview / Preview UI asli

These original production PNGs show the Jakarta sidebar, module grid, switches and optimizer. Their source is the tested d31baaff20530f9cb7671a3ae82572e4bbd3fcba JAR; they are not mockups. Font sharpness and the newer-engine 720p capture state still need review. A menu FPS counter is one instant, not a gameplay benchmark.

![Original 1.21.4 module UI at 1920×1080](../jakarta/1.21.4-modules.png)

![Original 1.21.4 optimizer at 1920×1080](../jakarta/1.21.4-boost-optimizer.png)

[Complete gallery: Home, Cosmetics, HUD, settings, eight themes and all52 captured states](../ui/README.md) · [Five engines and original720p/1080p PNGs](../jakarta/README.md).

## Measured baseline / Baseline terukur

Source d31baaff20530f9cb7671a3ae82572e4bbd3fcba; tested merge 6d78e15c09b1c253291ac1442e11353f32f02489; [production run 53138360936](https://github.com/VelowGaw/VelowClient/actions/runs/53138360936). JAR SHA-256: c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178. [Raw evidence](../jakarta/release-evidence.json).

The following is the existing 256-item BOOST fixture, OFF → ON, on Linux software rendering. Equivalent median FPS is calculated as 1000 / p50 milliseconds; it is not an average FPS or a result from a physical phone/laptop/PC.

| Minecraft | Equivalent median FPS | Frame p95 ms | Frame p99 ms |
| --- | ---: | ---: | ---: |
| 1.20.1 | 111.1 → 154.3 | 10.461 → 8.065 | 11.439 → 8.755 |
| 1.21.1 | 110.3 → 148.8 | 10.368 → 7.995 | 11.026 → 10.687 |
| 1.21.4 | 87.5 → 123.9 | 15.904 → 10.310 | 17.486 → 11.642 |
| 1.21.11 | 27.8 → 47.2 | 42.141 → 26.308 | 47.616 → 28.198 |
| 26.3 | 60.4 → 107.1 | 22.637 → 12.421 | 26.528 → 13.276 |

Unfavorable results remain visible. STACKS_REPEAT on 1.21.4 increased p95 12.546 → 15.933 ms and p99 13.620 → 17.750 ms. STACKS on 26.3 increased p95 20.583 → 21.895 ms and p99 23.456 → 26.006 ms, while its repeat improved. MARKS on 1.21.4 increased p95 18.641 → 20.586 ms and p99 20.560 → 27.726 ms. The original groups have only 120 samples, so p99 alone cannot identify a cause.

## Current investigation / Pengujian lanjutan

Status at source `15912d4`: all five production launches and the exact-JAR candidate gate passed, while the legacy long diagnostic hit the smoke driver’s 6000-tick guard at stage 9. The next driver change grants opt-in diagnostics 60000 ticks, preserving the normal 6000-tick guard and 17-minute process / 60-minute job deadlines. The 26.3 diagnostic passed all three processes in run 53149786237 (artifact 18408011126); the full workflow failed only at legacy diagnostics. New-run results must be read separately. Baseline/current production JARs are currently byte-identical; their comparison is a runner/control measurement, not evidence of a new optimization.

- Target 1.21.4 (Java 21) and 26.3 (Java 25); fixed 1920×1080, GUI scale 2, view distance 3, simulation distance 5, VSync off and Minecraft maximum 260 FPS.
- STACKS and BOOST each run three complete OFF → ON → ON → OFF repetitions. Each phase discards 100 warmup frames and retains 600 measured frames. Each repetition keeps 1200 OFF and 1200 ON samples.
- Every measured frame must have an active world, camera, window and expected limiter. Phase boundaries verify all 256 entities still contain 64 items. STACKS saves 768 model copies per ON frame; BOOST groups 255 duplicate draws and saves three copies in the remaining draw. OFF saves neither.
- Separate processes measure the pinned baseline and current JAR on the same runner. Raw wall intervals, render-thread CPU, allocations, per-frame work counters and phase timestamps remain in diagnostic.json. Unsupported counters are null.
- A third, separate current-JAR process records JFR. Its instrumented timings are never pooled with timing passes. GC/safepoint logs and phase timestamps support investigation; sampling alone does not establish causality.
- Actions artifacts stack-diagnostics-1.21.4 and stack-diagnostics-26.3 contain every repetition, comparison Markdown, raw JSON and profile/log files. The existing five-engine production candidate gate remains separate.

## Release boundary / Batas rilis

Release waits for the full feature inventory, cosmetics, UI, compatibility, stable behavior and matched Android/desktop measurements. CI software rendering cannot prove physical-device gains. Gameplay/chat remain opt-in, old preferences are preserved, and external cosmetic services still require approval. [Progress](../../../PROGRESS.md) · [Feature inventory](../feature-parity.json).

Repository explanations focus on purpose, features, previews, measured performance and remaining limits. Release notes must explain the final behavior and evidence when an authorized stable release is ready.
