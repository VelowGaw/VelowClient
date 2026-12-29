# VelowClient 1.6 · In-game workspace and evidence

Unedited screenshots and exact evidence from [successful production run 52593967097](https://github.com/VelowGaw/VelowClient/actions/runs/52593967097), tested commit `e65eb7a` (the same source tree as `30f59f5`). All four versions ran the same universal JAR. Images below come from the **1.21.4 game artifact**, except the explicitly labeled native **26.3** Optimizer/compact captures. Files were copied byte-for-byte, without replacing FPS values. The archived [1.5 gallery](../1.5/README.md) remains available.

## Optimizer · Minecraft 1.21.4

The 1.6 workspace keeps IBM Plex Sans 400/500, Geist Mono 500, search, live version/profile status and independent **− / percentage / +** UI sizing. Surfaces are simple rectangles; decorative VFX are removed. Legacy 1.20.1/1.21.1 rendering uses a batching scope, while 1.21.4 and native 26.3 retain their own deferred rendering paths.

![VelowClient 1.6 Optimizer in Minecraft 1.21.4](optimizer.png)

## Search

Localized feature names and descriptions are searched across pages. This production capture searches for “ambient”; unrelated settings disappear. Its FPS counter is unchanged.

![Search results in VelowClient 1.6](search.png)

## Appearance

All eight themes remain. **Menu animations** replaces the old decorative-effects controls and toggles lightweight opening, closing and page transitions. Legacy reduced motion, theme and UI-size preferences still load. Oversampling is now 2×; physical-device font clarity still needs validation.

![Appearance with eight themes and Menu animations, without decorative VFX controls](theme-slate.png)

<details>
<summary>All eight themes — unedited 1.6 production captures</summary>

| Ocean | Sage |
| --- | --- |
| ![Ocean](theme-ocean.png) | ![Sage](theme-sage.png) |

| Iris | Clay |
| --- | --- |
| ![Iris](theme-iris.png) | ![Clay](theme-clay.png) |

| Mist | Rose |
| --- | --- |
| ![Mist](theme-mist.png) | ![Rose](theme-rose.png) |

![Graphite](theme-graphite.png)

</details>

## Monitor after Reset Defaults

The screenshot below is intentionally captured before gameplay samples exist. The new p50/p95 field must show `--`, not an invented 0 ms result. During active play it retains the latest 120 frame intervals and preserves the final partial sample when you open the panel. This small diagnostic window is not a full-run benchmark. Real gameplay stalls above 500 ms are included; inactive states break the sequence.

![Monitor after reset with an explicitly empty frame-time reading](monitor-empty.png)

## Compact layout · Native Minecraft 26.3

A 720×480 Linux CI window, **not an Android photograph or hardware performance test**. Native 26.3 is included in the same universal JAR and requires Java 25 plus launcher support for SDL/rendering. Chunk pacing and block debris stay marked N/A. Native terrain/debris, relay and independent two-client coverage are not claimed.

![Compact native Players panel](players-compact.png)

![Native Optimizer marking unavailable features as N/A](optimizer-26.3.png)

## Independent menu size

The production driver checks resize/reset persistence and real clicks at Minecraft GUI scales 1 and 3. These captures show the same menu size despite the different game GUI scale.

| GUI scale 1 | GUI scale 3 |
| --- | --- |
| ![Menu at GUI scale 1](ui-gui-1.png) | ![Menu at GUI scale 3](ui-gui-3.png) |

## Player badges

Independent nametag/TAB positions remain available; disabling badge sharing stays respected after profiles, upgrades and Reset Defaults. Legacy tests also run two independent clients without the relay. Badges are not identity verification and servers can observe/filter their marker.

![Players controls in 1.6](players.png)

| Nametag left · TAB right | Nametag right · TAB left |
| --- | --- |
| ![Left nametag logo](nametag-left.png) | ![Left TAB logo](tab-left.png) |

![Default right-side positions](badges.png)

## Tested artifact and menu comparison

| Minecraft | Java | JUnit passed | Required screenshots | Independent peer clients |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 17 | 62 | 17 | 2 |
| 1.21.1 | 21 | 62 | 17 | 2 |
| 1.21.4 | 21 | 62 | 17 | 2 |
| 26.3 | 25 | 62 | 13 | 0 |

**248 Java tests, 32 Python tests normally and with `-O`, 64 required screenshots plus six GUI-scale captures.** All game jobs and the final exact-JAR candidate gate passed. Native coverage remains UI/world/item/particle smoke and menu measurement, not legacy terrain/debris or independent-peer testing.

### Menu results: published 1.5 → 1.6

| Minecraft | Menu CPU p95 (ms) | Frame interval p95 (ms) | Render-thread allocation p50 (bytes) |
| --- | ---: | ---: | ---: |
| 1.20.1 | 3.441 → 1.266 | 16.902 → 16.875 | 511,292 → 102,008 |
| 1.21.1 | 2.733 → 1.122 | 17.182 → 17.164 | 459,304 → 93,568 |
| 1.21.4 | 1.325 → 0.959 | 17.212 → 17.227 | 299,104 → 91,520 |
| 26.3 | 1.054 → 0.348 | 57.962 → 53.067 | 235,960 → 66,896 |

CPU submission/extraction and allocation measurements were lower in this run, but **legacy total frame intervals stayed almost unchanged**; 1.21.4 p95 increased slightly rather than improving. Do not translate menu CPU savings into an FPS-gain claim. Raw unrounded p50/p95, blank controls and first-menu-frame CPU values are all retained in JSON. First-frame results are measured separately and must not be inferred from warmed-up p95.

Comparison scope: same-runner Linux software rendering; blank/menu/menu/blank, 80 warm-up and 240 measured frames per phase, 720×480, VSync off, FPS setting 260, Vanilla profile and default appearance. The FPS option does not guarantee that vanilla/renderer title-screen pacing is uncapped. CPU submission/extraction is **not GPU time**. Menu comparisons do not establish a gameplay gain over 1.5, and unfavorable results remain visible.

SHA-256 of the exact tested `VelowClient-1.6.jar`:

```text
6d756dffed901a73b30a583e41142fe5ac8d4a2086e1da73d62514aef048248a
```

- [Machine-readable evidence and raw baseline/current statistics](release-evidence.json)
- [Exact JAR checksum](jar.sha256)
- [Release notes and installation](../RELEASE-1.6.md)
- [Method, limits and required vivo Y21 comparison](../PERFORMANCE-1.6.md)

Physical Android devices, Windows/macOS and hardware GPUs remain unverified. No image or CI timing establishes that the reported vivo Y21 drops are fixed. Do not use a preliminary `universal` artifact as release approval.
