# Performance tests

[GitHub Actions](https://github.com/VelowGaw/VelowClient/actions/workflows/build.yml) runs Minecraft Java in a flat world on Linux with Xvfb and Mesa software rendering. The benchmark uses Peaceful difficulty and disables natural mob spawning to prevent slimes from moving or killing the observer. The test driver is excluded from the release.

## 1.6 · Release verification

**Verified run:** [52593967097](https://github.com/VelowGaw/VelowClient/actions/runs/52593967097), tested merge commit `e65eb7a` (the same source tree as branch commit `30f59f5`). All four engines passed 62 JUnit tests each (**248 total**); **32 Python tests** passed both normally and with `-O`. The game jobs produced **64 required screenshots plus six GUI-scale captures**, completed all applicable UI/world/peer/terrain gates and all four menu baseline comparisons. The final candidate gate passed. [Unedited captures, exact checksum, raw measurements and coverage](1.6/README.md).

The complete production gate is required before publication. [Method and limitations](PERFORMANCE-1.6.md) document the checksum-pinned 1.5 baseline and same-runner blank/menu/menu/blank measurements required for all four engines. Each phase has 80 warm-up and 240 measured frames; each process produces 480 blank and 480 menu samples. CPU submission/extraction, frame intervals, supported render-thread allocations and first menu-frame CPU time are separate measurements. The legacy test manifest explicitly accepts the pinned baseline/current release; both drivers check the selected nested engine against the running Minecraft version, and final evidence validates both releases/checksums.

`release-evidence.json` must include both reports per engine with matching framebuffer, VSync, FPS setting, profile, sampling and JAR checksums. Missing reports, incomplete samples, invalid percentiles and non-finite values fail validation. Higher candidate frame times remain visible in the evidence; a passed completeness gate is not a performance-gain claim. The menu baseline comparison is not a 1.5-versus-1.6 gameplay comparison.

Shared regression tests also cover bounded text caches, first-visible-frame motion, disabled adaptation, cap-aware early work relief, real gameplay stalls above 500 ms, partial samples on opening Monitor, and native UI generation. Legacy production screenshot pixel checks verify that the menu logo and selected navigation icon are not covered by queued fills, in addition to the existing TAB/nametag checks. Test taps include the last painted opening/page translation instead of assuming transitions have finished. Monitor uses the last 120 active-gameplay intervals; menus/loading/paused/background/world-change boundaries are excluded by lifecycle state, not an arbitrary slow-frame cutoff. The same external recorder is needed for physical-device comparisons because 1.5 lacks these Monitor percentiles.

## 1.5 · Archived release verification

**Verified UI-refresh run:** [52571270705](https://github.com/VelowGaw/VelowClient/actions/runs/52571270705), tested commit `6770fd6` as recorded in its evidence. All four engines passed 48 JUnit tests each (192 total); 64 required in-game screenshots plus GUI-scale captures and the per-engine production gates passed. The 25 Python tests passed normally and with assertions disabled. [Archived screenshots, exact checksum and machine-readable evidence](1.5/README.md).

The 1.5 universal JAR targets **1.20.1, 1.21.1, 1.21.4 and 26.3**. The version matrix is read from the packager. The legacy engines build on Java 21; the native engine uses Java 25. Every engine runs the shared JUnit suite, including appearance persistence/contrast and exact Slate palette, desktop/phone layout and input bounds, search, reset privacy, independent settings, render budgets, discovery and FIFO work. Python packaging/evidence/resource regression tests run normally and with assertions disabled. They also check English/Indonesian parity, actual 400/500/500 font weights, licenses, badge bitmap and all 16 icons.

Every production game job checks the same universal JAR's SHA-256, selected engine and minimum Java runtime, search/reset/menu access and all eight themes. The three legacy game jobs also verify independent TAB/nametag positions, two clients without the relay, world filters, five ABBA frame-time comparisons and terrain completion. The final `release-candidate` gate rechecks artifacts and writes `release-evidence.json`. A preliminary `universal` artifact alone is not release approval.

26.3 builds in the separate `next/` project but **ships inside the universal JAR**. Its SDL/EGL production launch uses that exact JAR and a separate test driver. The native smoke gate verifies world creation, item coalescing, near/far smoke, compact Players and UI/theme screenshots. It does not establish terrain scheduling, debris, relay, independent multiplayer or legacy paired-scene coverage. Chunk pacing and debris are marked unavailable in the native UI. The evidence report explicitly records zero native peer-client tests and no native scene measurements rather than borrowing results from older versions.

The sections below are historical **1.3** and **0.2.0** results; their 11-version percentages must not be presented as new 1.5 measurements. Physical GPUs, Windows, macOS and Android remain unverified.

## 1.3 · Automatic tags

On [all 11 versions](https://github.com/VelowGaw/VelowClient/actions/runs/52400064964), two Minecraft clients detected each other without a badge relay. Both showed the logo in TAB and on the other player’s nametag.

The first launch checks that badges are the only enabled setting. The integrated server acknowledges the relay request automatically. Four screenshots check the TAB and nametag positions, and the driver also checks that switching tags off hides the local badge. Tests cover all 128 combinations of visible skin layers, a constant marker from another mod, incomplete announcements, expiry, disconnect and a saved **Off** choice.

The second launch removes the badge relay receiver before opening a fresh world. A separate Minecraft process connects to that world over loopback. Both clients start with fresh settings and must see the other player’s logo in the TAB text and nametag text. Neither side can use the relay. This exercises Minecraft’s normal player metadata synchronization. Public servers, proxies and plugins can handle those updates differently.

All 22 clients passed the text checks. The test driver starts logging metadata after the loading screen closes. It recorded both pulses on 19 clients. On the 1.21.2, 1.21.3 and 1.21.4 guests it recorded only the final pulse, so the logs cannot independently confirm the first pulse on those three clients.

Without the relay, each client checks the model-part flags of players in tracking range. A short and a long pulse in the unused eighth bit identify a participant. One announcement costs four settings updates for the whole group. A new arrival can trigger another announcement after an eight-second cooldown. While peers are nearby, the normal refresh interval is 20 seconds. The cache expires after 50 seconds at 20 ticks per second, or sooner if the TAB entry changes or the viewer disconnects. Servers that strip the bit prevent discovery. Timing jitter can delay it, and a matching pattern can produce a false positive.

## 1.3 · One file across 11 versions

Each target runs 28 JUnit tests and checks the remapped code. GitHub Actions packages all targets into one JAR. Each game job checks that file’s SHA-256, launches it with production Fabric Loader on the minimum Java runtime, and checks which engine loaded. A separate test mod checks fresh settings, all seven pages, reversible transitions, saved profiles, world filters, block debris and distant book rendering.

A simulated participant supplies the second label for the screenshots. The TAB logo and name must overlap vertically by at least 12 pixel rows. The driver checks opt-out and unknown UUIDs, then clicks the TAB control at 720 × 480. A roster test covers two participants joining and leaving.

### In-world checks

| Controlled input | Vanilla | Boost |
| --- | ---: | ---: |
| Stationary stone drops accepted for rendering | 128/128 | 1/128 |
| Smoke particles created 36 blocks away | 128/128 | 0/128 |
| Overlapping XP orbs, TNT or empty armor stands accepted per type | 8/8 | 1/8 |
| Repeated block sounds filtered in one tick | 0/8 | 7/8 |
| Block debris bursts and enchanting books filtered 30 blocks away, per type | 0/1 | 1/1 |

Both profiles keep named drops, nearby smoke, larger XP orbs and equipped or differently oriented armor stands visible. The crowd checks protect the local player, the selected target and nearby or sneaking players.

### Frame timing

Each scene compares the Vanilla profile (**A**, VelowClient loaded with all performance controls off) against one enabled control (**B**) in A → B → B → A order. Each phase discards 20 warm-up frames and records 60 frame intervals at 720 × 480 with VSync off and a three-chunk render distance. Each condition has 120 measured frames. Lower median (p50) and slow-frame (p95) times are better.

| Scene | Workload | Event counted |
| --- | --- | --- |
| Chunk pacing | Request terrain rebuilds across 65 × 65 blocks every five frames. | A deferred submission, a rebuild moved to a worker, or an upload pass with work left. A section may be counted again. |
| Crowd detail | 48 stationary player models with outer layers, iron chestplates and swords, 15–21 blocks ahead. | One simplified player render. |
| Hide distant gear | Same 48 players, equipment filter alone. | One skipped set of feature layers. |
| Embedded arrows | Same 48 players, each with eight arrows. | One embedded arrow omitted from the model. |
| Items & XP | 256 overlapping stacks of stone six blocks ahead. | One skipped item render. |

The client also checks ordering and completion of 32 upload tasks, then crosses eight chunk boundaries and verifies the ground renders at each stop. These checks are separate from the timed rebuild scene. It measures terrain rendering work, excluding server generation and network latency.

Compare paired measurements within a row. Runners differ, and short tests can include unrelated pauses. A slower result means the option took longer in that run. Physical GPUs, Android launchers and replacement chunk renderers remain unverified.

## 1.3 · Results

All **11 versions** launched the same JAR in [GitHub Actions run 52400064964](https://github.com/VelowGaw/VelowClient/actions/runs/52400064964) at commit `f2ebd48`. Each loaded only its matching engine. All 44 screenshots placed the TAB logo and name on the same row. Every version finished the 32 queued tasks in order within 7–8 frames and rendered the ground at all eight chunk crossings.

| Scene | Median frame time reduction | Lower p50 | Lower p95 | Higher p95 on |
| --- | ---: | ---: | ---: | --- |
| Chunk pacing | 6.47% | 11/11 | 10/11 | 1.21.2 |
| Crowd detail | 6.02% | 11/11 | 7/11 | 1.20.1, 1.20.3, 1.21, 1.21.3 |
| Hide distant gear | 16.40% | 11/11 | 10/11 | 1.21.3 |
| Embedded arrows | 8.08% | 11/11 | 6/11 | 1.20.1, 1.20.2, 1.20.3, 1.20.5, 1.21.1 |
| Items & XP | 36.72% | 11/11 | 11/11 | — |

Each percentage is the median across the 11 versions of `100 × (1 − on p50 / off p50)`. The 13,200 frame intervals cover five independent comparisons. Gains cannot be added together or treated as a prediction for a particular device. For example, on 1.21.2 chunk pacing reduced p50 by just 0.052 ms while p95 increased by 0.262 ms. The timed scenes measure the individual rendering controls. Badge discovery runs in a separate multiplayer test.

[All frame times by version](FRAME-TIMES-1.3.md) · [Measurements (CSV)](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/scene.csv) · [Checksums](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/SHA256SUMS.txt)

The offline test account cannot access Realms, and the Linux runners lack the narrator library. These services are outside the test coverage. The local world and integrated server ran on all 11 versions.

## 0.2.0 · Functional checks

The client sends Right Shift press, repeat, and release events through Minecraft’s keyboard handler during gameplay and on the title and pause screens. It checks that holding the key does not toggle twice, clicks the **×** button, switches profiles, checks saved settings, and compares Vanilla with Boost.

| Controlled input | Vanilla | Boost |
| --- | ---: | ---: |
| Stationary stone drops accepted for rendering | 128/128 | 1/128 |
| Smoke particles created 36 blocks away | 128/128 | 0/128 |
| Overlapping XP orbs, TNT, or empty armor stands accepted per type | 8/8 | 1/8 |
| Repeated block sounds filtered in one tick | 0/8 | 7/8 |

Named drops, equipped armor stands, and nearby smoke passed both profiles.

### Frame timing

The client renders 256 identical stacks of stone at the same position, six blocks in front of the camera. It compares Vanilla (A) with only the item and XP optimizer enabled (B). The test runs A → B → B → A at 720 × 480 with VSync off and a three-chunk render distance. Each phase discards 15 warm-up frames and records 30 frame intervals.

Median (p50) and 95th percentile (p95) frame times are in milliseconds. Lower values mean shorter frame intervals. This scene isolates overlapping items. Results on physical GPUs, mobile launchers, and less crowded worlds may differ.

### 0.2.0 results

All 11 versions passed the [automated test run](https://github.com/VelowGaw/VelowClient/actions/runs/52377874960) on commit `4fd7ac7`. The optimizer skipped 255 duplicate item renders per measured frame in this scene. Each row compares two settings on the same runner. Hardware can differ between rows.

| Minecraft | Java | Vanilla p50 | Optimizer p50 | Vanilla p95 | Optimizer p95 |
| --- | ---: | ---: | ---: | ---: | ---: |
| 1.20.1 | 17 | 32.197 | 22.089 | 46.509 | 30.145 |
| 1.20.2 | 17 | 40.651 | 27.991 | 52.872 | 42.777 |
| 1.20.3 | 17 | 21.790 | 14.948 | 30.329 | 32.132 |
| 1.20.4 | 17 | 30.713 | 20.591 | 41.656 | 29.017 |
| 1.20.5 | 21 | 42.237 | 26.138 | 73.207 | 36.862 |
| 1.20.6 | 21 | 23.314 | 13.872 | 36.731 | 23.059 |
| 1.21 | 21 | 45.793 | 33.134 | 56.332 | 57.869 |
| 1.21.1 | 21 | 36.129 | 28.222 | 55.946 | 41.821 |
| 1.21.2 | 21 | 37.638 | 31.816 | 50.633 | 41.345 |
| 1.21.3 | 21 | 36.724 | 22.382 | 46.276 | 36.976 |
| 1.21.4 | 21 | 48.273 | 35.542 | 73.787 | 50.270 |

Median frame time decreased on all 11 versions. The 95th percentile increased on 1.20.3 and 1.21, so some slower frames took longer on those versions.
