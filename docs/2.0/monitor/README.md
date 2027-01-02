# Tag Velow dan perekam waktu frame

[Kode `3339829`](https://github.com/VelowGaw/VelowClient/commit/333982936ebd1d045d7370ab3abac8adecfe6951) · [GitHub Actions](https://github.com/VelowGaw/VelowClient/actions/runs/52871552889) · [JAR uji](https://github.com/VelowGaw/VelowClient/actions/runs/52871552889/artifacts/18291642591) · [SHA-256](jar.sha256) · [Data mentah](release-evidence.json)

## Logo di atas pemain dan di TAB

Minecraft 1.21.4. Di keempat foto ini `Velow90` adalah karakter uji yang sengaja diberi logo. Nama pemain di TAB adalah milik klien lokal. Kedua posisi dapat diatur terpisah lewat **Right Shift → Pemain**.

| Kanan | Kiri |
| --- | --- |
| ![Logo di kanan](badges.png) | ![Logo di kiri](both-left.png) |
| ![TAB di kiri, nama di kanan](tab-left.png) | ![TAB di kanan, nama di kiri](nametag-left.png) |

Pada run ini dua proses Minecraft terpisah, `Player123` dan `VelowGuest`, juga membaca tag satu sama lain di 1.20.1, 1.21.1 dan 1.21.4 tanpa relay di server uji lokal. Uji dua proses tersebut memeriksa isi nama. Foto dari kedua proses baru ditambahkan pada pengujian berikutnya.

## Monitor → Rekam 60 dtk → Simpan waktu frame

![Monitor setelah 60 detik gameplay aktif, Minecraft 26.3](monitor-ready.png)

Kelima versi berhasil merekam 60 detik gameplay dengan FPS Boost dan panel FPS, koordinat serta tombol. Driver memulai dan menyimpan lewat antarmuka. Setiap file JSON cocok dengan bagian `monitor_export` pada laporan. Validator menghitung ulang total waktu, median FPS serta p50/p95/p99 dari interval mentah.

| Minecraft | Interval | Detik aktif |
| --- | ---: | ---: |
| 1.20.1 | 6.300 | 60,0057 |
| 1.21.1 | 7.099 | 60,0006 |
| 1.21.4 | 6.600 | 60,0072 |
| 1.21.11 | 2.572 | 60,0066 |
| 26.3 | 3.717 | 60,0257 |

Perekam diuji dengan render software Linux. Belum tersedia pembanding HP atau PC fisik. Pengukuran terpisah opsi `STACKS` menunjukkan median turun di lima versi, p95 naik di 1.20.1 dan 1.21.11, p99 naik di 1.21.1 dan 1.21.11. p99 `MARKS` naik di tiga versi lama. `CHUNKS` di 1.21.1 mengalami kenaikan median dan p95. Hasil lengkap ada di [laporan](release-evidence.json).

## Penyesuaian teks pada Minecraft 26.3

![Nama preset lengkap di bawah kiri](fps-boost.png)

![Deskripsi Adaptive FPS dan pembatas gameplay](adaptive-fps.png)

![Cari nama atau ID mod](mods.png)
