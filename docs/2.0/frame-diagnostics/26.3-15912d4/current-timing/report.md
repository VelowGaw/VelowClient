# Stack frame diagnostics

Engine 26.3 · current · mode timing

Source: 15912d46ff840738d7216b8a5881c75f28a2f86c
JAR SHA-256: c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178

Each row retains one repetition; OFF and ON each contain two 600-frame phases.

| Case | Repeat | Enabled | Frames | Frame p50 / p95 / p99 / max ms | CPU p95 ms | Allocation p95 bytes |
| --- | ---: | ---: | ---: | --- | ---: | ---: |
| STACKS | 1 | 0 | 1200 | 44.222 / 54.040 / 59.478 / 66.678 | 15.527 | 1435056.000 |
| STACKS | 1 | 1 | 1200 | 40.957 / 49.544 / 55.786 / 87.970 | 13.680 | 797472.000 |
| STACKS | 2 | 0 | 1200 | 44.039 / 52.827 / 62.589 / 87.056 | 15.469 | 1431496.000 |
| STACKS | 2 | 1 | 1200 | 40.741 / 48.854 / 53.990 / 65.917 | 13.278 | 795128.000 |
| STACKS | 3 | 0 | 1200 | 43.805 / 49.848 / 59.487 / 78.787 | 15.075 | 1430296.000 |
| STACKS | 3 | 1 | 1200 | 40.593 / 46.112 / 53.365 / 74.854 | 12.964 | 794144.000 |
| BOOST | 1 | 0 | 1200 | 43.403 / 48.915 / 57.071 / 68.224 | 14.585 | 1430096.000 |
| BOOST | 1 | 1 | 1200 | 29.021 / 33.729 / 38.374 / 49.142 | 6.335 | 166744.000 |
| BOOST | 2 | 0 | 1200 | 44.419 / 50.662 / 57.509 / 70.312 | 14.695 | 1430896.000 |
| BOOST | 2 | 1 | 1200 | 30.732 / 35.145 / 39.396 / 56.828 | 6.091 | 167376.000 |
| BOOST | 3 | 0 | 1200 | 45.562 / 54.778 / 62.994 / 69.884 | 15.424 | 1476168.000 |
| BOOST | 3 | 1 | 1200 | 30.461 / 35.489 / 42.130 / 65.232 | 6.428 | 198096.000 |

Raw samples and every phase marker remain in the JSON artifact. Regressions are retained.
Linux software rendering measures this fixture only; it does not establish physical Android/PC GPU gains.
Profile-mode samples are instrumented and must not be pooled with timing-mode measurements.
