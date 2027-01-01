# Stack frame diagnostics

Engine 26.3 · current · mode profile

Source: 15912d46ff840738d7216b8a5881c75f28a2f86c
JAR SHA-256: c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178

Each row retains one repetition; OFF and ON each contain two 600-frame phases.

| Case | Repeat | Enabled | Frames | Frame p50 / p95 / p99 / max ms | CPU p95 ms | Allocation p95 bytes |
| --- | ---: | ---: | ---: | --- | ---: | ---: |
| STACKS | 1 | 0 | 1200 | 46.331 / 53.409 / 60.781 / 75.018 | 15.817 | 1443368.000 |
| STACKS | 1 | 1 | 1200 | 42.394 / 50.250 / 56.432 / 76.747 | 14.140 | 805368.000 |
| STACKS | 2 | 0 | 1200 | 45.583 / 53.542 / 67.215 / 110.380 | 15.478 | 1439928.000 |
| STACKS | 2 | 1 | 1200 | 41.390 / 48.772 / 54.937 / 73.068 | 13.514 | 803376.000 |
| STACKS | 3 | 0 | 1200 | 45.138 / 51.045 / 58.912 / 64.247 | 15.134 | 1438704.000 |
| STACKS | 3 | 1 | 1200 | 41.346 / 47.513 / 52.494 / 60.656 | 13.183 | 802360.000 |
| BOOST | 1 | 0 | 1200 | 45.170 / 49.770 / 56.344 / 67.315 | 15.012 | 1437912.000 |
| BOOST | 1 | 1 | 1200 | 29.396 / 32.889 / 36.248 / 46.680 | 6.470 | 173784.000 |
| BOOST | 2 | 0 | 1200 | 46.982 / 54.490 / 61.513 / 69.852 | 15.375 | 1439448.000 |
| BOOST | 2 | 1 | 1200 | 31.569 / 35.421 / 41.383 / 58.644 | 6.518 | 175160.000 |
| BOOST | 3 | 0 | 1200 | 47.657 / 55.657 / 62.741 / 75.563 | 16.170 | 1478984.000 |
| BOOST | 3 | 1 | 1200 | 31.781 / 35.610 / 39.844 / 58.155 | 7.529 | 208440.000 |

Raw samples and every phase marker remain in the JSON artifact. Regressions are retained.
Linux software rendering measures this fixture only; it does not establish physical Android/PC GPU gains.
Profile-mode samples are instrumented and must not be pooled with timing-mode measurements.
