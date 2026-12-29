# VelowClient 1.6 — performance method and limits

**1.6 passed the complete production gate in [run 52593967097](https://github.com/VelowGaw/VelowClient/actions/runs/52593967097).** The exact tested JAR, evidence and [unedited screenshots/results](1.6/README.md) are preserved. This is not a verified FPS boost: no physical vivo Y21, other Android device or hardware GPU result is available. The 1.5 release/tag/assets remain unchanged for comparison and rollback.

## Changes under test

- Legacy menu batching and bounded text/width/clipping/translation/tooltip caches; single-rectangle surfaces. Immediate textures flush queued geometry at their boundary so the logo/selected icon cannot be covered by earlier fills; production pixel checks guard that order. Font oversampling is reduced from 4 to 2 and still needs visual review on physical displays.
- No decorative menu VFX. Themes, UI scale and optional lightweight transitions remain. Old `EFFECTS` settings are ignored; theme, reduced motion and UI scale still migrate.
- Opening motion starts on the first rendered frame, not while fonts/the menu are still initializing. Scroll hitboxes update before another click can arrive.
- Opt-in adaptive work relief is prepared before the first one-second FPS sample. An adaptive target is not an FPS limiter; disabled filters stay disabled.
- Monitor keeps the latest gameplay p50/p95, including a partial first second on opening it. The window is the last **120 gameplay intervals**, not a fixed duration. Menus, loading overlays, paused/unfocused states and world changes break the interval sequence. Real active-gameplay stalls above 500 ms are included. Empty data is shown as `--`, not a fake 0 ms measurement.

p50 is the median interval; p95 is the 95th-percentile interval, **not the slowest frame**. An isolated hitch affecting fewer than 5% of frames can leave p95 unchanged. Use full-run raw intervals, maximum interval and stall counts from the same external recorder when investigating rare drops on a device.

## Automated comparison with 1.5

Every supported engine runs the same separate test driver twice on the same CI runner: once with the published `VelowClient-1.5.jar` (SHA-256 `92647b52b5bdb677931a79781e9a29bf48f2c36e2ddd8365bac3123527e1eecc`), once with the exact candidate universal JAR. Neither the baseline release nor its tag is replaced.

Each process uses blank/menu/menu/blank phases, **80 warm-up + 240 measured frames per phase**, a 720×480 framebuffer, VSync off, the same 260 FPS setting, default appearance/UI size and the Vanilla profile. The two blank and two menu phases each yield 480 samples. The benchmark driver never ships inside the client.

Reports distinguish:

- Menu CPU submission on 1.20/1.21, CPU extraction on 26.3 — **not GPU time**.
- Frame-start intervals, including the renderer/submission/frame pacing — not just the menu function's CPU duration.
- Render-thread allocated bytes when the JVM supports the counter. Unsupported counters are explicitly null.
- First menu-frame CPU time, separately from warmed-up p50/p95.

The candidate gate requires both reports for all engines, the expected versions/checksums, matching settings, all samples and finite, ordered percentiles. `release-evidence.json` retains raw baseline/current statistics and ratios (greater than 1 means worse). CI does not turn noisy timing changes into a universal gain claim or silently reject unfavorable results. Existing terrain, independent-peer and feature on/off gameplay checks remain; **this new baseline comparison covers menus, not a 1.5-versus-1.6 gameplay benchmark**. Native 26.3 still lacks legacy terrain/debris and independent-peer coverage.

## Local and production validation

Shared Java unit tests run independently of Minecraft; Python tests cover packaging, generated native UI, resources and required benchmark evidence, including Python `-O`. The local Android/Termux Gradle attempt was blocked by the extracted Java installation's empty TLS trust store; HTTPS certificate validation was not disabled. Full engine compilation, all game launches and the candidate gate subsequently passed on GitHub Actions: **248 Java tests**, **32 Python tests normally and with `-O`**, and **64 required screenshots plus six GUI-scale captures**. The downloaded evidence was revalidated locally against the exact candidate JAR and raw reports.

Menu CPU p95 was lower on all four engines in this run. Legacy frame intervals stayed close to 16.7 ms, with a small p95 regression on 1.21.4; all results remain visible in the gallery and JSON. The 260 FPS option does not guarantee uncapped title-screen throughput: vanilla/renderer frame pacing can still apply. Neither unchanged FPS nor a lower menu CPU duration proves that gameplay drops on a phone are fixed.

## Required vivo Y21 comparison before claiming the drops are fixed

1. Keep the launcher/runtime, renderer, resolution, GUI scale, world/route, render/simulation distance and enabled filters identical. Record the device model, renderer and settings. Avoid charging/thermal throttling changes between runs.
2. Compare 1.5/1.6/1.6/1.5, with a warm-up before each run and repeatable menu, stationary-world and moving/chunk-loading workloads. Keep the same FPS limit and VSync; use a separate uncapped run when testing throughput.
3. Use the **same launcher/external frame-time recorder on both releases**: 1.5 does not expose the new Monitor p50/p95. Preserve raw intervals, p50/p95 and stall counts alongside average FPS and temperature. The 120-frame Monitor is a recent diagnostic window, not a substitute for full-run evidence.
4. Review menu text/clipping, animations, taps/scrolling and disabled-feature behavior. Report any regression instead of hiding it with a lower frame cap.

Linux software-rendering evidence cannot establish the result on a vivo Y21. Do not publish a fixed-drop or FPS-gain claim until matched device measurements exist.
