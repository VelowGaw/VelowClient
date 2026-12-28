## VelowClient 1.3 · Automatic player tags

**[Download VelowClient-1.3.jar](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/VelowClient-1.3.jar)** · Minecraft Java 1.20.1–1.21.4 · Fabric Loader 0.20.1+ · Fabric API

**Same version, updated JAR.** This file replaces the original 1.3 download. Its SHA-256 starts with `5cfa0eedbfbf`. On first launch, only player tags are on. Optimizations and FPS limits start off. A saved **Off** setting for tags stays off.

### TAB and nametags

- **No server plugin required for nearby players.** Both players need the updated 1.3 JAR and tags enabled. Once they come within tracking range, the clients can recognize each other through Minecraft’s skin-layer data. Discovery refreshes about every 20 seconds. A logo can remain in TAB for about 50 seconds after the last signal.
- **Choose each side separately.** The TAB logo stays on the same line as the name. Place it and the overhead logo on the left or right in the [Players panel](https://github.com/VelowGaw/VelowClient/blob/main/docs/players.png). Both default to the right.
- **One switch for display and sharing.** Turn off **Players → VelowClient badges** to hide tags locally and stop sharing. Profiles preserve your choices. The optional Fabric relay also supports distant TAB entries.

Servers and nearby clients can see the marker. Some servers filter or reject it. Other mods can use the same bit, so a logo cannot verify identity. No external badge service is involved.

### Performance and compatibility

**Right Shift** opens the animated panel. Tune chunk pacing, crowd detail, rendering filters and separate FPS limits for gameplay, menus and background use. **×** returns to the previous screen.

One JAR covers PCs, laptops and Fabric-capable Android Java launchers. Java 17 covers 1.20.1–1.20.4 and Java 21 covers 1.20.5–1.21.4. Fabric API follows the game version.

**[All 11 versions passed](https://github.com/VelowGaw/VelowClient/actions/runs/52400064964).** Two Minecraft clients recognized each other on a local integrated server with the relay disabled. Tests used Linux software rendering. Public server networks, physical GPUs and Android launchers remain unverified.

[Frame times and test coverage](https://github.com/VelowGaw/VelowClient/blob/main/docs/TESTING.md) · [Measurements (CSV)](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/scene.csv) · [SHA-256 checksums](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/SHA256SUMS.txt)
