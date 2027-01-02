# VelowClient 2.0 — development evidence

**Not released. Do not interpret a successful compile or production smoke as feature parity or a physical-device FPS result.**

- Target matrix: **1.20.1 / 1.21.1 / 1.21.4 / 1.21.11 / 26.3** in one Fabric JAR.
- Branding: Velow ribbon, eight palettes and [Inter 4.1](https://github.com/rsms/inter/releases/tag/v4.1) ([SIL OFL 1.1](../../src/main/resources/assets/velowclient/font/inter-ofl.txt)). The three unmodified static TTFs ship offline; the `mono` resource ID selects proportional Medium. Minecraft supplies fallback characters. Bitmap badges keep their own provider.
- `Workspace` owns the shared rail, menu scale and header. Slate uses `#0F1115` for the background, `#161920` for cards, an 8% white edge, `#64748B` for inactive switches and `#38BDF8` for active states. `tools/ui_art.py` draws distinct 16×16 module symbols and switch states at packaging time. The catalog uses 12-unit insets and 10-unit gutters; compact lists adapt to fit smaller screens.
- Build: GitHub Actions only. The isolated driver must run the actual universal JAR, never development classes.
- Source inventory: [local JAR audit](fastclient-inventory.json). [Feature parity](feature-parity.json) distinguishes implementation from verification.
- Release blockers: unfinished modules/settings, newer-engine terrain and independent badge discovery coverage, physical Android and desktop/laptop measurements. Native 26.3 debris now has a [production particle-queue check](debris/world-check.txt).
- Optimization details, measured results and honest regressions: [PERFORMANCE.md](PERFORMANCE.md) (Indonesian).

## Jakarta interface continuation

The current revision changes the menu typography, icons, card/switch dimensions and navigation together. See [its dedicated checkpoint](jakarta/README.md) for the exact CI status and the separately verified five-engine baseline. Two-client TAB/nametag production checks now cover all five engines at `b3014c6`; group/cross-version/cosmetic behavior, newer-engine terrain, menu blur and physical-device measurements remain open. Baseline results do not validate the new UI code.

## Configurable zoom continuation

- Module-local settings now store a **1.5–10×** factor (0.5× steps), hold/toggle activation and optional **180 ms** ease-out transitions. Existing files keep instant 3× hold zoom. Editing or resetting this page does not opt users in or alter saved Minecraft FOV.
- Interpolation uses elapsed monotonic time and primitive state, not frame counts or per-frame objects. The FOV hook modifies the returned value only; no decorative render pass is added. Mouse-bound physical presses are wired separately from CPS, using raw SDL button numbers on 26.3.
- Added checks cover preference round trips/bounds, quick presses, interpolation/reversal/reset, generated adapters and production UI/raw-keyboard/renderer behavior. The candidate gate now requires a zoom-settings capture and successful zoom checks on **all five engines**; missing evidence fails the gate.
- **All five production launches and the exact-JAR candidate gate passed in [run 52663976584](https://github.com/VelowGaw/VelowClient/actions/runs/52663976584)** for code head `bda768867b4756cfe43c945d0f87ff2e56265931`. This includes the older-engine C/Vanilla-toolbar collision fix: zoom owns physical press/release state instead of relying on the single-binding map or changing Vanilla bindings. [Separate zoom evidence archive](zoom/README.md) · [session handoff](SESSION-HANDOFF.md). Local Termux has no Java/Python toolchain; no local game/unit-test pass is claimed.
- That run contains **515 Java test executions**, **66 Python tests** normally and with `-O`, and **102 required captures**. Its raw timings retain menu CPU p95 regressions on 1.20.1/1.21.1/1.21.4. Do not replace those measurements with an FPS claim or reuse the older checksum below.
- [Static audit of the supplied JAR](reference-settings.json) identifies three zoom controls: factor (reference default 4×, range 1.5–10×, step 0.5×), hold (on) and smoothing (off). Velow exposes all three while intentionally preserving its own previous **3×** default and independent elapsed-time transition policy. No reference implementation/assets are copied or executed.
- Zoom remains `partial`: production rebound-mouse checks, complete input/lifecycle parity and physical Android/PC behavior have not been established. This is a utility/settings change, **not an FPS improvement claim**. The archived JAR/checksum and performance regressions below remain unchanged. The same audit records the next crosshair task: cross/dot/circle/square, size, thickness, gap and RGB controls.

## Configurable crosshair continuation

- [All five production launches passed](crosshair/README.md) for `bdabed2`. Crosshair controls store cross/dot/circle/square, size **1–30**, thickness **0.5–10** per 0.5, gap **0–15**, and exact 8-bit RGB/hex. Editing/resetting options does not enable the module. Existing optimizer/theme/zoom choices are untouched.
- Size means arm length for the cross, outer radius for a dot/circle, and half-width for a square, in GUI pixels. Thickness applies to cross/outline shapes; gap applies only to the cross. Corresponding irrelevant controls are disabled without losing their saved values. New settings default to a white size-6 cross, thickness 1 and gap 2; module consent is preserved on load.
- Geometry is a bounded cached list of half-GUI-pixel rectangles, invalidated by shape changes only; color changes reuse it. Drawing adds no shaders, post-processing or per-frame trigonometry. Crosshair-only gameplay skips the unrelated HUD batch/lambda/matrix/text path. This is bounded-work engineering, not measured physical FPS evidence.
- Production checks are being extended to click real UI controls at GUI scales 1/3, reload/reset RGB/hex settings and inspect actual game screenshots for four shapes, custom color, Vanilla restoration and third-person/hidden-HUD/menu exclusions. Native 26.3 hidden-HUD test setup uses a test-only private-field fixture; it does not claim a physical F1-key test. Missing marker or any of the 12 new captures blocks the candidate gate.
- Inventory stays `partial` until actual evidence is reviewed. Spectator/debug/resource-pack behavior, more resolutions/GUI scales and physical Android/PC behavior remain unverified. Preserve earlier archives/checksums; they do not validate this new code.

## Captures and verified scope so far

**All five production jobs and the automated candidate gate passed in [run 52653540232](https://github.com/VelowGaw/VelowClient/actions/runs/52653540232).** PR head: `fb475ba6421b6ee30c32fe64a3dc715a48928b6b`; Actions tested its merge with main, commit `92dbb42ac55382fe31e0246db20f7be3aa99bd45`. This is automated development evidence, not release approval.

| Minecraft | Java | Java test executions | Required captures | Independent peers / terrain scenes |
| --- | ---: | ---: | ---: | --- |
| 1.20.1 | 17 | 86 | 21 | Passed |
| 1.21.1 | 21 | 86 | 21 | Passed |
| 1.21.4 | 21 | 86 | 21 | Passed |
| 1.21.11 | 21 | 86 | 17 | Not covered |
| 26.3 | 25 | 86 | 17 | Not covered |

There were **430 Java test executions** (86 shared tests on five engines), **59 Python tests** normally and again with `-O`, and **97 required captures** plus extra GUI-scale captures. Every engine passed the HUD samplers, drag/save, saved home toggle, reversible client daylight, item coalescing, ambient-density and close/combat-particle safeguards. Newer-engine smoke does not replace independent peer or terrain-scene coverage.

Exact candidate SHA-256: `3be07719ef6274155c3370c9d6fddc0b8481105258a0aff07f4b517217a6b2a3`. [Checksum](jar.sha256) · [Unmodified machine-readable evidence, including raw particle samples](release-evidence.json). The JAR is the run's **release-candidate artifact**, not a published 2.0 release.

`home.png`, `modules.png`, `hud-editor.png` and `hud.png` are unedited **26.3** captures from that run. The HUD capture deliberately enables every HUD sampler for testing; it is not the default or a recommended layout.

The menu comparison pins published **1.6**. CPU p95 improved on 1.20.1 but regressed on 1.21.1/1.21.4/26.3 in this run; frame intervals changed little. A 1.21.1 stuck-projectile scene also regressed at p95. [Full figures and limits](PERFORMANCE.md#hasil-terverifikasi-30-desember-2026) are retained; no universal speedup is claimed. There is no published 1.21.11 baseline.

FastClient's supplied JAR discovers users using its own external active-user manifest and ping service. Pointing VelowClient at that service would send usernames to another service and label FastClient users as Velow users. Velow currently keeps session-scoped UUID discovery/relay and makes no such external requests. A Velow-owned service needs a separately approved endpoint and privacy contract.

## Hardware check needed before release

On both an Android Java launcher and a physical PC/laptop:

1. Record device, OS, Java/launcher, renderer/GPU, game version, resolution and installed mods.
2. Use the **same JAR checksum, world, route, HUD, video settings and uncapped/VSync-off state** for both runs. Warm up chunks first.
3. Compare optimizer **off → on → on → off**. Keep each measured phase at least 60 seconds; repeat with HUD off/on. Do not compare different resolutions or FPS caps.
4. Export raw frame intervals, median FPS, p50/p95/p99 frame times and peak memory. Keep long gameplay stalls; exclude loading/menus explicitly, not by dropping large intervals.
5. Exercise title/pause/touch menu, HUD drag/resize/save, sprint/sneak, reconnect, TAB/nametag sides and badge opt-out in each of the five versions. Report crashes and renderer/mod combinations.

Linux software-rendering CI cannot supply these physical-device observations. No FPS multiplier or zero-crash guarantee is claimed.

Before any public tag/release, run `python3 tools/release_readiness.py`. It rejects an incomplete parity inventory, missing independent peers/scenes, missing physical-device versions, different JAR checksums, missing raw intervals and reported regressions. It cannot certify the accuracy of submitted measurements; manual review remains required. A `release-candidate` build artifact is automated test output, **not release permission**.

