# VelowClient 1.4 · Work in progress

Target only Minecraft Java **1.20.1, 1.21.1, 1.21.4 and 26.3**. Keep the published 1.3 release available. Package one universal JAR only after every included engine passes its tests.

26.3 is a released game version. Its unobfuscated code, SDL input and GUI extraction require a dedicated port with Java 25; the older engines retain Java 17/21 and Yarn mappings. Fabric Loader 0.20.1 is currently stable.

## Design

- A restrained slate interface, neither pure black nor bright white.
- IBM Plex Sans regular/medium typography, readable spacing and responsive controls.
- Multiple coordinated themes; no aggressive flashing or rainbow backgrounds.
- Optional menu-only glow/motion, with a reduced-motion setting and an effects-off path.
- A flat, original vector monogram that remains readable in TAB and above players.
- Preserve English/Indonesian labels, Right Shift, close control, profiles, saved preferences and independent badge positions.

## Defaults and verification

Badges alone start enabled on a fresh performance configuration. Theme preferences never enable optimizations or overwrite badge choices. All game builds and launches run on GitHub Actions, not Android/Termux. Do not claim speedups without paired measurements. Do not advertise the 26.3 engine as supported until it actually builds and launches.

## Port status

The 26.3 development project shares the settings, budgets, cache logic, UI layout and theme model. It generates a narrow UI adapter for Mojang's extraction API rather than maintaining a different interface. Native hooks for particles, weather, entity coalescing, crowd detail, secondary block models, shadows, sounds, frame caps and direct badges are under test.

Terrain scheduling, block-break particle bursts, the optional relay and two independent 26.3 clients still require validation. The 26.3 development artifact is deliberately excluded from universal release assembly. A successful compile alone is not release approval.
