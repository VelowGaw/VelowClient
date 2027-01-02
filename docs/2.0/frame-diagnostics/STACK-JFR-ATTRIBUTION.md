# Existing stack JFR attribution

This isolated diagnostic reads existing GitHub Actions artifacts. It does not launch Minecraft, change production sources or rerun an expensive benchmark. The first input is historical source 52bbd9ca8907f780e15d459ab1158a8fef83944b, production run 53222894501, artifact 18435209970 (stack-diagnostics-1.21.4), exact JAR SHA-256 d7c0f8589de6e27a8f6dc7f4f8f30406475efea799ff54314f33f6e4142f4daf. This source predates cape-only removal. Retained class names come from the production tree at 4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b; retired accessory classes and smoke drivers do not become retained optimization targets.

The workflow verifies the source run, artifact identity and retained commit/tree before downloading. Java's JFR tool exports execution, native-method and allocation sample events. Attribution uses the Render thread only, selected from the actual nested thread identity, inside the 24 measured profile windows with recorded millisecond epoch bounds. Warmup gaps and other threads are counted separately. Recursive occurrences of the same method count once per event. Full JSON retains every phase, missing thread/stack/weight, truncated stack, known signed weight, zero count and unmapped Velow or merged-mixin candidate. Inclusive methods overlap and cannot be added together. First-retained is a stack position, not an exclusive profiler.

Execution/native sample counts do not measure exact CPU time. Allocation-sample weights are JFR's recorded sampled byte weights, not exact per-method allocation totals. The separate timing pass remains separate; it is recomputed against the pinned d31baaff20530f9cb7671a3ae82572e4bbd3fcba baseline (JAR c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178), which is an earlier development source, not a published 1.6 baseline. All unfavorable timing rows remain.

## Verified historical timing context

The old 1.21.4 fixture uses 256 item entities, stack size 64, 100 warmup frames per phase, ABBA OFF/ON/ON/OFF, three repetitions per STACKS/BOOST case, 600 measured frames per phase and 14,400 samples per pass. Settings are 1920x1080, GUI scale 2, render distance 3, simulation distance 5, VSync off, focus pause off and active limiter 260. All three old raw reports passed independent ZIP CRC/size checks and phase/counter/interval checks. Current timing JSON SHA-256: 913f9553d83048f233bf90b5f243e1380458ccf574cd988cd2c4a95eeb95e62b.

BOOST ON retained a regression against that pinned baseline:

| Repetition | Allocation p95 bytes, baseline/current | CPU p95 ms, baseline/current | Frame p99 ms, baseline/current |
| --- | --- | --- | --- |
| 1 | 116472 / 120304 | 4.832979 / 5.105067 | 45.216531 / 45.086632 |
| 2 | 116360 / 120136 | 4.902984 / 5.051008 | 45.823565 / 46.748153 |
| 3 | 117904 / 121720 | 5.013045 / 5.201138 | 49.186199 / 50.187680 |

The allocation increase appears in OFF and other case rows as well. These observations do not establish the responsible method, a regression in the later cape-only source, or physical-device FPS. JFR attribution is pending its own Actions run. A new cape-only comparison is being produced separately; never relabel these old inputs as that result.
