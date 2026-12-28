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
