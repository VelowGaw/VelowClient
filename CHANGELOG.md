# Changelog

## 2.0 — unreleased development

- Continue the Jakarta interface with offline Plus Jakarta Sans/JetBrains Mono, pinned Lucide artwork, capsule navigation, rounded cards, a responsive three-column catalog and 34×18 switches. Update resource contracts, packaging and the native font/atlas adapter together. Menu blur remains pending; this is not an FPS claim.
- Verify baseline `b3014c6` with 700 Java test executions, 83 Python tests normal/`-O`, 232 required captures and two actual clients on all five engines. Add Full HD HUD scale comparisons and retain software-rendering regressions. [Revision status](docs/2.0/jakarta/README.md).
- Replace the two-column home screen with a centered menu, loaded Fabric mod browser and four original local capes. Add Module and HUD above Preset in the Right Shift sidebar. No store or online cosmetic service.
- Add per-panel HUD scaling, corner dragging, grid, guides, snap, color controls, portal coordinates and graphical key feedback. Keep existing module choices.
- FPS Boost now targets 240 FPS adaptively with no added gameplay cap. It preserves gear, TNT, projectiles, explosion flashes and normal terrain timing. Reapplying the preset is required to replace an existing 90 FPS preference.
- Add optional 60-second gameplay captures to Monitor. Keep raw frame intervals locally, pause across menus and invalidate interrupted comparisons when the world, preset, display settings or active panels change.
- Respond to periodic slow frames at high average FPS, expire temporary work relief by elapsed time, and show p99 in Monitor. Cache menu labels and remove redundant row placement during rendering.
- Add an independent lighter-stack option and raw frame intervals for six paired scenes on 1.20.1/1.21.1/1.21.4. [Verify all five stack scenes](docs/2.0/stacks/five/README.md) with per-frame copy counts and actual item counts. Existing files retain their saved options.
- Add native 26.3 block-debris budgeting and production queue checks. Cache module-card labels across frames, skip disabled Auto GG message conversion and avoid processing single embedded projectiles.

- Add saved cross/dot/circle/square crosshair settings, bounded size/thickness/gap and exact RGB/hex color. Provide bilingual shape/color tabs, live preview and consent-preserving reset. Cache half-GUI-pixel rectangle geometry, sharing the same painter between menu and gameplay without shaders/post-processing. Skip the HUD batching path when only the crosshair is enabled.
- Share custom-crosshair eligibility between Vanilla cancellation and replacement drawing. [Five production jobs passed](docs/2.0/crosshair/README.md) after isolating the movement tutorial from the TAB fixture. Preserve all pixel tests.
- Add saved 1.5–10× zoom, keyboard hold/toggle activation and opt-in 180 ms transitions, with bilingual module-local settings and a consent-preserving reset. Preserve instant 3× hold defaults and the saved Minecraft FOV; use primitive return-value hooks rather than cancellable FOV callback wrappers. Clear toggle/transition state on menu, focus/loading, world changes and opt-out.
- Extend isolated production drivers to click zoom settings at GUI scales 1/3, reload/reset preferences and exercise raw keyboard events, real renderer FOV and smooth hold/release. Require each engine's zoom check and settings capture at the candidate gate. Verification for this continuation is tracked separately in the [handoff](docs/2.0/SESSION-HANDOFF.md); archived earlier results below do not validate new code.
- Own zoom's physical key/mouse press-release state so the default C key can coexist with Vanilla's toolbar on older single-binding maps. Do not change Vanilla bindings; clear held input as well as toggles/transitions when gameplay becomes ineligible. Record the supplied JAR's three zoom controls and concrete next crosshair settings in a checksum-pinned, static-only reference audit.
- Verify zoom code checkpoint `bda7688` in [production run 52663976584](https://github.com/VelowGaw/VelowClient/actions/runs/52663976584): all five actual-JAR launches and the exact-JAR candidate gate passed. Keep its [evidence](docs/2.0/zoom/README.md) separate from the older particle/performance archive; newer-engine peer/scene and physical-device gaps remain.
- Coalesce matching built-in ambient particle requests per tick before construction, with fixed storage, independent motion/cell keys, close/combat safeguards and no quota charge for duplicates. Add exact-JAR ABBA factory-call/allocation reports on all five engines; these are not FPS/GPU measurements.
- Reduce disabled-feature camera/combat/gear work and native temporary vectors/cancellable visibility callbacks. Follow 1.21.11 block-debris ownership on `ClientWorld` rather than silently disabling a missing hook.
- Add a Velow-branded home screen, searchable modules workspace and draggable/resizable HUD editor; preserve 1.6 settings and all eight Velow palettes.
- Add opt-in HUD and gameplay utilities, with cached 5 Hz sampling, immutable active-module snapshots and no painting for disabled HUDs. Count physical CPS from input callbacks rather than losing fast clicks between ticks.
- Add the 1.21.11 engine to universal packaging and production tests; fix its moved skin-layer accessor. Adapt SDL keyboard/mouse constants on 26.3 instead of reusing GLFW numbers.
- Correct the 1.21.11 player-render mixin descriptor before class-name substitution; guard repeatable source generation and preserve handwritten overrides. Extend production checks to every HUD sampler, reversible client daylight and the saved home-menu toggle.
- Isolate new integration classes from the older-JAR benchmark bootstrap. Compare menus against the checksum-pinned **1.6**, not an older 1.5 baseline.
- Inventory all **41 supplied FastClient modules** and explicitly record unfinished features/settings. No FastClient assets, accounts or external user-ping service are reused.
- Pass five-engine production [run 52653540232](https://github.com/VelowGaw/VelowClient/actions/runs/52653540232): 430 Java test executions, 59 Python tests normally/with `-O`, 97 required captures and the exact-JAR candidate gate. Preserve raw particle samples/checksum and unedited 26.3 captures; report reduced factory allocation alongside menu/1.21.1 `MARKS` p95 regressions, not a universal FPS boost.
- **Not released:** full feature parity, newer-engine optimization/peer coverage and physical Android/PC performance checks are still pending. See [2.0 status](docs/2.0/README.md).

## 1.6 — 2026-12-30

- Batch legacy menu fills/text instead of flushing each primitive; replace nine-piece rounded boxes with single rectangles. Modern/native engines keep their existing deferred rendering.
- Bound and cache styled labels, measured widths, clipped text, translations and tooltip wrapping. Invalidate on menu initialization and language/resource reload; synchronize row hitboxes immediately after scrolling.
- Remove decorative menu VFX and their controls, retaining themes, independent UI size and optional opening/closing/page animations. Ignore legacy `EFFECTS` values without losing other appearance preferences. Start opening transitions on the first visible frame.
- Prime opt-in adaptive work relief before the first FPS sample, respecting explicit FPS limits without turning the adaptive target into a frame cap. Clear old pressure when the effective target changes.
- Record bounded gameplay frame-time p50/p95 even with adaptation disabled. Preserve the last partial sample when opening Monitor and include real gameplay stalls above 500 ms; exclude menus/loading/background via lifecycle checks, not by deleting slow frames.
- Require same-runner menu/control ABBA evidence against the checksum-pinned published 1.5 JAR for all four engines. Record CPU submission/extraction, total frame intervals and supported allocation counters separately; report regressions honestly. The release gate rejects missing reports, mismatched JARs/settings and incomplete/non-finite measurements.
- Verified [production run 52593967097](https://github.com/VelowGaw/VelowClient/actions/runs/52593967097): 248 Java tests, 32 Python tests normally and with `-O`, 64 required screenshots plus GUI-scale captures, all four game launches and the exact-JAR candidate gate. Keep the tested JAR/checksum/evidence unchanged; update English/Indonesian guides and the [unedited 1.6 gallery](docs/1.6/README.md).
- Menu CPU p95 was lower on all four tested engines, while legacy frame intervals stayed almost unchanged; 1.21.4 frame p95 increased slightly. Preserve every result rather than claiming a universal FPS boost. **Physical Android hardware remains unverified; the vivo Y21 drops are not established fixed.** See [test method and limits](docs/PERFORMANCE-1.6.md).

## 1.5 — UI refinement

- Replace the rounded Jakarta menu face with bundled IBM Plex Sans Regular 400 / Medium 500; retain Geist Mono for counters.
- Use a smaller default workspace, consistent text alignment and tighter cards without repeated row icons, numbers or boxed status pills.
- Add always-visible **− / percentage / +** controls in the sidebar: 60–160% in 10% steps; tap the percentage to restore 100%.
- Calculate menu size from the framebuffer, independently of Minecraft's GUI scale. Rendering, clicks/taps, hover, scrolling, clipping and tooltips use the same coordinate conversion on all four engines.
- Persist `UI_SCALE` in the existing appearance file. Old files default to 100%; malformed values are ignored and out-of-range sizes are clamped. Profiles do not change it; Reset Defaults restores 100% without changing badge opt-out or logo positions.
- Add regression tests for GUI-scale independence, safe sizing, coordinate conversion and persistence, plus production-driver resize and GUI-scale 1/3 click checks.
- Keep the mod version at **1.5**, updating the existing v1.5 release JAR, checksum, evidence and in-game screenshots in place after the release gate passes. No 1.6 release is introduced; existing 1.5 users should download the JAR again.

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

