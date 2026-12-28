# Performance tests

[GitHub Actions](https://github.com/VelowGaw/VelowClient/actions/workflows/build.yml) runs the Minecraft Java development client in a flat world on Linux with Xvfb and Mesa software rendering. The test client is excluded from release JARs.

## Functional checks

The client sends Right Shift press, repeat, and release events through Minecraft’s keyboard handler during gameplay and on the title and pause screens. It checks that holding the key does not toggle twice, clicks the **×** button, switches profiles, checks saved settings, and compares Vanilla with Boost.

| Controlled input | Vanilla | Boost |
| --- | ---: | ---: |
| Stationary stone drops accepted for rendering | 128/128 | 1/128 |
| Smoke particles created 36 blocks away | 128/128 | 0/128 |
| Overlapping XP orbs, TNT, or empty armor stands accepted per type | 8/8 | 1/8 |
| Repeated block sounds filtered in one tick | 0/8 | 7/8 |

Named drops, equipped armor stands, and nearby smoke passed both profiles.

## Frame timing

The client renders 256 identical stacks of stone at the same position, six blocks in front of the camera. It compares Vanilla (A) with only the item and XP optimizer enabled (B). The test runs A → B → B → A at 720 × 480 with VSync off and a three-chunk render distance. Each phase discards 15 warm-up frames and records 30 frame intervals.

Median (p50) and 95th percentile (p95) frame times are in milliseconds. Lower values mean shorter frame intervals. This scene isolates overlapping items. Results on physical GPUs, mobile launchers, and less crowded worlds may differ.

## v0.2.0 results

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
