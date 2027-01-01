# Revisi antarmuka Jakarta — VelowClient 2.0

**1 Januari 2027 · dalam pengembangan, belum dirilis.** Semua pembuatan/edit melalui GitHub API; build, tes dan benchmark melalui GitHub Actions. Snapshot Termux tidak diubah.

## Perubahan yang dilanjutkan

- Plus Jakarta Sans Regular 11,5 untuk deskripsi, SemiBold 13 untuk label dan Bold 20 untuk judul halaman; JetBrains Mono Medium untuk angka. Font dan lisensi dikemas offline.
- Ikon Lucide untuk navigasi/modul, sidebar kapsul tanpa garis pemisah, kartu radius 8, kisi responsif maksimal tiga kolom dan sakelar dengan jalur 34×18 tanpa teks status di sebelahnya. Status tetap tersedia untuk pembaca layar.
- Tombol utama selebar 260 unit menu pada ruang yang cukup, mengecil pada layar sempit; jendela Slate memakai #0D1017 dengan opasitas 88%. Adapter 1.21.11/26.3 diperbarui bersama font dan atlas.
- Preferensi lama, opt-in modul dan delapan tema dipertahankan. Pengemasan mengecualikan font historis yang tidak dipakai.

**Status revisi ini: gate produksi lulus; pemeriksaan visual font menunggu.** Hasil baseline berikut tidak memvalidasi kode UI baru. Screenshot produksi baru memakai PNG asli 1920×1080 dan 1280×720 untuk kedua halaman pada lima engine. Setelah gate lulus, Actions mengarsipkannya bersama checksum dan bukti mentah ke folder ini; belum berarti font sudah ditinjau secara visual.

Blur 12 px lintas engine belum diterapkan. Koleksi 32 kosmetik, grup/lintas versi dan pengukuran fisik tetap terbuka; perubahan tampilan bukan klaim peningkatan FPS.

## Keterbacaan font

Foto lama `boost-optimizer.png` dan `modules.png` pada galeri Boost 240/Inter sudah ditinjau: teks deskripsi tampak tipis dan bergerigi. Revisi ini menaikkan raster font ke oversample 4; ukuran logis dan keluarga font tetap. Nama font atau resolusi PNG saja tidak membuktikan keterbacaan. Periksa PNG produksi asli pada ukuran 1:1 sebelum mengklaim sudah tajam.

Percobaan `a17ce90` lulus lima kompilasi, tetapi kontrak font menangkap metadata JetBrains master Medium yang bernilai 436, bukan 500. Karena itu produksi tidak dirakit/dijalankan pada percobaan tersebut. Sumber diganti ke Medium resmi v2.304 (bobot 500), lisensi/hash diperbarui dan assertion bobot tetap dipertahankan. Pengujian kode baru lulus pada run 53138360936.

## Baseline yang sudah diperiksa

Kode `b3014c6e51b5b947cf879834aa240a8a75a03c34`, sebelum revisi ini, lulus [produksi 52907004050](https://github.com/VelowGaw/VelowClient/actions/runs/52907004050) dan [development 52906998117](https://github.com/VelowGaw/VelowClient/actions/runs/52906998117). Merge yang diuji: `cda2e362b1ceaf427f84bde7c8b57cf464f81568`.

- 700 eksekusi JUnit (140 per engine), 83 tes Python normal dan `-O`, 232 screenshot wajib.
- Dua klien sungguhan pada kelima versi: TAB dan nametag saling terlihat tanpa relay pada fixture server yang meneruskan metadata. Ini belum membuktikan grup/lintas versi atau semua server publik.
- SHA-256 JAR baseline: `3927d71a04a30202b380687796e94d72e154fced6ed49f1dfac611f770a4329b`. Jangan gunakan untuk revisi kode berikutnya.
- PNG Full HD memeriksa HUD 50/75/100%. Luas tombol terukur pada 1.21.4: 4.624/10.420/18.524 piksel; 1.21.11: 4.624/10.421/18.524; 26.3: 4.625/10.421/18.524. Ini pengukuran ukuran, bukan benchmark FPS.
- Pada 1.21.11/26.3, driver mencatat `Before active scene: SHORT_AFK / 30` lalu `Active scene: NONE / 260` setelah input. Ini mengidentifikasi pembatas idle Vanilla saat fixture Monitor dibiarkan tanpa input; bukan perbaikan limiter produksi.

[Ringkasan mesin](baseline-verification.json) · [Cuplikan log dan sumber job](baseline-checks.txt).

## Regresi baseline yang tetap disimpan

| Skenario | Engine | Sebelum → sesudah (ms) |
| --- | --- | --- |
| CPU menu p95, 1.6 → kandidat | 1.21.1 | 1,309 → 1,357 |
| CPU menu p95, 1.6 → kandidat | 1.21.4 | 1,140 → 1,320 |
| Interval menu p95, 1.6 → kandidat | 26.3 | 33,918 → 35,340 |
| STACKS p95 / p99, mati → aktif | 1.21.4 | 10,500 → 12,790 / 11,307 → 16,285 |
| STACKS p95 / p99, mati → aktif | 26.3 | 28,792 → 29,975 / 33,855 → 45,181 |
| STACKS_REPEAT p95 / p99, mati → aktif | 1.21.1 | 10,812 → 11,988 / 11,603 → 14,942 |
| STACKS_REPEAT p95 / p99, mati → aktif | 1.21.11 | 37,325 → 39,778 / 39,787 → 49,783 |

Fixture BOOST memiliki p95/p99 lebih rendah pada lima engine dalam baseline ini. Semua angka memakai Linux software rendering dan tidak menggantikan pengukuran Android atau GPU PC/laptop fisik. Terrain engine baru tetap belum dicakup. [Progres dan blocker lengkap](../../../PROGRESS.md).

<!-- VELOW_PRODUCTION_UI:START -->
## PNG produksi asli — arsip otomatis

Gate kode produksi lulus untuk source `d31baaff20530f9cb7671a3ae82572e4bbd3fcba`; merge yang diuji `6d78e15c09b1c253291ac1442e11353f32f02489`.

[Run 53138360936](https://github.com/VelowGaw/VelowClient/actions/runs/53138360936) · [Bukti mentah](release-evidence.json) · [Verifikasi arsip](verification.json)

SHA-256 JAR: `c8f209a4e335b494f9499aa3dd068498821730e6f0d330c27009cfbc1c44c178`.

PNG berikut disalin byte demi byte dari artifact game-* pada run tersebut; resolusi asli 1920×1080 dan 1280×720. Tidak dipotong, dibesarkan atau dikompresi ulang. **Belum dinilai secara visual:** lolos gate dan dimensi tidak membuktikan ketajaman font. Commit dokumentasi arsip ini bukan commit kode yang diuji.

| Minecraft | Optimizer 1080p | Modul 1080p | Optimizer 720p | Modul 720p |
| --- | --- | --- | --- | --- |
| 1.20.1 | [PNG asli](1.20.1-boost-optimizer.png) | [PNG asli](1.20.1-modules.png) | [PNG asli](1.20.1-boost-optimizer-720.png) | [PNG asli](1.20.1-modules-720.png) |
| 1.21.1 | [PNG asli](1.21.1-boost-optimizer.png) | [PNG asli](1.21.1-modules.png) | [PNG asli](1.21.1-boost-optimizer-720.png) | [PNG asli](1.21.1-modules-720.png) |
| 1.21.4 | [PNG asli](1.21.4-boost-optimizer.png) | [PNG asli](1.21.4-modules.png) | [PNG asli](1.21.4-boost-optimizer-720.png) | [PNG asli](1.21.4-modules-720.png) |
| 1.21.11 | [PNG asli](1.21.11-boost-optimizer.png) | [PNG asli](1.21.11-modules.png) | [PNG asli](1.21.11-boost-optimizer-720.png) | [PNG asli](1.21.11-modules-720.png) |
| 26.3 | [PNG asli](26.3-boost-optimizer.png) | [PNG asli](26.3-modules.png) | [PNG asli](26.3-boost-optimizer-720.png) | [PNG asli](26.3-modules-720.png) |

![Optimizer produksi asli 1.21.4](1.21.4-boost-optimizer.png)

![Modul produksi asli 1.21.4](1.21.4-modules.png)

Arsip otomatis ini tidak menyatakan 2.0 stabil atau membuktikan FPS perangkat fisik. Pengujian terrain engine baru dan blocker rilis tetap berlaku.
<!-- VELOW_PRODUCTION_UI:END -->
