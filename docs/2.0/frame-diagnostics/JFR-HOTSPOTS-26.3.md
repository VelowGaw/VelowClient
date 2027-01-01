# Optimizer JFR sample investigation — Minecraft 26.3

This is diagnostic evidence from an older source, not a performance claim for the current 3D cosmetics.

- Original production run: 53170740066, source `0a4835337f28740ac1e508306c42edaa0ab4eccb`.
- Exact universal JAR SHA-256: `79bc6e2ea3a3a1692fc1dafb3332cb9244ad96081c1950ffbc2a467b600df0e2`.
- Original artifact: 18416063365, `stack-diagnostics-26.3`, ZIP SHA-256 `e3da4f1417f76452b2681ed1af0cd99d2dac9c4fa362bab435b23abbec5da994`.
- Repaired analysis: diagnostic branch `diagnostic/optimizer-jfr-hotspots`, source `fea20a6d90024df4ec5eef13e78ed3281eaae911`, [Actions run 53199308434](https://github.com/VelowGaw/VelowClient/actions/runs/53199308434), completed successfully.
- Analysis artifact: [18425387403](https://github.com/VelowGaw/VelowClient/actions/runs/53199308434/artifacts/18425387403), ZIP SHA-256 `0c776728e150986318f497bd1f836fc36ff50b196fd989190892b1524d34b0b3`. It includes thread identification, measured-window aggregates, whole-recording aggregates, the compressed raw JFR JSON export and provenance. Actions artifacts expire; this page does not substitute for the raw evidence.

## Correct thread identification

The client render thread in this recording is Java thread **3**, named **main**, OS thread 4818. Selecting the literal name `Render thread` produced empty results in the earlier analysis run 53184485189. Those zero counts were an invalid selection, not evidence of zero CPU or allocation cost.

The repaired workflow identifies exactly one thread with sampled `net.minecraft.client.Minecraft.run/runTick` roots (17,794 events with those roots), then aggregates by its Java thread ID. It fails if identification is absent or ambiguous, or if either event type is missing. The whole recording has 6,731 execution and 30,108 allocation sample events; the identified thread has 4,214 execution and 16,887 allocation sample events. Whole-recording totals include startup, UI and test-driver work, so the table below filters them out.

## Measured diagnostic windows

All 24 original profile measurement windows are verified against `diagnostic.json`, including source, JAR, engine, case, repetition, phase and active-state identity. Both edges have a 5 ms guard because the markers use millisecond wall time. Every window contains samples. Each group aggregates six phases of 600 measured frames, drawn from three ABBA repetitions. The time column is the combined guarded measurement-window duration, not sampled CPU time.

| Group | Window ms | Execution samples | Allocation samples | Estimated allocation weight bytes |
|---|---:|---:|---:|---:|
| STACKS off | 178,395 | 1,073 | 4,079 | 2,394,977,928 |
| STACKS on | 160,312 | 874 | 2,749 | 1,697,446,552 |
| BOOST off | 180,406 | 844 | 4,036 | 2,378,984,896 |
| BOOST on | 121,896 | 329 | 782 | 483,840,536 |

These are JFR `ObjectAllocationSample` weights, which estimate allocated bytes represented by samples. They are not exact allocations, retained heap, method duration, GPU time or FPS. Profiling changes execution; uninstrumented timing passes remain separate. Do not turn this table into a hardware gain claim or use it to dismiss p95/p99 regressions.

## Concrete call paths

The largest item-render allocation path is:

`PoseStack.Pose.<init> ← Pose.copy ← SubmitNodeCollection.submitItem ← ItemStackRenderState.LayerRenderState.submit ← ItemEntityRenderer.submitMultipleFromCount`.

Its sampled allocation weight is 596,280,208 bytes with STACKS off and 264,240,688 with STACKS on over the respective guarded windows. Other item paths include `ItemEntityRenderer.createRenderState` and `ItemStackRenderState.getModelBoundingBox/visitExtents`. This identifies deferred item submission and transform ownership as specific areas to investigate. It does not establish that pooling those objects is correct: deferred submissions may retain pose objects until consumption. The current native `FrameMixin` already coalesces eligible duplicate entities in the visibility path before render-state extraction.

With BOOST on, prominent remaining sampled allocation paths are:

- 112,521,632 estimated bytes: `Vec3.atLowerCornerWithOffset ← Vec3.atCenterOf ← EnvironmentAttributeReader.getValue ← ClientLevel.doAnimateTick`.
- 81,324,248 estimated bytes: `ImmutableCollections.AbstractImmutableList.iterator ← EnvironmentAttributeSystem.ValueSampler.computeValuePositional ← … ← ClientLevel.doAnimateTick`.

These are Vanilla environment-animation work, not current cosmetic geometry. Disabling animation or reusing mutable objects without ownership and behavior checks would change the workload. This report alone does not establish a runtime optimization. In measured BOOST-on samples the nearest Velow caller is `Optimizer.skip` in 26 execution samples; a sampled caller is not a measured method duration.

## Next evidence

Measure the new cosmetic mesh in the actual draw path with exact-JAR provenance, cosmetics off/full/reduced comparisons, warmed resources, raw wall/CPU/allocation samples and actual draw counters. The existing pose-policy microbenchmark excludes geometry submission and cannot replace this. Any optimization should preserve deferred lifetime, gameplay/visual behavior, saved preferences and all five engine launches, then repeat the same uninstrumented comparison including unfavorable results. Android/MobileGlues and physical desktop/laptop measurements remain missing.

## Bahasa Indonesia

Analisis lama salah memilih nama thread sehingga menghasilkan angka nol. Perbaikan memilih thread client yang benar berdasarkan stack Minecraft, memisahkan 24 jendela pengukuran dari startup/UI, dan menyimpan ekspor mentah terkompresi. Angka alokasi di atas adalah bobot estimasi sampel JFR dari source lama sebelum redesign 3D, bukan RAM terpakai, FPS atau bukti optimasi pada HP/PC. Target investigasi yang nyata adalah salinan pose/submission item; jangan mengubah kepemilikan objek deferred atau mematikan animasi Vanilla hanya demi angka lebih rendah. Pengukuran gambar mesh baru serta perangkat fisik tetap diperlukan.
