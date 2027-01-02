# Crosshair and TAB — production evidence

[Run 52785205924](https://github.com/VelowGaw/VelowClient/actions/runs/52785205924) passed all five launches and the candidate gate. PR head `bdabed2ff39fdee26baa241144c1cdadf2fc2f37`, CI merge `c9d8a1d76d8e23326e32a9e76a4bc8d83f39fe47`. The [checksum](jar.sha256) and [raw report](release-evidence.json) apply to this run only. The downloaded JAR and all five game checksums matched. There were 117 Java tests per engine, 73 Python tests in both modes and 162 required captures, including 12 crosshair images per engine.

Each `world-*.txt` records the actual UI, four shape masks, color and Vanilla restoration checks. Selected unedited captures: [settings](settings-26.3.png), [circle](circle-26.3.png), [restored](restored-26.3.png) and [TAB](badges-1.21.4.png). The [previous run](https://github.com/VelowGaw/VelowClient/actions/runs/52715707831) exposed a tutorial toast overlapping the right TAB logo. The isolated legacy test world now starts with the movement tutorial completed. No logo threshold or player setting changed.

Limitations: software rendering, no physical devices, no spectator/debug/custom pack coverage. Compared with 1.6, menu CPU p95 was higher on 1.20.1, 1.21.4 and 26.3. On this candidate, enabling CHUNKS on 1.20.1 increased scene p95 from 12.258 to 13.781 ms, and MARKS on 1.21.1 from 12.131 to 16.480 ms. All measurements are preserved in the report.

**Indonesia:** semua uji crosshair dan pemeriksaan JAR yang sama lulus. Perbaikan tutorial hanya menyentuh dunia uji. Regresi menu, chunk dan panah tetap tercatat; belum ada bukti FPS atau stabilitas pada perangkat fisik.
