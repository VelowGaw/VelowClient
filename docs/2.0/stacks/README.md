# Frame pressure and stack rendering — first verified build

[Production run 52808340306](https://github.com/VelowGaw/VelowClient/actions/runs/52808340306) · PR head `49bca91e9f57df0bc3560ed61cc99623baeef997` · merge `10b29c54bd10317ec451e7e5bd97e00e5390c0cc`. [Original report](release-evidence.json) · [JAR checksum](jar.sha256). The candidate download and all five game checksums matched. All five launches, 122 Java tests per engine, 74 Python tests normally and with `-O`, 162 required captures and the exact-JAR gate passed. This archive applies only to this run.

## Frame intervals in the stack scene (ms)

Same JAR, only `STACKS` changed. Each phase used 20 warmup and 60 measured frames, off → on → on → off. The 256 stationary stacks of 64 stone were placed together eight blocks away. Reducing five models to two saved 768 copies per frame, 92,160 over 120 measured frames, with the stack sizes preserved. The two newer engines only checked render state in this run. The scene isolates the option; Boost can also coalesce duplicate drops, so savings cannot be added together.

| Minecraft | p50 off → on | p95 off → on | p99 off → on |
| --- | ---: | ---: | ---: |
| 1.20.1 | 12.399 → 9.768 | 16.032 → 14.670 | 18.067 → 17.767 |
| 1.21.1 | 12.393 → 10.275 | 16.933 → 14.184 | 19.428 → 16.893 |
| 1.21.4 | 8.266 → 7.241 | 11.580 → 11.289 | 13.494 → 15.879 |

All 4,320 intervals for six paired scenes on three engines are in the report. Each legacy engine drained 32 FIFO probes in seven frames and reached eight successive terrain crossings. `CHUNKS` on 1.21.1 increased p95 from 13.158 to 16.769 ms. `MARKS` on 1.21.4 increased p95 from 14.681 to 17.203 ms and p99 from 18.052 to 30.401 ms. The report retains p99 increases in `CROWD` (1.21.1) and `GEAR` (1.21.4) too. A 120-frame p99 is the second slowest frame; repeat measurements are needed.

## Menu comparison with published 1.6 (ms)

| Minecraft | CPU p95 | Frame interval p95 |
| --- | ---: | ---: |
| 1.20.1 | 1.702 → 1.660 | 16.929 → 16.935 |
| 1.21.1 | 1.960 → 1.783 | 17.319 → 17.324 |
| 1.21.4 | 1.005 → 0.850 | 17.318 → 17.206 |
| 26.3 | 0.198 → 0.303 | 29.290 → 31.003 |

There is no 1.6 baseline for 1.21.11. These Linux software-rendering results do not establish physical Android/PC performance or the effect of the complete Boost profile.

## Earlier failure

[Run 52803964718](https://github.com/VelowGaw/VelowClient/actions/runs/52803964718), head `4a5ed0c`, failed because the 1.21.1 stack hook mapped to a delegating overload and an isolated 26.3 fixture lacked its entity ID. The fix selects the baked-model overload, verifies its production mapping, and assigns an ID to the fixture. Two partial reports survive separately: [1.20.1](initial-scene-1.20.1.txt) and [1.21.4](initial-scene-1.21.4.txt). The earlier 1.20.1 stack p95 rose from 7.964 to 8.879 ms. The failed run's JAR was `23a4d28b31d686f345350e8e851fbdf88effc7920485ff3da54a563bf151cd53`.

**Indonesia:** semua launch lulus setelah dua perbaikan. Median dan p95 membaik di tiga uji tumpukan, tetapi p99 naik di 1.21.4. Regresi chunk, panah dan menu masih perlu diselidiki. Hasil ini belum membuktikan stabilitas HP atau PC fisik.
