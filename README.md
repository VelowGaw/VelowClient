<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="VelowClient logo"></p>
<h1 align="center">VelowClient 2.0</h1>
<p align="center">Performance controls · Customizable HUD · Opt-in gameplay utilities<br><strong>In development — not released</strong><br><a href="README.id.md">Bahasa Indonesia</a> · <a href="docs/2.0/README.md">Testing & remaining work</a></p>

VelowClient is a **client-side Fabric mod for Minecraft Java**, not a launcher, APK or Bedrock add-on. Version 2.0 combines Velow's optimizer with an independently implemented FastClient-inspired workspace, keeping Velow's ribbon logo, fonts, colors and themes.

![VelowClient 2.0 title screen, captured from the production 26.3 test JAR](docs/2.0/home.png)

## Included so far

- Velow rendering budgets, entity/sound coalescing, adaptive detail, frame-time Monitor and separate gameplay/menu/background FPS controls.
- Velow home menu, searchable module cards and draggable/resizable HUD panels. English and Indonesian labels; mouse/touch access from title and pause screens.
- FPS, coordinates, ping, memory, clock, direction, speed, biome, armor/effects and other text HUDs; active-module list and real mouse-click CPS.
- Opt-in auto sprint, toggle sneak, hold-to-zoom, steady hurt camera, boss-bar hiding, chat timestamps, quick text, Auto GG and tool warning.
- Session-local Velow badges in TAB and overhead names, with independent logo sides and an opt-out. No FastClient account/telemetry service is contacted.

**Not complete:** the supplied FastClient JAR contains **41 modules**. [The parity checklist](docs/2.0/feature-parity.json) lists every one, including missing modules and settings. Do not describe this build as a full merge yet. Newer engines still have [optimization/testing gaps](docs/2.0/README.md).

## Target versions

| Minecraft Java | Runtime |
| --- | --- |
| 1.20.1 | Java 17 |
| 1.21.1 · 1.21.4 · 1.21.11 | Java 21 |
| 26.3 | Java 25 |

One universal JAR is built through **GitHub Actions**, using Fabric Loader **0.20.1+** and the Fabric API matching your game. Compilation is not crash-free certification. Development artifacts are **not a 2.0 release**.

**Right Shift** or the **VelowClient** button opens the optimizer. **Modules & HUD** opens utilities and the HUD editor. Gameplay modules start off; performance profiles never enable chat automation. Saved 1.6 optimizer, theme and badge choices are preserved.

## Performance & release gate

HUD values are cached and sampled at most 5 Hz; disabled HUDs skip painting. No menu blur or decorative post-processing is added. Optimization gains still depend on workload, renderer and hardware.

**Physical Android and PC/laptop FPS improvements are not verified.** CI uses Linux software rendering; it cannot stand in for a phone or physical GPU. Release remains blocked until feature parity, five-version gameplay checks, badge checks and [matched hardware measurements](docs/2.0/README.md#hardware-check-needed-before-release) pass.

Need the last stable version? [VelowClient 1.6](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6) remains available. [Archived 1.6 documentation](docs/1.6/README.md) · [Changelog](CHANGELOG.md).
