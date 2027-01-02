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
