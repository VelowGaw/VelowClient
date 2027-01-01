# Stack frame diagnostics

Engine 26.3 · baseline · mode timing

Source: d31baaff20530f9cb7671a3ae82572e4bbd3fcba
JAR SHA-256: c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178

Each row retains one repetition; OFF and ON each contain two 600-frame phases.

| Case | Repeat | Enabled | Frames | Frame p50 / p95 / p99 / max ms | CPU p95 ms | Allocation p95 bytes |
| --- | ---: | ---: | ---: | --- | ---: | ---: |
| STACKS | 1 | 0 | 1200 | 46.409 / 55.315 / 62.934 / 74.110 | 16.119 | 1452800.000 |
| STACKS | 1 | 1 | 1200 | 42.990 / 51.654 / 57.977 / 93.704 | 14.653 | 816448.000 |
| STACKS | 2 | 0 | 1200 | 46.203 / 54.950 / 62.183 / 96.487 | 16.196 | 1449592.000 |
| STACKS | 2 | 1 | 1200 | 42.061 / 48.325 / 55.327 / 73.005 | 13.869 | 815560.000 |
| STACKS | 3 | 0 | 1200 | 45.911 / 51.536 / 58.669 / 75.348 | 15.546 | 1449208.000 |
| STACKS | 3 | 1 | 1200 | 42.265 / 47.368 / 53.891 / 61.719 | 13.794 | 812472.000 |
| BOOST | 1 | 0 | 1200 | 46.157 / 52.051 / 59.995 / 69.109 | 15.612 | 1451392.000 |
| BOOST | 1 | 1 | 1200 | 30.192 / 33.289 / 37.656 / 46.226 | 6.862 | 184896.000 |
| BOOST | 2 | 0 | 1200 | 48.316 / 55.442 / 62.736 / 75.264 | 15.887 | 1456832.000 |
| BOOST | 2 | 1 | 1200 | 32.165 / 36.273 / 42.630 / 74.723 | 6.953 | 190168.000 |
| BOOST | 3 | 0 | 1200 | 48.546 / 58.842 / 64.847 / 77.236 | 16.683 | 1492224.000 |
| BOOST | 3 | 1 | 1200 | 31.687 / 37.544 / 42.513 / 55.847 | 7.786 | 223744.000 |

Raw samples and every phase marker remain in the JSON artifact. Regressions are retained.
Linux software rendering measures this fixture only; it does not establish physical Android/PC GPU gains.
Profile-mode samples are instrumented and must not be pooled with timing-mode measurements.
