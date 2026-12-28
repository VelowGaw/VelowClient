# VelowClient

Client-side performance mod for **Minecraft Java 1.20.1–1.21.4**. Fabric only.

VelowClient reduces repeated rendering in crowded scenes and adjusts visual detail when frame rates drop. World simulation, item pickup, and server behavior stay unchanged.

**Right Shift** opens and closes the panel in-game, on the title screen, or while paused. The **×** button also closes it.

[Download VelowClient](https://github.com/VelowGaw/VelowClient/releases/latest) · [Performance tests](docs/TESTING.md)

![VelowClient Optimizer panel in Minecraft Java](docs/optimizer.png)

## Features

- **Optimizer** groups overlapping drops, XP orbs, minecarts, TNT, empty armor stands, and matching projectiles. It also filters repeated environmental sounds.
- **Adaptive rendering** limits distant particles, shadows, weather, sign text, and decorations. Each filter can be switched off independently.
- **Frame controls** set separate limits for gameplay, menus, and background use. The monitor shows recent FPS and counts skipped effects.
- **Profiles:** Balanced, Boost, Battery Saver, Mobile, and Vanilla. Vanilla disables all VelowClient filters and frame limits.

## Compatibility

Fabric Loader **0.20.1+** and Fabric API. Java 17 for Minecraft 1.20.1–1.20.4, Java 21 for 1.20.5–1.21.4.

| Platform | Test coverage |
| --- | --- |
| Desktop & laptop | Linux client tests with software rendering. Physical GPUs, Windows, and macOS remain unverified. |
| Android | Requires a Fabric-capable Java launcher with a Right Shift control. The Mobile profile caps gameplay at 45 FPS, menus at 30, and background use at 10. Physical devices remain unverified. |

Minecraft Bedrock is unsupported.

## Credits

Independent implementation inspired by Astralite’s performance features and [OneClient’s interface](https://www.polyfrost.org/projects/oneclient). [Outfit Medium](src/main/resources/assets/velowclient/font/ofl.txt) is licensed under the SIL Open Font License 1.1.
