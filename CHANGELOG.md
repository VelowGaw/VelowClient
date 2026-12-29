# Changelog

## 1.5 — 2026-12-29

### Added
- Minecraft Java **26.3**, packaged alongside **1.20.1, 1.21.1 and 1.21.4** in one universal Fabric JAR; Java 17/21/21/25 respectively.
- A click/tap menu entry on the title and pause screens and on-screen scrolling, alongside the existing Right Shift keybind and Mobile profile.
- Cross-page localized settings search, live version/profile status and a privacy-preserving Reset Defaults action.
- Indonesian installation/compatibility guide, production screenshot gallery and machine-readable release evidence.

### Changed
- Slate now uses the charcoal `#121417` / `#181B20` palette, fine `#262B33` borders and muted `#5E81AC` blue accent.
- Plus Jakarta Sans Regular 400 / SemiBold 600 and Geist Mono Medium 500 are bundled with their OFL licenses.
- PERFORMANCE/SYSTEM navigation labels, boxed feature icons, wide-view row numbers, OFF/ON tags, header/footer dividers and a delayed contextual tooltip.
- Compact sidebar width keeps category and menu labels inside the rail. Header search/FPS reflow at smaller GUI sizes.
- The release gate now tests the same four-engine JAR, with explicit per-engine coverage and runtime checks.

### Preserved
- Saved optimization/appearance settings, eight themes, optional menu effects, reduced motion, badge opt-out and independent TAB/nametag positions.
- Legacy terrain, two-client discovery and ABBA frame-time checks. Optimizations/FPS limits remain off by default.

### Limits
- 26.3 chunk pacing and block debris are **N/A**, not implemented native controls. There is no 26.3 server relay or independent two-client/terrain benchmark coverage.
- Android requires a compatible Java/Fabric launcher and runtime/renderer, not a standalone APK. Bedrock/iOS are unsupported; physical devices and Windows/macOS are not validated by Linux CI.
- No universal FPS-gain claim. Full details: [release notes](docs/RELEASE-1.5.md), [Indonesian guide](README.id.md), [verified screenshots and checksum](docs/1.5/README.md).

## 1.4 — previous release

Eight themes, separate appearance preferences, Plex typography, optional menu effects/reduced motion and the ribbon logo. Universal targets: 1.20.1, 1.21.1, 1.21.4; 26.3 was a separate development port. [Archived release notes](docs/RELEASE-1.4.md).

## 1.3 — previous release

Eleven original Minecraft targets, automatic nearby badge discovery, player detail controls and measured terrain/item/crowd workloads. [Release and assets](https://github.com/VelowGaw/VelowClient/releases/tag/v1.3).
