<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="VelowClient logo"></p>
<h1 align="center">VelowClient</h1>
<p align="center"><strong>Control how much Minecraft draws in busy worlds.</strong><br>Minecraft Java 1.20.1–1.21.4 · Fabric</p>
<p align="center"><a href="https://github.com/VelowGaw/VelowClient/releases/latest"><strong>Download</strong></a> · <a href="docs/RELEASE-0.3.0.md">What’s new</a> · <a href="docs/TESTING.md">Frame times &amp; tests</a></p>

**Every optimization starts off.** Pick a profile or tune individual effects. Updates preserve saved choices and leave new options off.

**Right Shift** opens and closes the panel in a world, on the title screen or while paused. **×** returns to the previous screen. The menu and sidebar animate as you move between pages.

![The Optimizer page with Vanilla selected and every switch off](docs/optimizer.png)

## Terrain and crowds

| Control | How it works |
| --- | --- |
| Chunk pacing | Spreads section rebuilds and mesh uploads over multiple frames. Terrain can appear later. Uses Minecraft’s built-in renderer. |
| Crowd detail | With eight players within 48 blocks, skips outer clothing layers and shadows beyond 4–6 blocks. Restores detail below five players. |
| Hide distant gear | Skips armor, held items and extra layers in crowds. Player bodies and names stay visible. Excluded from presets; avoid in PvP. |

Both crowd controls preserve detail for nearby players, your target, and sneaking or outlined players.

## Optimizer

These filters reduce repeated visuals and sounds. Entities keep their position, movement and interactions.

| Control | How it works |
| --- | --- |
| Items & XP | Draws one representative of matching resting drops or orbs in a small area. Keeps named items visible. |
| Minecarts & TNT | Groups overlapping stationary carts and TNT with matching fuse times. Occupied carts stay separate. |
| Armor stands | Groups overlapping empty stands of the same size and arm style. Preserves equipped stands. |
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
| Dropped items & XP | Stops drawing ordinary drops and orbs beyond 16 / 12 / 9 blocks. Named and outlined drops remain visible. |
| Rain & snow | Limits precipitation to a radius of 7 / 5 / 3 blocks or the smaller vanilla radius. |
| Entity shadows | Skips ground shadows beyond 12 / 8 / 5 blocks. |
| Skip clouds | Omits the cloud layer and leaves the saved video setting intact. |
| Sign text | Skips lettering beyond 24 / 18 / 12 blocks. Glowing text and sign models remain visible. |
| Spawner previews | Skips the spinning miniature mob inside the cage. Spawning is unchanged. |
| Decoration distance | Limits paintings, item frames and empty stands to 48 / 36 / 24 blocks. |

</details>

<details>
<summary><strong>Frame rate, profiles and Monitor</strong></summary>

**Base detail** sets the highest quality for enabled filters. **Adaptive target** lowers detail after three slow samples and restores it after eight good ones. A target is a goal; a limit is a ceiling.

| Profile | Base detail | Target | Gameplay / menu / background caps |
| --- | --- | ---: | --- |
| **Vanilla** · default | Standard | Off | Off / Off / Off |
| Balanced | Standard | 60 | Off / 45 / 15 |
| Boost | Lean | 90 | Off / 60 / 20 |
| Battery Saver | Minimal | 30 | 30 / 30 / 10 |
| Mobile | Lean | 45 | 45 / 30 / 10 |

**Gameplay** includes chat and inventory. **Menu** covers the title and pause screens. **Background** applies when the window loses focus. The lowest applicable cap wins.

**Monitor** charts 30 FPS samples and counts skipped particles, renders, sounds, deferred terrain work and simplified player renders during active play.

</details>

## Player badges

![VelowClient logo beside a TAB entry and an in-world player name in the test world](docs/badges.png)

**Players → VelowClient badges** adds the logo to visible nametags and TAB names when both players opt in. The Players page shows whether the server supports the included Fabric relay. All performance controls work without it.

The relay shares UUIDs among participants in the current server session. It keeps no roster on disk and contacts no external service. The logo indicates participation in the protocol. Profiles never change badge consent.

## Compatibility

Fabric Loader **0.20.1+** and Fabric API · Java 17 for 1.20.1–1.20.4 · Java 21 for 1.20.5–1.21.4.

Tested on Linux with software rendering. Physical desktop and laptop GPUs, Windows, macOS and Android remain unverified. Android requires a Fabric-capable Java launcher with a Right Shift control. Bedrock is unsupported.

Independent implementation inspired by Astralite’s performance features and [OneClient’s interface](https://www.polyfrost.org/projects/oneclient). [Outfit Medium](src/main/resources/assets/velowclient/font/ofl.txt) uses the SIL Open Font License 1.1.
