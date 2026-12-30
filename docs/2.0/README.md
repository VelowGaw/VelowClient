# VelowClient 2.0 — development evidence

**Not released. Do not interpret a successful compile or production smoke as feature parity or a physical-device FPS result.**

- Target matrix: **1.20.1 / 1.21.1 / 1.21.4 / 1.21.11 / 26.3** in one Fabric JAR.
- Branding: existing Velow ribbon, IBM Plex Sans, Geist Mono and eight Velow palettes. The supplied image informs the menu composition, not copied artwork.
- Build: GitHub Actions only. The isolated driver must run the actual universal JAR, never development classes.
- Source inventory: [local JAR audit](fastclient-inventory.json). [Feature parity](feature-parity.json) distinguishes implementation from verification.
- Release blockers: unfinished FastClient modules/settings; terrain/debris/relay gaps on newer engines; independent badge discovery coverage on newer engines; physical Android and desktop/laptop measurements.

## Captures and verified scope so far

The current `home.png`, `modules.png`, `hud-editor.png` and `hud.png` are unedited captures from [run 52644423635](https://github.com/VelowGaw/VelowClient/actions/runs/52644423635), commit `70b99b59e8a9aeb3de4134fe87c8e09c4df34e59`. Its **26.3 production job passed** UI search/reset/resize, module defaults/profile isolation, HUD editor, item coalescing and particle checks. The overall run failed on the other engines; these pictures are not five-engine approval. Later input/performance fixes require another full run.

The main menu comparison now pins **1.6**. Earlier 1.5-to-2.0 measurements are not treated as the new update's improvement.

FastClient's supplied JAR discovers users using its own external active-user manifest and ping service. Pointing VelowClient at that service would send usernames to another service and label FastClient users as Velow users. Velow currently keeps session-scoped UUID discovery/relay and makes no such external requests. A Velow-owned service needs a separately approved endpoint and privacy contract.

## Hardware check needed before release

On both an Android Java launcher and a physical PC/laptop:

1. Record device, OS, Java/launcher, renderer/GPU, game version, resolution and installed mods.
2. Use the **same JAR checksum, world, route, HUD, video settings and uncapped/VSync-off state** for both runs. Warm up chunks first.
3. Compare optimizer **off → on → on → off**. Keep each measured phase at least 60 seconds; repeat with HUD off/on. Do not compare different resolutions or FPS caps.
4. Export raw frame intervals, median FPS, p50/p95/p99 frame times and peak memory. Keep long gameplay stalls; exclude loading/menus explicitly, not by dropping large intervals.
5. Exercise title/pause/touch menu, HUD drag/resize/save, sprint/sneak, reconnect, TAB/nametag sides and badge opt-out in each of the five versions. Report crashes and renderer/mod combinations.

Linux software-rendering CI cannot supply these physical-device observations. No FPS multiplier or zero-crash guarantee is claimed.

Before any public tag/release, run `python3 tools/release_readiness.py`. It rejects an incomplete parity inventory, missing independent peers/scenes, missing physical-device versions, different JAR checksums, missing raw intervals and reported regressions. It cannot certify the accuracy of submitted measurements; manual review remains required. A `release-candidate` build artifact is automated test output, **not release permission**.
