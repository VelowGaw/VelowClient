# Configurable zoom — evidence archive

This folder keeps the zoom continuation separate from the earlier particle/performance archive. **Automated development evidence is not release approval or a physical-device/FPS result.**

**[Run 52663976584](https://github.com/VelowGaw/VelowClient/actions/runs/52663976584) passed:** 103 shared Java tests on each engine (**515 executions**), **66 Python tests** normally and with `-O`, **102 required captures**, all five production launches and the exact-JAR candidate gate. PR head `bda768867b4756cfe43c945d0f87ff2e56265931`; CI merge `d9b05d63d6dfa895902d50b9f53494166db39384`. Java runtimes were 17 / 21 / 21 / 21 / 25.

- [`verification.json`](verification.json) identifies the PR head, CI merge, run, exact JAR, counts, checked behavior and remaining gaps. [`release-evidence.json`](release-evidence.json) is the unmodified candidate report, including all raw particle samples and menu/scene results—unfavorable timings are not removed.
- [`jar.sha256`](jar.sha256) belongs only to that run's `release-candidate` artifact, not automatically to later commits/builds. The JAR is not a published 2.0 release.
- `world-<version>.txt` files are the unchanged production-driver results from each engine. The actual private Minecraft FOV methods and raw keyboard callbacks were exercised; preference-only checks are not presented as renderer tests.
- [`settings-26.3.png`](settings-26.3.png) is an unedited **26.3** CI capture at 720×480, with the module still opt-out and settings edited for the test. It is not an Android screenshot or the default settings.
- See the [static reference-settings audit](../reference-settings.json) and [remaining work](../SESSION-HANDOFF.md). Rebound-mouse and complete lifecycle parity still need production checks; physical Android/PC results are absent. Keep `release_ready: false`.

## Preserve the unfavorable timings too

Fresh same-runner menu **CPU p95** (published 1.6 → zoom candidate, milliseconds):

| Minecraft | Baseline | Candidate | Result in this run |
| --- | ---: | ---: | --- |
| 1.20.1 | 1.032 | 1.080 | Worse |
| 1.21.1 | 1.454 | 1.571 | Worse |
| 1.21.4 | 0.978 | 1.009 | Worse |
| 1.21.11 | N/A | N/A | No published baseline |
| 26.3 | 0.305 | 0.259 | Lower |

The raw report also retains frame intervals, allocation measurements and every paired scene. These Linux software-rendering results do not establish hardware gains or prove that the [older archived regressions](../PERFORMANCE.md#hasil-terverifikasi-30-desember-2026) are fixed. This task adds safe zoom controls/input, not a universal optimization claim.

**Bahasa Indonesia:** bukti zoom ini terpisah dari arsip optimasi sebelumnya. Checksum hanya berlaku untuk JAR pada run yang dicatat, bukan rilis publik. Capture berasal dari CI 26.3, bukan HP. Test keyboard/FOV renderer dan pengaturan tersimpan tidak membuktikan mouse rebinding, seluruh lifecycle, kenaikan FPS atau kelengkapan 2.0. Semua hasil mentah, termasuk regresi, dipertahankan.
