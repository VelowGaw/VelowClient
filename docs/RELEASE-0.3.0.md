## VelowClient 0.3.0 · Fabric

Minecraft Java 1.20.1–1.21.4 · Fabric Loader 0.20.1+ · Fabric API

**Fresh installs now start on Vanilla.** Every optimization and frame limit is off. Updates keep saved choices and leave new options off.

### Download by Minecraft version

| Java runtime | Fabric JARs |
| --- | --- |
| Java 17 | [1.20.1](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.20.1.jar) · [1.20.2](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.20.2.jar) · [1.20.3](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.20.3.jar) · [1.20.4](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.20.4.jar) |
| Java 21 | [1.20.5](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.20.5.jar) · [1.20.6](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.20.6.jar) |
| Java 21 | [1.21](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.21.jar) · [1.21.1](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.21.1.jar) · [1.21.2](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.21.2.jar) · [1.21.3](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.21.3.jar) · [1.21.4](https://github.com/VelowGaw/VelowClient/releases/download/v0.3.0/VelowClient-0.3.0%2Bmc1.21.4.jar) |

### What changed since 0.2.0

- **Chunk pacing** spreads mesh uploads and rebuilds over multiple frames with the built-in renderer. Terrain may appear later.
- **Crowd detail** skips distant clothing layers and shadows when eight players are nearby. **Hide distant gear** also hides held items and armor. It stays out of all profiles and is best avoided in PvP.
- **Explosion flashes** limits repeated effects beyond eight blocks while keeping nearby flashes visible.
- **Right Shift** opens and closes the panel with a reversible animation. **×** returns to the previous screen. All seven pages have transitions, including the new Players page.
- **Monitor** now counts deferred terrain work and simplified player renders alongside FPS and skipped effects.
- **Players → VelowClient badges** shows the VelowClient logo beside nametags and TAB names. Both players must opt in on a server running the included Fabric relay. The relay shares UUIDs among participants for the session. No external service is used.

**Testing:** [Frame times and coverage](https://github.com/VelowGaw/VelowClient/blob/main/docs/TESTING.md). Results vary by scene, hardware and version. Physical desktop GPUs and Android launchers remain unverified.
