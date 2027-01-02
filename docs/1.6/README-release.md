<!-- Archived 1.6 repository README; relative links refer to the repository root at v1.6. -->
<p align="center"><img src="../../src/main/resources/assets/velowclient/icon.png" width="76" alt="VelowClient logo"></p>
<h1 align="center">VelowClient 1.6</h1>
<p align="center"><strong>Opt-in rendering controls, streamlined menus and frame-time diagnostics.</strong><br>One Fabric JAR · Minecraft Java 1.20.1 / 1.21.1 / 1.21.4 / 26.3<br>Desktop &amp; laptop · Compatible Android Java launchers</p>
<p align="center"><a href="https://github.com/VelowGaw/VelowClient/releases/download/v1.6/VelowClient-1.6.jar"><strong>Download VelowClient-1.6.jar</strong></a> · <a href="docs/RELEASE-1.6.md">Release notes</a> · <a href="CHANGELOG.md">Changelog</a> · <a href="README.id.md">Bahasa Indonesia</a></p>

**VelowClient is a client-side Fabric mod for Minecraft Java Edition.** Choose which rendering filters and FPS limits to enable, customize the menu, inspect recent frame times and optionally share player badges. It runs inside a compatible Minecraft Java instance; it is not a standalone launcher, APK or Bedrock add-on.

**New in 1.6 · Less menu work, clearer diagnostics.** Legacy menu batching, bounded text/layout caches and simple rectangular surfaces reduce repeated drawing work. Decorative VFX are removed; eight themes, independent UI size and optional lightweight animations remain. Monitor now exposes gameplay **frame-time p50/p95**, including real long stalls instead of dropping them. All four versions still share one JAR.

**No universal FPS-gain claim:** the reported vivo Y21 frame drops are not verified fixed. Menu comparisons use the published 1.5 JAR and the candidate on the same Linux software-rendering runner, not a physical phone. Adaptive targets never become hidden FPS caps. [Method and limitations](docs/PERFORMANCE-1.6.md).

**Right Shift** opens and closes the panel in a world, on the title screen or while paused. On phones, **tap VelowClient** on the title or pause screen; no physical keyboard is required to open, configure or close the menu. **×** returns to the previous screen. Long pages support the mouse wheel and on-screen scroll buttons. English and Indonesian labels follow the game language. Search uses the launcher's text-input/keyboard facility.

![VelowClient 1.6 Optimizer on Minecraft 1.21.4, captured from the tested production JAR](docs/1.6/optimizer.png)

[1.6 in-game gallery and evidence](docs/1.6/README.md) · [Archived 1.5 gallery](docs/1.5/README.md). Images are unedited production captures. Their live FPS counters are not physical-device benchmarks or promised performance.

> **Verified production build:** [CI run 52593967097](https://github.com/VelowGaw/VelowClient/actions/runs/52593967097) passed all four engines and the candidate gate: **248 Java tests, 32 Python tests (normal and `-O`), 64 required screenshots plus GUI-scale captures**. [Exact evidence, checksum and menu results](docs/1.6/README.md#tested-artifact-and-menu-comparison). Physical Android results remain unverified.

## Features at a glance

| Area | What you control |
| --- | --- |
| Rendering | Optional particle, entity, terrain and sound filters, where supported by the Minecraft version. |
| Frame rate | Separate gameplay, menu and background FPS limits, with Vanilla, Balanced, Boost, Battery Saver and Mobile profiles. Adaptive targets adjust enabled visual work; they are not FPS caps. |
| Menu | Eight themes, independent UI size from 60–160%, optional lightweight animations and English/Indonesian labels. |
| Monitor | Recent FPS, gameplay p50/p95 frame times and rendering counters; not a full-session benchmark. |
| Player badges | Optional logos in TAB and above player names, with one switch for display and sharing. |

**First-launch defaults:** rendering optimizations and FPS limits are **off**; [player badges](#player-badges) are **on**. Saved choices carry over when upgrading, including **Off** for badges. **26.3 has feature limits**; see [Compatibility](#compatibility) before choosing a game version.

## Install

1. Install Fabric Loader **0.20.1+** for **1.20.1, 1.21.1, 1.21.4 or 26.3** with the Java runtime listed below.
2. Download **`VelowClient-1.6.jar`** from [GitHub Releases](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6) and put it alongside the matching **Fabric API** in your instance's `mods` folder. Remove previous VelowClient JARs. Never install engine or test-driver artifacts separately. Development builds must pass the `release-candidate` gate; a preliminary `universal` artifact alone is not release approval.
3. Launch Fabric, press **Right Shift** or tap **VelowClient** on the title/pause screen. Choose a profile or enable individual controls; choices are saved locally. **Reset Defaults** restores Vanilla performance settings and the Slate appearance, but preserves badge sharing and logo positions.

## Terrain and crowds

| Control | How it works |
| --- | --- |
| Chunk pacing | Spreads rebuilds and uploads across frames, prioritizing the camera section and urgent edits. Distant terrain can appear later. Uses the built-in renderer. |
| Crowd detail | At eight other players within 48 blocks, skips outer clothing layers and shadows beyond 4–6 blocks. Restores detail below five players. |
| Hide distant gear | In crowds, skips armor, held items and extra layers beyond 10–14 blocks. Bodies and names stay visible. Excluded from profiles; avoid in PvP. |
| Embedded arrows & stingers | Draws at most two per type on Standard or one on Lean and Minimal. Flying arrows keep their normal path. |

Crowd detail and gear hiding preserve nearby players, your target, and sneaking or outlined players.

[Automated tests](docs/TESTING.md) compare five workloads with each control off and on, and verify ordered terrain uploads and eight chunk crossings. Results use Linux software rendering, not physical-GPU or Android measurements. There is no universal FPS-gain promise.

## Optimizer

These filters reduce repeated visuals and sounds. Entities keep their position, movement and interactions.

| Control | How it works |
| --- | --- |
| Items & XP | Groups matching resting drops and same-size XP orbs in a small area. Keeps named items visible. |
| Minecarts & TNT | Groups overlapping stationary carts and TNT with matching fuse times. Occupied carts stay separate. |
| Armor stands | Groups overlapping empty stands with similar facing, size and arm style. Preserves equipped stands. |
| Arrows & wind charges | Groups distant projectiles that share a position and travel in the same direction at similar speeds. |
| Sound | Plays a repeated block, weather or ambient sound once per block per tick. |

<details>
<summary><strong>Rendering and world controls</strong></summary>

Ranges below follow **Standard / Lean / Minimal** detail. Only enabled filters use them.

| Control | How it works |
| --- | --- |
| Ambient particles | Limits smoke, spores and similar particles to 24 / 18 / 12 blocks and 96 / 56 / 32 per tick. |
| Behind-camera particles | Skips distant ambient effects behind the camera, keeping the nearest eight blocks. |
| Explosion flashes | Allows 6 / 4 / 2 distant flashes per tick. Keeps all flashes within eight blocks. |
| Block debris | Keeps all breaks within six blocks, then allows 3 / 2 / 1 bursts per tick up to 24 / 18 / 12 blocks. |
| Dropped items & XP | Stops drawing ordinary drops and orbs beyond 16 / 12 / 9 blocks. Named and outlined drops remain visible. |
| Rain & snow | Limits precipitation to a radius of 7 / 5 / 3 blocks or the smaller vanilla radius. |
| Entity shadows | Skips ground shadows beyond 12 / 8 / 5 blocks. |
| Skip clouds | Omits the cloud layer and leaves the saved video setting intact. |
| Sign text | Skips lettering beyond 24 / 18 / 12 blocks. Glowing text and sign models remain visible. |
| Spawner previews | Skips the spinning miniature mob inside the cage. Spawning is unchanged. |
| Block details | Skips lectern books, enchanting books and campfire food beyond 24 / 18 / 12 blocks. The blocks remain visible. |
| Decoration distance | Limits paintings, item frames and empty stands to 48 / 36 / 24 blocks. |

</details>

<details>
<summary><strong>Frame rate, profiles and Monitor</strong></summary>

**Base detail** sets the highest quality for enabled filters. **Adaptive target** temporarily reduces particle and terrain work after three slow frames out of eight. It lowers overall detail after three slow FPS samples and restores it after eight good ones.

| Profile | Base detail | Target | Gameplay / menu / background caps |
| --- | --- | ---: | --- |
| **Vanilla** · default | Standard | Off | Off / Off / Off |
| Balanced | Standard | 60 | Off / 45 / 15 |
| Boost | Lean | 90 | Off / 60 / 15 |
| Battery Saver | Minimal | 30 | 30 / 30 / 10 |
| Mobile | Lean | 45 | 45 / 30 / 10 |

**Gameplay** includes chat and inventory. **Menu** covers the title and pause screens. **Background** applies when the window loses focus. The lowest applicable cap wins. A target guides detail adjustments; it never caps FPS.

**Monitor** charts 30 FPS samples and counts skipped particles, renders, sounds, deferred terrain work and simplified player renders during active play. Gameplay **p50/p95 frame times** use the latest 120 intervals, even with adaptation off, and retain the last partial sample when you open the panel. Menus/loading/paused/background states break the interval sequence; real active-gameplay stalls above 500 ms stay in the statistics. Empty data appears as `--`. This recent window is not a full-session benchmark, and p95 is not the slowest frame: isolated hitches can leave it unchanged. Use an external raw-interval recorder for rare-drop comparisons.

</details>

## Appearance

Choose **Slate, Ocean, Sage, Iris, Clay, Mist, Rose or Graphite**. Appearance never changes optimization profiles, FPS limits or badge sharing.

**Independent UI size:** use **− / percentage / +** above the sidebar status to resize the whole menu from **60% to 160%**, in 10% steps. Click/tap the percentage to restore **100%**. The default is smaller than the original 1.5 panel. Size is saved in `config/velowclient-ui.properties` as `UI_SCALE`. Resizing this menu never changes Minecraft's GUI scale or the inventory/HUD size; changing the game's GUI scale does not resize this menu. Very small windows fit the panel automatically so the resize controls stay reachable. Performance profiles preserve the size; **Reset Defaults** restores 100%.

**Menu animations** toggles lightweight opening, closing and page transitions. Decorative menu VFX and the old Off/Soft/Atmosphere control are removed. Existing `REDUCED_MOTION` is respected; obsolete `EFFECTS` values are ignored without losing your theme or UI size. Compact pages scroll, with hitboxes updated immediately and input restricted to visible controls. English and Indonesian labels follow the game language.

[Appearance and all eight themes](docs/1.6/README.md#appearance) · [Appearance preview](docs/1.6/theme-slate.png) · [Compact Players panel](docs/1.6/players-compact.png)

## Player badges

**Players → VelowClient badges** controls both display and sharing. Turn it off to hide logos immediately on your screen and stop sharing. Changing profiles preserves this setting.

- **Ordinary servers:** players using 1.6, 1.5, 1.4 or the automatic-tags update of 1.3 with badges enabled can recognize each other within tracking range. If the first signal arrives during loading, the logo may appear on the next refresh, about 20 seconds later. It can stay in TAB for about 50 seconds after the last signal.
- **Servers with the Fabric relay:** the relay shares participants’ UUIDs for the session. It also supports distant TAB entries and the original 1.3 clients with badges enabled.

**TAB logo** sits on the same line as the player’s name, either **Left** or **Right**. **Nametag logo** controls the side independently above the character. Both start on the right. Positions are saved locally and only affect your view.

| Nametag left · TAB right | Nametag right · TAB left |
| :---: | :---: |
| ![Logo before the overhead name and after the TAB name in 1.6](docs/1.6/nametag-left.png) | ![Logo after the overhead name and before the TAB name in 1.6](docs/1.6/tab-left.png) |

[Players panel](docs/1.6/players.png) · [Default positions](docs/1.6/badges.png)

Without the relay, clients send a short pattern in the spare bit of Minecraft’s skin-layer settings. The seven visible layers stay unchanged. Servers and nearby clients can observe the marker. Some servers filter or reject it, and other mods may use the same bit. A logo cannot verify identity. VelowClient contacts no external badge service and clears the list on disconnect.

## Compatibility

**One download across versions.** Fabric Loader **0.20.1+** selects the matching code inside the JAR. Fabric API still needs to match Minecraft.

| Java runtime | Minecraft Java versions |
| --- | --- |
| 17 | 1.20.1 |
| 21 | 1.21.1 · 1.21.4 |
| 25 | 26.3 |

**26.3 feature limits:** native rendering, item coalescing, particles, player detail, frame limits and UI are included. **Chunk pacing and block debris are marked N/A and cannot be toggled** on that version. It uses direct badge discovery, not the optional server relay. Its production smoke and menu benchmark do not establish independent multiplayer or legacy terrain/debris coverage. Spawner filtering on 26.3 hides the extracted block-entity render, not just a separately intercepted miniature. See [release notes](docs/RELEASE-1.6.md).

**Need another version?** [VelowClient 1.3](https://github.com/VelowGaw/VelowClient/releases/tag/v1.3) remains available for its 11 original targets.

**PC & laptop** · Minecraft Java with Fabric. **Android** · A Fabric-capable Java launcher with the matching Java runtime and renderer; 26.3 specifically requires launcher support for its Java-25/SDL client. This is not a standalone APK. The Mobile profile caps gameplay at 45 FPS, menus at 30 and background rendering at 10. Bedrock and iOS are unsupported.

Tested on Linux with software rendering. Physical desktop and laptop GPUs, Windows, macOS and Android remain unverified.

Independent implementation inspired by Astralite’s performance features and [OneClient’s interface](https://www.polyfrost.org/projects/oneclient). [IBM Plex Sans](src/main/resources/assets/velowclient/font/plex-ofl.txt), [Geist Mono](src/main/resources/assets/velowclient/font/geist-ofl.txt), retained [Plus Jakarta Sans](src/main/resources/assets/velowclient/font/jakarta-ofl.txt) and [Outfit](src/main/resources/assets/velowclient/font/ofl.txt) use SIL OFL 1.1. The ribbon logo is original vector artwork.
