<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="VelowClient logo"></p>

> Development scope, 2 January 2027: ten capes, optimization and important features. The new FPS HUD/Monitor/recording and ambient CPU changes passed combined five-engine preflight [53300017099](https://github.com/VelowGaw/VelowClient/actions/runs/53300017099); actual-game verification for this revision is pending. The previous cape-only build passed full production [53293634293](https://github.com/VelowGaw/VelowClient/actions/runs/53293634293). [FPS definitions and a labelled historical example](docs/2.0/optimization/fps-recordings.md) · [Recorded improvements and regressions](docs/2.0/optimization/cape-only-4ffacfb.md). Physical-device performance, Android loading and stable release remain unverified.
<h1 align="center">VelowClient 2.0</h1>
<p align="center">Performance controls · Customizable HUD · Opt-in gameplay utilities<br><strong>In development — not released</strong><br><a href="README.id.md">Bahasa Indonesia</a> · <a href="docs/2.0/README.md">Testing & remaining work</a></p>

VelowClient is a **client-side Fabric mod for Minecraft Java** with performance controls, a customizable HUD and opt-in utilities. Version 2.0 is independently implemented and keeps Velow's visual identity; it does not use FastClient's account/telemetry services.

The current menu revision bundles [Plus Jakarta Sans](src/main/resources/assets/velowclient/font/jakarta-ofl.txt) for descriptions/headings and [JetBrains Mono](src/main/resources/assets/velowclient/font/jetbrains-ofl.txt) for counters, with offline Lucide icons. **Module**, **Optimizer** and **Preset** share one sidebar. Module filters stay above a responsive grid of up to three columns. [Current revision and verification status](docs/2.0/jakarta/README.md) · [Earlier two-client badge and FPS Boost evidence](docs/2.0/peers/README.md).

**Right Shift** → **Module** opens the utility list. **HUD** opens the layout editor with a grid, alignment guides, snapping and individual panel sizes. The home screen also offers a Fabric mod browser and ten local-only capes.

![Original 1.21.4 home screen](docs/2.0/ui/1.21.4/home.png)

## Optimization focus

| Workload | Change | Important limit |
| --- | --- | --- |
| Repeated ambient particles | Coalesce matching cell/type/motion requests per tick **before construction**; bound range/count | Built-in ambient allow-list only; effects within four blocks and combat particles are preserved |
| Items, crowds, sounds | Coalesce redundant visuals/sounds; reduce distant player detail | World entities, simulation and server rules are not merged or changed |
| Render CPU overhead | Earlier disabled-feature exits, fewer temporary callbacks and unnecessary calculations | Some changes are 26.3-specific; this does not replace Minecraft's renderer |
| Chunk spikes and HUD | Budget chunk work where supported; cache HUD data; no decorative blur/post-processing | Chunk pacing remains unavailable on 1.21.11/26.3; keystrokes update per tick, other HUD data at most 5 Hz |

**Preset → FPS Boost** sets Adaptive FPS to 240 and respects lower Minecraft limits. It leaves gameplay uncapped by Velow. To keep PvP cues, it leaves equipment, projectiles, TNT, explosion flashes and terrain timing alone. Balanced targets 60 FPS. Mobile and Battery cap gameplay at 45 and 30 FPS. Optimizations start off; old files keep their choices until a preset is selected. Gameplay and chat modules remain opt-in.

**Frame stability:** following reports of lag in 1.6, the FPS stabilizer now tracks repeated slow frames even at high average FPS. Monitor displays recent average, minimum and peak FPS. The FPS HUD also has optional average/minimum and local appearance controls. Lighter item stacks limits ordinary resting drops beyond six blocks to two visible models, preserving the underlying item count. This option starts off for old files and is selected by Boost, Mobile and Battery. [Progress and outstanding checks](PROGRESS.md) · [Measurement method](docs/2.0/PERFORMANCE.md). Physical-device improvements remain unverified.

In a world, choose **Monitor → Record 60 s**, resume gameplay and return to **Save FPS record**. The local JSON includes average, instantaneous minimum/peak and 1% low FPS, raw intervals, actual runtime/renderer facts when available, loaded mods and the tested JAR hash. Heap and OS-reported memory are separate. Unknown specifications remain null. No automatic upload is involved. [Definitions, limits and the historical short FPS example](docs/2.0/optimization/fps-recordings.md).

## Features and compatibility

- Universal JAR targets: **1.20.1 · 1.21.1 · 1.21.4 · 1.21.11 · 26.3**, using Java 17 / 21 / 21 / 21 / 25 respectively.
- Switchable Velow home menu, module search, draggable/resizable HUD, English/Indonesian labels and eight themes. Existing 1.6 optimizer/theme/badge preferences are preserved.
- Opt-in FPS/coordinates/ping/memory/CPS HUDs and sprint, sneak, zoom, camera, chat and tool-warning utilities. **Players → VelowClient badges** controls sharing and the independent TAB/nametag positions. [Badge and Monitor screenshots](docs/2.0/monitor/README.md). Without a relay, nearby players need the server to forward skin metadata. The local badge alone cannot confirm discovery.
- Zoom settings: **1.5–10×** in half steps, hold/toggle activation and optional **180 ms** transitions. Defaults preserve instant 3× hold zoom; editing/resetting settings never enables the module or changes Minecraft's saved FOV. [Current verification scope](docs/2.0/README.md#configurable-zoom-continuation).
- Crosshair settings include four shapes, size, half-pixel thickness, center gap and RGB/hex color with a preview. [UI, pixel and restoration checks passed across five engines](docs/2.0/crosshair/README.md).
- **Right Shift** / the **VelowClient** button opens the optimizer; **Modules & HUD** opens the workspace.

## Original previews and FPS evidence

[All 52 original captures: Home, Cosmetics, HUD, settings, Players and eight themes](docs/2.0/ui/README.md). The linked screenshots show an older UI. The current collection is cape-only; remote cape synchronization remains unfinished.

![Current production module UI, 1.21.4 at 1080p](docs/2.0/jakarta/1.21.4-modules.png)

[Original optimizer screenshots and measured FPS/frame-time results](docs/2.0/frame-diagnostics/README.md). The published numbers come from a specific Linux software-rendered fixture; physical Android/desktop results remain unverified. The next investigation repeats longer STACKS/BOOST comparisons and retains CPU, allocation and profile evidence.

## Actual status

- Checkpoint `15912d4`: five launches, two peers per engine, 700 Java executions, 242 required captures and the candidate gate passed. Extended 26.3 diagnostics passed; 1.21.4 hit a driver timeout, so the full workflow failed. The timeout/HUD-label/full-gallery revision needs its own Actions results. [Screenshots and source/JAR provenance](docs/2.0/jakarta/README.md).
- [Checkpoint `b3014c6` passed production on all five engines](https://github.com/VelowGaw/VelowClient/actions/runs/52907004050): 700 Java test executions, 83 Python tests normally and with `-O`, 232 required captures, and two actual clients per version. Full HD HUD comparisons cover 50/75/100%. This predates the Jakarta revision; its CI status is tracked [separately](docs/2.0/jakarta/README.md).
- [Five in-world stack comparisons](docs/2.0/stacks/five/README.md) recorded lower median and p95 intervals in each version. The p99 increased on 1.21.1 and 26.3. [Earlier results](docs/2.0/stacks/README.md) include slower chunk, projectile and native menu measurements.
- **Unreleased and incomplete:** the [41-module inventory](docs/2.0/feature-parity.json) records unfinished features/settings. This is not full feature parity.
- Configurable zoom and its older-engine input fix passed [all five production launches and the candidate gate](https://github.com/VelowGaw/VelowClient/actions/runs/52663976584). [Separate zoom evidence](docs/2.0/zoom/README.md); not an FPS or full-parity claim.
- GitHub Actions builds and runs the production JAR. New particle checks retain raw duration/allocation samples, require **64 identical requests → one particle**, and separately check nearby/combat effects. That is a specific fixture, **not 64× FPS**.
- [Five-version production validation passed](https://github.com/VelowGaw/VelowClient/actions/runs/52653540232): 430 Java test executions, 59 Python tests (normal and `-O`), 97 required captures. Median smoke-burst allocation fell 92.53%; menu/specific-scene regressions remain [documented](docs/2.0/PERFORMANCE.md#hasil-terverifikasi-30-desember-2026).
- Linux software rendering cannot establish Android or desktop-GPU gains. Release remains blocked on feature parity, gameplay/badge checks and matched physical-device measurements. [Evidence and remaining work](docs/2.0/README.md).

[Changelog](CHANGELOG.md) · [New-session handoff](docs/2.0/SESSION-HANDOFF.md) · [2.0 development PR](https://github.com/VelowGaw/VelowClient/pull/3) · Last stable: [1.6](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6).


