<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="VelowClient logo"></p>
<h1 align="center">VelowClient 1.3</h1>
<p align="center"><strong>Control how much Minecraft draws in busy worlds.</strong><br>One Fabric JAR · 11 Minecraft Java versions · 1.20.1–1.21.4</p>
<p align="center"><a href="https://github.com/VelowGaw/VelowClient/releases/download/v1.3/VelowClient-1.3.jar"><strong>Download VelowClient-1.3.jar</strong></a> · <a href="docs/RELEASE-1.3.md">What’s new</a> · <a href="docs/TESTING.md">Frame times &amp; tests</a></p>

**Updated 1.3 · Automatic player tags.** [TAB and nametag badges](#player-badges) start on. All optimizations and FPS limits start off. The filename is unchanged. If you already had 1.3, your saved choices carry over, including **Off** for badges.

**Right Shift** opens and closes the panel in a world, on the title screen or while paused. **×** returns to the previous screen. The menu and sidebar animate as you move between pages. English and Indonesian labels follow the game language.

![The Optimizer page with Vanilla selected and every switch off](docs/optimizer.png)

## Terrain and crowds

| Control | How it works |
| --- | --- |
| Chunk pacing | Spreads rebuilds and uploads across frames, prioritizing the camera section and urgent edits. Distant terrain can appear later. Uses the built-in renderer. |
| Crowd detail | At eight other players within 48 blocks, skips outer clothing layers and shadows beyond 4–6 blocks. Restores detail below five players. |
| Hide distant gear | In crowds, skips armor, held items and extra layers beyond 10–14 blocks. Bodies and names stay visible. Excluded from profiles; avoid in PvP. |
| Embedded arrows & stingers | Draws at most two per type on Standard or one on Lean and Minimal. Flying arrows keep their normal path. |

Crowd detail and gear hiding preserve nearby players, your target, and sneaking or outlined players.

In [Linux software-rendering tests](docs/TESTING.md), the median frame time reduction across 11 versions was **6.47% for terrain rebuilds** and **6.02% for a 48-player crowd**. Slow frames (p95) improved on 10 versions for terrain and seven for crowds.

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

**Monitor** charts 30 FPS samples and counts skipped particles, renders, sounds, deferred terrain work and simplified player renders during active play.

</details>

## Player badges

**Players → VelowClient badges** controls both display and sharing. Turn it off to hide logos immediately on your screen and stop sharing. Changing profiles preserves this setting.

- **Ordinary servers:** two players using the updated 1.3 JAR with badges enabled can recognize each other within tracking range. If the first signal arrives during loading, the logo may appear on the next refresh, about 20 seconds later. It can stay in TAB for about 50 seconds after the last signal.
- **Servers with the Fabric relay:** the relay shares participants’ UUIDs for the session. It also supports distant TAB entries and the original 1.3 clients with badges enabled.

**TAB logo** sits on the same line as the player’s name, either **Left** or **Right**. **Nametag logo** controls the side independently above the character. Both start on the right. Positions are saved locally and only affect your view.

| Nametag left · TAB right | Nametag right · TAB left |
| :---: | :---: |
| ![Logo before the overhead name and after the TAB name](docs/nametag-left.png) | ![Logo after the overhead name and before the TAB name](docs/tab-left.png) |

[Players panel](docs/players.png) · [Default positions](docs/badges.png)

Without the relay, clients send a short pattern in the spare bit of Minecraft’s skin-layer settings. The seven visible layers stay unchanged. Servers and nearby clients can observe the marker. Some servers filter or reject it, and other mods may use the same bit. A logo cannot verify identity. VelowClient contacts no external badge service and clears the list on disconnect.

## Compatibility

**One download across versions.** Fabric Loader **0.20.1+** selects the matching code inside the JAR. Fabric API still needs to match Minecraft.

| Java runtime | Minecraft Java versions |
| --- | --- |
| 17 | 1.20.1 · 1.20.2 · 1.20.3 · 1.20.4 |
| 21 | 1.20.5 · 1.20.6 · 1.21 · 1.21.1 · 1.21.2 · 1.21.3 · 1.21.4 |

**PC & laptop** · Minecraft Java with Fabric. **Android** · A Fabric-capable Java launcher with a mapped menu key. The Mobile profile lowers the gameplay cap to 45 FPS, menus to 30 and background rendering to 10. Bedrock is unsupported.

Tested on Linux with software rendering. Physical desktop and laptop GPUs, Windows, macOS and Android remain unverified.

Independent implementation inspired by Astralite’s performance features and [OneClient’s interface](https://www.polyfrost.org/projects/oneclient). [Outfit Medium](src/main/resources/assets/velowclient/font/ofl.txt) uses the SIL Open Font License 1.1.
