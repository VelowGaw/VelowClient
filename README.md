<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="VelowClient logo"></p>

> Scope, 2 January 2027: ten capes, optimization and important features. FPS HUD/Monitor/recording passed five games and the candidate gate on [isolated source 3336fcf](https://github.com/VelowGaw/VelowClient/actions/runs/53305372654). [Original FPS previews/raw records](docs/2.0/fps-four-engines/README.md) · [FPS definitions](docs/2.0/optimization/fps-recordings.md). UI readability, Android loading and physical-device performance remain unfinished. Unreleased.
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

![Actual Minecraft 1.21.4 FPS settings](docs/2.0/fps-four-engines/1.21.4/fps-settings.png)

[Four-engine originals and source/JAR provenance](docs/2.0/fps-four-engines/README.md). The archive preserves narrow HUD overlaps, small Monitor text and the original 26.3 default-state capture. Stricter edited-pixel verification passed all five engines on 3336fcf; CI screenshots do not establish physical-device FPS.

[All 52 original captures: Home, Cosmetics, HUD, settings, Players and eight themes](docs/2.0/ui/README.md). The linked screenshots show an older UI. The current collection is cape-only; remote cape synchronization remains unfinished.

![Current production module UI, 1.21.4 at 1080p](docs/2.0/jakarta/1.21.4-modules.png)

[Original optimizer screenshots and measured FPS/frame-time results](docs/2.0/frame-diagnostics/README.md). The published numbers come from a specific Linux software-rendered fixture; physical Android/desktop results remain unverified. The next investigation repeats longer STACKS/BOOST comparisons and retains CPU, allocation and profile evidence.

## Actual status

- Source 3336fcf passed five builds/tests, five games, two clients per engine and the candidate gate in 53305372654. Long diagnostics were skipped on that isolated dispatch; both original d783 diagnostics passed in 53300862474. Adverse results remain recorded.
- All 41 inventory entries remain: 13 implemented, 19 partial, 8 pending, 1 external-service. Waypoints and Block Overlay remain isolated and are not counted complete.
- Historical short example: average 82.1 → 108.7 FPS, instantaneous minimum 52.3 → 70.9 FPS, peak 91.6 → 124.9 FPS. Each condition has 120 pooled intervals, about one second of software-rendered CI; OFF still includes Velow. [Definitions and limits](docs/2.0/optimization/fps-recordings.md). This is neither physical-device FPS nor clean unmodded Minecraft.
- Stable release requires complete features/settings/UI, remote cape/account/group/cross-version proof, newer-engine terrain, the unresolved MojoExtended/MobileGlues loading report and matched physical-device benchmarks. [Progress and evidence](PROGRESS.md).

[Changelog](CHANGELOG.md) · [New-session handoff](docs/2.0/SESSION-HANDOFF.md) · [2.0 development PR](https://github.com/VelowGaw/VelowClient/pull/3) · Last stable: [1.6](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6).


