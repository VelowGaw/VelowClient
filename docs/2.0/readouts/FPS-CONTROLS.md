# FPS HUD controls

Current FPS stays visible whenever the opt-in FPS module is enabled. Its settings page adds optional average and minimum FPS, theme/custom/dynamic text color, a background switch and opacity. Changing or resetting these settings does not enable the module or move/resize its panel. Existing saved preferences and capes are preserved.

The optional statistics reuse the Monitor's existing history of up to 30 valid one-second gameplay FPS readings. Pauses are excluded, so this is a sample window, not necessarily 30 continuous seconds. Minimum means the lowest recorded FPS reading in that window; it is not a per-frame low or a 1% low. The separate 60-second Monitor recording remains separate. Dynamic text uses green at 60 FPS or above, amber at 30–59, and red below 30; theme or custom RGB is used when FPS is unavailable.

The HUD consumes cached text snapshots. Hidden statistics do not invalidate its cache, and text is rebuilt when visible values, enabled rows or translated labels change. Appearance reads existing shared settings during rendering without formatting or collecting new samples.

## Verification

Tested source: d81fca721fa47e26d7726c8edf5d931d8d0f6c70 on feature/readout-fps-controls. [GitHub Actions run 53298372733](https://github.com/VelowGaw/VelowClient/actions/runs/53298372733) passed all six jobs: 164 Python contracts normally and with -O, and builds/shared JUnit/smoke compilation on 1.20.1, 1.21.1, 1.21.4, 1.21.11 and 26.3. Seven new JUnit cases exercise saved/default behavior, opt-in/layout/cape preservation, color modes/thresholds, unavailable history and cache behavior. Native adapter contracts also pass.

The compiled smoke driver exercises FPS settings through actual controls and captures fps-settings.png, then checks all three HUD rows. Runtime execution and the screenshot are pending; no production dispatch or physical-device performance measurement was performed for this branch. This settings work does not establish an FPS gain or release readiness.

## Bahasa Indonesia

FPS saat ini tetap tampil saat modul FPS diaktifkan pengguna. Pengaturannya menambah rata-rata/minimum opsional, warna teks tema/kustom/dinamis, latar dan opasitas. Mengubah atau mereset pengaturan tidak mengaktifkan modul, memindahkan panel atau mengubah ukurannya. Preferensi lama dan cape tetap tersimpan.

Statistik memakai ulang hingga 30 sampel FPS gameplay per detik yang sudah dikumpulkan Monitor. Jeda dilewati, sehingga 30 sampel tidak selalu berarti 30 detik berurutan. Minimum ialah sampel FPS terendah, bukan minimum tiap frame atau 1% low. Rekaman Monitor 60 detik tetap terpisah. Snapshot teks dipakai ulang tanpa sampler tambahan.

Run development di atas lulus 164 kontrak Python normal/-O serta kompilasi dan JUnit pada kelima engine. Driver UI telah dikompilasi; eksekusi UI dan screenshot baru belum dijalankan. Belum ada klaim peningkatan FPS perangkat fisik atau kesiapan rilis.
