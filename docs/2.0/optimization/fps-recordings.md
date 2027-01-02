# FPS recordings

The Monitor screen presents recent gameplay in FPS. Its average, minimum and peak use up to 30 one-second Minecraft FPS readings. Pauses can separate those readings; they are not a continuous benchmark or a promise of sustained performance.

The optional 60-second recording exports schema 2 JSON. Recording uses the existing bounded buffer and preserves long gameplay stalls. Menus, loading and deliberately inactive frames remain excluded by the existing lifecycle. An incomplete/full/invalidated recording cannot be exported as a completed run. Sorting, FPS calculations, hardware inspection, JAR hashing and file writing happen only on explicit start/save actions, never per frame.

| Exported FPS | Definition |
| --- | --- |
| Average | Number of recorded intervals divided by their total duration |
| Minimum instantaneous | Reciprocal of the longest interval |
| Peak instantaneous | Reciprocal of the shortest interval |
| 1% low | Reciprocal of the average duration of the slowest ceiling(N / 100) intervals |

Peak and minimum refer to individual callback intervals. They are not one-second HUD counter extrema, and 1% low is not the reciprocal of the 99th-percentile interval. The raw intervals and original percentile fields remain available for independent verification. Newer-engine HUD callback coverage still does not establish terrain/presentation coverage.

At recording start the export records the actual runtime OS/architecture/Java version, JVM-visible processor count, maximum Java heap, loaded mod IDs/versions and SHA-256 of the loaded outer Velow JAR when available. Optional CPU description and OS-reported memory come from the labelled operating-system source; they are not a claim about physical host hardware or memory available to the process. Heap and OS memory are separate fields. OpenGL vendor/renderer/version are queried from the current context when supported. Unavailable facts are JSON null. No hostname, account, address or filesystem path is exported.

A record alone does not establish a performance gain. A useful comparison still needs the same hardware, world/route, resolution, graphics and distance settings, power/thermal conditions, loaded mods and observation points, with repeated OFF → ON → ON → OFF phases. This change does not supply missing physical Android/desktop/laptop measurements or resolve the Android loading report. CI software rendering only verifies the recorder and its declared fixture.

Bahasa Indonesia: laporan Monitor memakai FPS. Rerata/minimum/puncak pada grafik berasal dari maksimal 30 sampel FPS permainan. Ekspor 60 detik menyimpan rerata, minimum/puncak sesaat dan 1% low dengan data mentah serta spesifikasi yang benar-benar terbaca. Nilai yang tidak tersedia tetap kosong (null), bukan ditebak. Angka puncak sesaat bukan jaminan FPS stabil. Belum ada hasil pengujian fisik HP/PC/laptop yang baru dari perubahan ini.

## Recorded short CI example (historical source 4ffacfb)

Minecraft 1.21.4, same JAR with Vanilla profile → FPS Boost. These are rates calculated from 120 callback intervals per condition, pooled from two short ABBA phases; measured totals are only 1.462 seconds and 1.104 seconds. They do not establish sustained performance or stability.

| FPS from the short capture | Vanilla profile | FPS Boost |
| --- | ---: | ---: |
| Average | 82.1 | 108.7 |
| Minimum instantaneous | 52.3 | 70.9 |
| Peak instantaneous | 91.6 | 124.9 |

This is a flat-world scene with 256 colocated stationary full stacks, 20 warmup frames and 60 measured frames per phase. The exact JAR is SHA-256 0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8, source 4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b, tested merge 6eb93506b3dacd89c5fb45175d95245f409d610f, run 53230712715. [Pinned original raw intervals](https://github.com/VelowGaw/VelowClient/blob/98ea7bb1ca496d707e0c3e4fa5dc374130fdb7f5/docs/2.0/jakarta/release-evidence.json) retain both BOOST=0 and BOOST=1 samples. These figures are not measurements of the newer Monitor/particle/FPS-controls revision.

The short job used Ubuntu 24.04.5 LTS, Xvfb with LIBGL_ALWAYS_SOFTWARE=1, Java 21, 720×480, render distance 3, simulation distance 5, VSync off and a Minecraft 260 FPS limit. Fabric Loader/API, Velow and a separate test driver were loaded; Sodium, Lithium and Iris were absent. OFF still includes Velow, so this is not clean unmodded Minecraft. CPU model, physical RAM and exact GL device/driver were not recorded for this short job; do not substitute specifications from a different long diagnostic or standard runner documentation. The 2 GiB JVM heap ceiling is not host RAM.

Bahasa Indonesia: contoh singkatnya rerata 82,1 → 108,7 FPS, terendah sesaat 52,3 → 70,9 FPS dan puncak sesaat 91,6 → 124,9 FPS. Ini tes CI sangat singkat dengan rendering software, bukan hasil HP/PC/laptop fisik atau bukti FPS stabil. Spesifikasi yang tidak tercatat tidak ditebak. Angka ini milik source lama yang disebutkan, bukan hasil optimasi baru di halaman ini.
