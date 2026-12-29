# VelowClient 1.5 · In-game workspace

Unedited captures from [successful production CI run 52571270705](https://github.com/VelowGaw/VelowClient/actions/runs/52571270705), testing the refined 1.5 workspace. The exact tested commit is recorded in [release-evidence.json](release-evidence.json). All four Minecraft versions launched the same universal JAR with only their matching engine selected.

## Optimizer · Minecraft 1.21.4

IBM Plex Sans 400/500, Geist Mono 500 counters, charcoal Slate palette, compact aligned cards and live version/profile status. Repeated row icons, numbering and boxed status pills are removed. The search field sits left of the real FPS counter; Reset Defaults is in the footer. **− / percentage / +** in the sidebar controls menu size independently of Minecraft's GUI scale.

![Optimizer on Minecraft 1.21.4](optimizer.png)

## Search · Minecraft 1.21.4

Search matches localized feature names and descriptions across pages. This example finds “ambient” in three settings. No FPS value was replaced for the screenshot.

![Search results for ambient](search.png)

## Compact layout · Minecraft 26.3

At a 720 × 480 window, the independently sized panel and all six Players controls fit. Search/FPS reflow below the page title when the menu canvas is narrower, rather than following Minecraft's GUI scale. Longer pages provide on-screen scroll buttons. The title/pause VelowClient shortcut and × allow menu access without a physical Right Shift key.

This is a compact **Linux CI window**, not a photograph or test of an Android device. Android still requires a Fabric-capable Minecraft Java launcher, the matching Java runtime and graphics backend; 26.3 requires Java 25 and SDL support. Bedrock and iOS are unsupported.

![Compact Players panel on Minecraft 26.3](players-compact.png)

## Independent menu size · Minecraft 1.21.4

The same 100% menu at a 1280 × 720 window, with Minecraft GUI scale **1** and **3**. The production driver also clicks resize/reset and feature controls at both GUI scales and verifies the saved size. Use **− / +** for 60–160% in 10% steps, or click the percentage to restore 100%.

| Minecraft GUI scale 1 | Minecraft GUI scale 3 |
| --- | --- |
| ![Menu at GUI scale 1](ui-gui-1.png) | ![Same menu size at GUI scale 3](ui-gui-3.png) |

## Native 26.3 engine

The native engine shares the generated workspace and ships inside `VelowClient-1.5.jar`. Chunk pacing and block debris are marked **N/A**, because their native hooks are not implemented. Badge discovery is direct; there is no native server relay or independently tested two-client coverage.

![Native Optimizer showing unavailable chunk pacing honestly](optimizer-26.3.png)

## Verified artifact

| Minecraft | Java | JUnit passed | Screenshots | Independent peer clients |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 17 | 48 | 17 | 2 |
| 1.21.1 | 21 | 48 | 17 | 2 |
| 1.21.4 | 21 | 48 | 17 | 2 |
| 26.3 | 25 | 48 | 13 | 0 |

**192 Java tests and 64 required screenshots**, plus supplementary GUI-scale captures. The 25 Python packaging, resource, UI-generation and evidence tests also passed both normally and with assertions disabled. All engines check resizing, persisted size/reset and clicks at GUI scales 1/3. Legacy game jobs retained their ABBA scene, FIFO terrain and two-client gates. Native coverage is UI/world/item/particle smoke testing, not equivalent terrain, debris or multiplayer benchmarking.

Download `VelowClient-1.5.jar` from the [v1.5 release](https://github.com/VelowGaw/VelowClient/releases/tag/v1.5); do not install individual engines or smoke drivers. Existing 1.5 users must download again and replace their old JAR. The verified `release-candidate` artifact is also available on the [CI run](https://github.com/VelowGaw/VelowClient/actions/runs/52571270705) as provenance and may require GitHub sign-in. See [release notes](../RELEASE-1.5.md) for installation and feature limits.

- [Machine-readable release evidence](release-evidence.json)
- [SHA-256 checksum](jar.sha256)
- [All CI jobs and artifacts](https://github.com/VelowGaw/VelowClient/actions/runs/52571270705)

SHA-256: `92647b52b5bdb677931a79781e9a29bf48f2c36e2ddd8365bac3123527e1eecc`

CI uses Linux software rendering. Windows/macOS, physical desktop/laptop GPUs and actual Android launchers still need device validation. These images and frame times are not an FPS-gain promise.
