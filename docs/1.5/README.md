# VelowClient 1.5 · In-game workspace

Unedited captures from [successful production CI run 52552834184](https://github.com/VelowGaw/VelowClient/actions/runs/52552834184), testing code commit `52b4679adcf7723909ce2a73cb713bc01348f679`. All four Minecraft versions launched the same universal JAR with only their matching engine selected.

## Optimizer · Minecraft 1.21.4

Plus Jakarta Sans 400/600, Geist Mono 500 counters, charcoal Slate palette, 1px dividers, category headings, live version/profile status, numbered feature cards and OFF/ON badges. The search field sits left of the real FPS counter; Reset Defaults is in the footer.

![Optimizer on Minecraft 1.21.4](optimizer.png)

## Search · Minecraft 1.21.4

Search matches localized feature names and descriptions across pages. This example finds “ambient” in three settings. No FPS value was replaced for the screenshot.

![Search results for ambient](search.png)

## Compact layout · Minecraft 26.3

At a 720 × 480 window, the sidebar stays within its divider, search/FPS move below the page title, and all six Players controls fit. Longer pages provide on-screen scroll buttons. The title/pause VelowClient shortcut and × allow menu access without a physical Right Shift key.

This is a compact **Linux CI window**, not a photograph or test of an Android device. Android still requires a Fabric-capable Minecraft Java launcher, the matching Java runtime and graphics backend; 26.3 requires Java 25 and SDL support. Bedrock and iOS are unsupported.

![Compact Players panel on Minecraft 26.3](players-compact.png)

## Native 26.3 engine

The native engine shares the generated workspace and ships inside `VelowClient-1.5.jar`. Chunk pacing and block debris are marked **N/A**, because their native hooks are not implemented. Badge discovery is direct; there is no native server relay or independently tested two-client coverage.

![Native Optimizer showing unavailable chunk pacing honestly](optimizer-26.3.png)

## Verified artifact

| Minecraft | Java | JUnit passed | Screenshots | Independent peer clients |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 17 | 38 | 17 | 2 |
| 1.21.1 | 21 | 38 | 17 | 2 |
| 1.21.4 | 21 | 38 | 17 | 2 |
| 26.3 | 25 | 38 | 13 | 0 |

**152 Java tests and 64 screenshots.** The 24 Python packaging, resource, UI-generation and evidence tests also passed both normally and with assertions disabled. Legacy game jobs retained their ABBA scene, FIFO terrain and two-client gates. Native coverage is UI/world/item/particle smoke testing, not equivalent terrain, debris or multiplayer benchmarking.

Download `VelowClient-1.5.jar` from the [v1.5 release](https://github.com/VelowGaw/VelowClient/releases/tag/v1.5); do not install individual engines or smoke drivers. The [original verified CI candidate](https://github.com/VelowGaw/VelowClient/actions/runs/52552834184/artifacts/18158197809) is retained as provenance and may require GitHub sign-in. See [release notes](../RELEASE-1.5.md) for installation and feature limits.

- [Machine-readable release evidence](release-evidence.json)
- [SHA-256 checksum](jar.sha256)
- [All CI jobs and artifacts](https://github.com/VelowGaw/VelowClient/actions/runs/52552834184)

SHA-256: `82c83eec4425c0f0186edc88bfbd47491eb110bef3a82baf8645b01c6ee3bd3c`

CI uses Linux software rendering. Windows/macOS, physical desktop/laptop GPUs and actual Android launchers still need device validation. These images and frame times are not an FPS-gain promise.
