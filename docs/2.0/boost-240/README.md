# VelowClient 2.0 · FPS Boost 240

[JAR uji GitHub Actions](https://github.com/VelowGaw/VelowClient/actions/runs/52868651168/artifacts/18290815065) · [Kode `809b5b5`](https://github.com/VelowGaw/VelowClient/commit/809b5b55eda6707aa2fa409ac41d601e0e32ef12) · [Workflow produksi](https://github.com/VelowGaw/VelowClient/actions/runs/52868651168) · [SHA-256](jar.sha256) · [Hasil lengkap, termasuk interval mentah](release-evidence.json)

**Build uji, belum rilis.** Screenshot asli dari game dengan JAR yang sama di GitHub Actions. Minecraft 26.3, kecuali editor HUD (1.21.4). Driver menyalakan beberapa modul untuk pengujian. Angka FPS pada gambar berasal dari render software Linux.

## Menu utama

![Menu utama dengan pintasan Cosmetics, Mods, Modules dan HUD](home.png)

## Right Shift → Preset → FPS Boost

![Sidebar Module, HUD, Preset dan pilihan FPS Boost](fps-boost.png)

![Adaptive FPS 240, tanpa pembatas gameplay tambahan](adaptive-fps.png)

![Optimizer sesudah FPS Boost, TNT dan proyektil tetap terlihat](boost-optimizer.png)

240 adalah target adaptasi. Minecraft tetap dapat membatasi FPS lebih rendah. Pilih ulang preset untuk mengganti nilai 90 FPS yang pernah disimpan. Pada 26.3, Chunk pacing belum tersedia. Di sini masih terlihat teks preset di kiri bawah serta deskripsi Adaptive FPS terpotong.

## Module dan HUD

![Pencarian dan kartu modul](modules.png)

![Editor HUD 1.21.4: grid, panduan, snap dan ukuran panel FPS independen](hud-editor.png)

![Koordinat Overworld dan tujuan Nether, tombol grafis serta FPS](hud-layout.png)

![Pengaturan koordinat](coordinates-settings.png)

![Pengaturan tombol grafis](keys-settings.png)

## Cosmetics dan Mods

![Jubah Aurora dipilih, dengan opsi mengembalikan jubah Minecraft](cosmetics.png)

![Mod yang dimuat Fabric, termasuk driver pengujian terpisah](mods.png)

Jubah tampil pada pemain sendiri. Driver `velowclient_test` hanya ada di lingkungan pengujian.

## Verifikasi

Lima launch produksi dan pemeriksaan kandidat lulus, 134 tes Java per versi (670 eksekusi), 78 tes Python masing-masing normal dan `-O`, 202 screenshot wajib. SHA-256 JAR yang diunduh cocok dengan laporan dan kelima artifact game. Merge CI `58579bd1331d9d900e00a5cbfda835487ab501e5`. [Development juga lulus](https://github.com/VelowGaw/VelowClient/actions/runs/52868645011).

Waktu antar-frame **STACKS** dalam ms, mati → aktif. Makin kecil makin baik. Pengukuran membandingkan satu opsi dengan 256 tumpukan diam di dunia datar. Ini belum mengukur seluruh preset atau perangkat fisik.

| Minecraft dan hasil pemeriksaan | p50 | p95 | p99 |
| --- | ---: | ---: | ---: |
| [1.20.1](game-1.20.1.txt) | 7,120 → 6,597 | 8,863 → 11,569 | 9,279 → 13,773 |
| [1.21.1](game-1.21.1.txt) | 8,710 → 7,130 | 14,087 → 9,691 | 15,808 → 12,283 |
| [1.21.4](game-1.21.4.txt) | 9,188 → 7,735 | 13,281 → 10,860 | 21,915 → 13,613 |
| [1.21.11](game-1.21.11.txt) | 26,499 → 24,325 | 36,397 → 28,871 | 42,145 → 35,557 |
| [26.3](game-26.3.txt) | 26,466 → 24,022 | 35,636 → 32,076 | 41,423 → 37,577 |

- Pada 1.20.1, p95/p99 `STACKS` naik. Pada 1.21.1 dan 1.21.4, p95/p99 `MARKS` juga naik. p95/p99 `CHUNKS` turun di tiga versi yang mendukungnya. Dua versi baru belum punya pengujian terrain dan dua klien independen.
- Dibandingkan dengan 1.6, alokasi menu p95 turun pada empat versi yang memiliki pembanding. CPU menu p95 pada 1.21.4 naik 1,124 → 1,232 ms. Interval frame menu p95 sedikit naik di tiga versi lama. Tidak ada pembanding 1.6 untuk 1.21.11.
- [Batas pengujian dan langkah menuju rilis](../../../PROGRESS.md). Rekaman manual 60 detik di Monitor sudah masuk JAR ini; verifikasi ekspor lewat antarmuka game masih terpisah.
