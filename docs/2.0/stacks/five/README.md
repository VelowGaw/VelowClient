# In-world stack measurements on five engines

[Production run 52820148775](https://github.com/VelowGaw/VelowClient/actions/runs/52820148775) · head `54e18f2337ce1a0b6ed2dc387f31a0a45a126a73` · tested merge `dce1c0002863d5b7e200abf8ba953dc92a73e4f9`. [Raw intervals and report](release-evidence.json) · [checksum](jar.sha256). The downloaded JAR and all five game checksums agree. All five launches, 122 Java tests per engine, 76 Python tests in each mode and 162 required screenshots passed the candidate gate.

Only `STACKS` changes. In a flat world, 256 overlapping stationary stacks of stone remain at 64 items each. After 20 warmup frames, each of the four phases off → on → on → off contributes 60 intervals. Every measured frame must save exactly 0 or 768 models, respectively. Each engine saved 92,160 copies across the two enabled phases. This tests a busy scene with coalescing disabled. Gains cannot be added to those of `DROPS` or extrapolated to the entire Boost profile.

| Minecraft | p50 off → on (ms) | p95 off → on (ms) | p99 off → on (ms) |
| --- | ---: | ---: | ---: |
| 1.20.1 | 9.371 → 7.643 | 11.722 → 10.451 | 12.452 → 11.429 |
| 1.21.1 | 11.673 → 9.659 | 13.514 → 12.866 | 15.308 → 16.063 |
| 1.21.4 | 9.018 → 7.451 | 11.025 → 9.849 | 12.630 → 10.847 |
| 1.21.11 | 41.471 → 36.660 | 57.020 → 43.252 | 68.253 → 54.692 |
| 26.3 | 27.818 → 25.818 | 40.003 → 35.346 | 44.672 → 48.096 |

Compare each row only with itself. The first three engines time successive world render completions at 720×480; the last two time successive HUD callbacks at 1280×720. Software rendering in GitHub Actions cannot establish GPU or physical-device stability. At 120 samples per state, p99 is the second slowest observation. It increased on 1.21.1 and 26.3. The [previous run](../README.md) also recorded a 1.21.4 p99 increase.

Other regressions include `MARKS` p95 on 1.21.1 (23.203 → 28.575 ms) and 1.21.4 (16.633 → 17.240 ms), and `CHUNKS` p95 on 1.20.1 (9.722 → 9.906 ms). Menu CPU p95 was lower on all four engines with a 1.6 baseline, but menu p95 allocated bytes increased on 1.20.1, 1.21.1 and 26.3. The newer engines still lack independent peer and terrain checks.

**Indonesia:** di pengukuran ini p50 dan p95 tumpukan turun di kelima versi, p99 naik di dua versi. Setiap frame yang diukur memenuhi jumlah salinan yang diharapkan. Pengujian HP dan PC fisik masih diperlukan.
