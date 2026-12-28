## VelowClient 1.3 · One JAR for 11 Minecraft versions

**[Download VelowClient-1.3.jar](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/VelowClient-1.3.jar)** · Minecraft Java 1.20.1–1.21.4 · Fabric Loader 0.20.1+ · Fabric API

Switching between Minecraft 1.20.1 and 1.21.4? Keep the same VelowClient file. Fabric selects the matching code automatically. Fabric API still follows the game version. Java 17 covers 1.20.1–1.20.4; Java 21 covers 1.20.5–1.21.4.

**Platforms:** PC and laptop with Minecraft Java, plus Android launchers that support Java, Fabric and a mapped menu key. The Mobile profile keeps separate caps for play, menus and background rendering.

### What changed since 0.2.0

- **Vanilla by default.** All optimizations, FPS limits and badges start off. Updates keep your saved choices and leave new options off.
- **Chunk pacing** spreads terrain rebuilds and uploads across frames with the built-in renderer. Distant terrain can appear later.
- **Crowd detail** skips distant clothing layers and shadows around eight or more players. **Hide distant gear** skips armor and held items separately. Profiles leave it off; avoid it in PvP.
- **Adaptive target** responds to bursts of slow frames by briefly reducing particle and terrain work. Sustained drops lower detail in steps.
- **Optimizer** preserves distinct XP orb sizes and differently facing armor stands. With all entity filters off, it skips entity classification entirely.
- **Rendering filters** limit distant explosion flashes and block debris. **Block details** skips distant books and campfire food. **Embedded arrows & stingers** caps how many stick out of each player model.
- **Animated controls.** Right Shift opens, closes or reverses the panel. **×** returns to the previous screen. All seven pages have transitions, including the new Players page.
- **Monitor** now counts deferred terrain work and simplified player renders alongside FPS and skipped effects.
- **Player badges** show the VelowClient logo in TAB and above player names. Both players must opt in on a server with the included Fabric relay. Only participants receive the session UUID list. No external service is used.
- **Independent logo positions.** In the [Players panel](https://github.com/VelowGaw/VelowClient/blob/main/docs/players.png), place the TAB logo directly before or after the name on the same line. Set the nametag side separately. Profiles preserve both choices.

### Tests and downloads

The [same JAR ran on all 11 versions](https://github.com/VelowGaw/VelowClient/actions/runs/52393818937). In the terrain and 48-player tests, median frame time fell on all 11 versions. Slow frames (p95) improved on 9 of 11 versions in each test. Terrain p95 rose on 1.20.1 and 1.20.6; crowd p95 rose on 1.21.2 and 1.21.3.

[Frame times and test coverage](https://github.com/VelowGaw/VelowClient/blob/main/docs/TESTING.md) · [Measurements (CSV)](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/scene.csv) · [SHA-256 checksums](https://github.com/VelowGaw/VelowClient/releases/download/v1.3/SHA256SUMS.txt)

Frame times vary by scene and version. Tests use Linux software rendering. Physical GPUs, Android launchers and two independent multiplayer clients remain unverified.
