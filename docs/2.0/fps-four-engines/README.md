# FPS recorder evidence: historical four engines and corrected follow-up

The [corrected follow-up](followup-3336fcf/README.md) archives original 1.21.11/native FPS settings and 60-second exports from successful five-engine run 53305372654. Its automated candidate passed; separate long diagnostics were skipped. Historical files below are preserved unchanged.

Source feature head: `d7836280ec399de5e3ab4ad3ec2e96979404896b`. Historical tested merge: e30c85700c7f9d1f3de4ce1d8189849e7cb7f1a6. Production run: [53300862474](https://github.com/VelowGaw/VelowClient/actions/runs/53300862474). This isolated archive records the four passed game jobs from that run. The 1.21.11 job failed before FPS settings/Monitor verification with `AssertionError: HUD settings not tested` at `HudCheck.java:474`, called by `SmokeClient.java:166`; its missing evidence is not replaced by another engine. The full candidate is not approved.

The unchanged universal artifact 18466547748 contains `VelowClient-2.0.jar`, 1,818,029 bytes, independently recomputed SHA-256 `9a94c28a9303e784b8075f642deccd3b64f75b8ca5bfbfc5ab952aae3816a848`. Every archived game checksum and schema 2 runtime hash matches. Original PNG/export bytes are preserved. Full file hashes, source artifact IDs and independently recomputed statistics are in [audit.json](audit.json).

| Engine | Original artifact | Frames | Recorded seconds | Weighted average FPS | Instantaneous minimum | Instantaneous peak | 1% low |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1.20.1 / Java 17 | 18467526701 | 6736 | 60.004030251 | 112.259 | 58.093 | 126.898 | 80.005 |
| 1.21.1 / Java 21 | 18466867739 | 7027 | 60.000770692 | 117.115 | 73.569 | 140.876 | 89.283 |
| 1.21.4 / Java 21 | 18466304691 | 1795 | 60.032058096 | 29.901 | 26.125 | 33.332 | 27.665 |
| 26.3 / Java 25 | 18467044271 | 1801 | 60.032318913 | 30.001 | 24.747 | 35.127 | 26.567 |

These are recorder verification samples, not an optimization comparison or physical-device FPS results. Each records active gameplay callback intervals, FPS Boost selected, VSync on and limit 120. The older engines use 720×480 and native 26.3 uses 1280×720. They ran on separate CI runners; CPU identities differ. All four recorded Mesa llvmpipe (LLVM 20.1.2, 256 bits), GL 4.5 Core / Mesa 25.2.8-0ubuntu0.24.04.5, four JVM-visible processors and a 2,147,483,648-byte JVM heap. OS-reported MemTotal is a separate ~16.76 GB field. The loaded-mod map includes Fabric, Velow and the isolated test driver, without Sodium, Lithium or Iris. Do not attach a hardware FPS claim to these values.

Arithmetic was independently recomputed from the original raw intervals: weighted average = N×10⁹/Σinterval; minimum/peak = 10⁹/max/min interval; 1% low = k×10⁹/Σslowest(k), k=ceil(N/100). Frame/elapsed counts, first crossing of 60 seconds, median and p50/p95/p99 also match within the export's 0.001 precision.

## Original screenshots

Each FPS settings page is 1920×1080. Monitor/HUD are 720×480 for the three older engines and 1280×720 for native 26.3.

| Engine | FPS settings | Monitor | All-panel HUD | Focused HUD layout |
| --- | --- | --- | --- | --- |
| 1.20.1 | [PNG](1.20.1/fps-settings.png) | [PNG](1.20.1/monitor-ready.png) | [PNG](1.20.1/hud.png) | [PNG](1.20.1/hud-layout.png) |
| 1.21.1 | [PNG](1.21.1/fps-settings.png) | [PNG](1.21.1/monitor-ready.png) | [PNG](1.21.1/hud.png) | [PNG](1.21.1/hud-layout.png) |
| 1.21.4 | [PNG](1.21.4/fps-settings.png) | [PNG](1.21.4/monitor-ready.png) | [PNG](1.21.4/hud.png) | [PNG](1.21.4/hud-layout.png) |
| 26.3 | [PNG](26.3/fps-settings.png) | [PNG](26.3/monitor-ready.png) | [PNG](26.3/hud.png) | [PNG](26.3/hud-layout.png) |

Initial visual review of 1.21.4: the settings controls are clear and unclipped; Monitor statistics and Save FPS record fit, with small lower text at 720×480. The all-panel HUD has overlapping labels, including expanded FPS/resource-pack/module text and left coordinate/direction/speed panels. Visual review of the other originals continues; a passed job is not a blanket readability approval.

The source fixture deliberately enables every HUD feature at `HudCheck.gameplay` world tick 17 after the earlier focused capture and retains prior custom placements/scales. Production begins with no opt-in HUD feature enabled. `HudOverlay` measures each panel and bounds it to the screen but does not resolve collisions between panels; `Modules.resetPositions` uses fixed normalized rows rather than the measured heights. Thus this all-panel narrow-window screenshot is not a fresh-default layout, and users enabling many panels or retaining crowded placements can still encounter collisions. The source supports improving fixture placement and editor/default arrangement; it does not establish an FPS sampling failure.

The historical native 26.3/fps-settings.png captured stale/default state: independent decoding found zero exact 0x18d25a custom-color pixels. Its dimensions did not establish repaint. The original remains here with its original hash; use the labelled [follow-up original](followup-3336fcf/26.3/fps-settings.png) for the corrected painted setting state.
