# VelowClient 2.0 · Poppins

Screenshot asli Minecraft 26.3 dari [GitHub Actions 52832023883](https://github.com/VelowGaw/VelowClient/actions/runs/52832023883), [kode 6859cdc](https://github.com/VelowGaw/VelowClient/commit/6859cdc4153b632c415f682644cc1ca426e64094). Rekaman pengembangan, belum rilis. UI dalam bahasa Inggris, tema Slate. Driver menyalakan beberapa modul untuk pengujian; instalasi baru tetap opt-in.

## Menu utama

![Logo pita V dan navigasi menu utama](home.png)

## Modul dan HUD · 720 × 480

![Kartu modul, filter dan sakelar](modules.png)

![Posisi FPS setelah digeser di editor](hud-editor.png)

## Pengaturan per modul

![Zoom, mode sakelar dan transisi](zoom-settings.png)

![Warna crosshair dan pratinjau](crosshair-settings.png)

## Optimizer

![Pengaturan optimizer pada 26.3](optimizer.png)

**Catatan pemeriksaan:** sebagian teks masih terpotong, termasuk nama koordinat di editor dan tombol footer optimizer. Di 1.21.1 dan 1.21.4 latar Vanilla menutupi panel editor. Perbaikan perlu diverifikasi di build selanjutnya. Angka FPS di screenshot berasal dari software rendering GitHub.

## Bukti build

- [Laporan dan interval mentah](release-evidence.json) · [SHA-256](jar.sha256). Lima artifact game memakai JAR yang sama. Merge CI `05318c1ee1d7d34b7ee4264540bb99369ccbea89`. 124 tes Java per engine, 77 tes Python dalam masing-masing mode normal dan `-O`, 162 capture wajib.
- Median `STACKS` turun di semua versi. p95 naik di 1.20.1 (10,404 → 11,248 ms), p99 naik di 1.21.4 (17,666 → 19,309 ms). p95 `MARKS` 1.21.1 dan `CHUNKS` 1.21.4 juga naik. p99 `CHUNKS` 1.21.4 mencapai 20,906 ms dibanding 16,634 ms saat mati.
- Dibanding 1.6, p95 CPU menu naik di 1.21.1, 1.21.4 dan 26.3. Alokasi p95 naik di 1.20.1, 1.21.1 dan 26.3. Untuk 1.21.11 tidak tersedia build acuan 1.6. Hasil ini belum mengukur HP dan PC fisik.
