<!-- Arsip README 1.6; tautan relatif mengacu pada root repository di v1.6. -->
<p align="center"><img src="../../src/main/resources/assets/velowclient/icon.png" width="76" alt="Logo VelowClient"></p>
<h1 align="center">VelowClient 1.6</h1>
<p align="center"><strong>Kontrol rendering opsional, menu ringkas dan diagnostik waktu frame.</strong><br>Satu JAR Fabric untuk Minecraft Java <strong>1.20.1 · 1.21.1 · 1.21.4 · 26.3</strong><br>PC &amp; laptop · Launcher Java Android yang kompatibel</p>
<p align="center"><a href="https://github.com/VelowGaw/VelowClient/releases/download/v1.6/VelowClient-1.6.jar"><strong>Unduh VelowClient-1.6.jar</strong></a> · <a href="docs/RELEASE-1.6.md">Catatan rilis</a> · <a href="CHANGELOG.md">Changelog</a> · <a href="README.md">English</a></p>

**VelowClient adalah mod Fabric sisi klien untuk Minecraft Java Edition.** Pilih filter rendering dan pembatas FPS yang ingin diaktifkan, sesuaikan menu, pantau waktu frame terbaru dan gunakan badge pemain bila diinginkan. Mod ini berjalan di dalam instance Minecraft Java yang kompatibel, bukan launcher mandiri, APK atau add-on Bedrock.

![UI Optimizer VelowClient 1.6 pada Minecraft 1.21.4 dari JAR produksi yang diuji](docs/1.6/optimizer.png)

> **Seluruh gate CI 1.6 lolos**, tetapi belum ada bukti drop FPS vivo Y21 sudah teratasi. Screenshot memakai angka FPS langsung dari game, bukan angka pengganti atau janji performa perangkat. [Metode dan batasan pengujian](docs/PERFORMANCE-1.6.md).

## Ringkasan fitur

| Bagian | Yang bisa diatur |
| --- | --- |
| Rendering | Filter partikel, entitas, terrain dan suara yang dapat dipilih sesuai dukungan versi Minecraft. |
| Frame rate | Batas FPS gameplay, menu dan background yang terpisah, dengan profil Vanilla, Balanced, Boost, Battery Saver dan Mobile. Target adaptif menyesuaikan pekerjaan visual yang sudah diaktifkan, bukan membatasi FPS. |
| Menu | Delapan tema, ukuran UI mandiri 60–160%, animasi ringan opsional serta label Bahasa Indonesia/Inggris. |
| Monitor | FPS terbaru, waktu frame p50/p95 gameplay dan penghitung rendering; bukan benchmark satu sesi penuh. |
| Badge pemain | Logo opsional di TAB dan di atas nama pemain, dengan satu sakelar untuk tampilan sekaligus berbagi penanda. |

Pada pemasangan baru, optimisasi rendering dan pembatas FPS **off**, sedangkan badge **on**. Pilihan tersimpan tetap dibaca saat upgrade, termasuk badge yang sudah dimatikan. **Tidak semua fitur tersedia di 26.3**; lihat [batasan khusus versi tersebut](#batasan-khusus-263).

## Yang baru di 1.6

**Pembaruan terpisah dari 1.5:** gunakan `VelowClient-1.6.jar` dan hapus JAR lama agar tidak terpasang ganda. Tag/aset rilis 1.5 tidak diganti. Pengaturan lama tetap dibaca.

- **Batching menu 1.20.1/1.21.1**, kotak persegi sederhana serta cache label/lebar/pemotongan teks/terjemahan/tooltip yang terbatas. Engine 1.21.4/26.3 tetap memakai batching bawaan. Oversampling font turun dari 4× ke 2×.
- **VFX dekoratif dihapus.** Delapan tema warna, IBM Plex Sans 400/500, Geist Mono 500 dan pencarian tetap ada. **Animasi menu** mengatur transisi ringan; animasi buka dimulai ketika menu benar-benar tampil. Pilihan reduced motion lama dihormati, `EFFECTS` lama diabaikan.
- **Monitor p50/p95 gameplay:** 120 interval frame terakhir, tetap bekerja saat target adaptif off. Jeda nyata di atas 500 ms tidak dibuang; data parsial disimpan saat panel dibuka. Menu/loading/jeda/background dipisahkan berdasarkan status game. Data kosong ditulis `--`, bukan 0 ms palsu.
- **Respons adaptif lebih awal**, tanpa menjadikan target sebagai pembatas FPS atau menyalakan filter yang off. Tidak ada klaim boost dari sekadar menurunkan batas FPS.
- **Ukuran UI mandiri** 60–160% per 10% melalui **− / persentase / +**; ketuk persentase untuk 100%. Profil tidak mengubah ukuran. Posisi klik baris langsung mengikuti guliran.
- **Reset Defaults** memulihkan Vanilla, Slate, animasi aktif dan ukuran 100%, tanpa mengaktifkan kembali berbagi badge atau mengubah posisi logo. Tombol VelowClient di layar judul/pause dan × tetap mendukung klik/sentuh.
- **Satu JAR empat versi**, termasuk native 26.3. Benchmark menu 1.5/kandidat wajib memakai baseline ber-checksum dan pengaturan sama. Bukti Linux CI bukan bukti hasil pada HP nyata.

p50 adalah median interval frame; p95 bukan frame terburuk. Lonjakan yang sangat jarang bisa tidak mengubah p95. Gunakan pencatat interval mentah yang sama pada kedua rilis untuk membandingkan drop sesekali; Monitor bukan benchmark satu sesi penuh.

## Perangkat dan versi

| Minecraft Java | Runtime | Perangkat |
| --- | --- | --- |
| 1.20.1 | Java 17 | PC/laptop atau launcher Java Android yang kompatibel |
| 1.21.1 / 1.21.4 | Java 21 | PC/laptop atau launcher Java Android yang kompatibel |
| 26.3 | Java 25 | Memerlukan dukungan versi 26.3, SDL dan renderer dari game/launcher |

Ini **mod Minecraft Java/Fabric**, bukan APK mandiri. **Bedrock dan iOS tidak didukung.** Tidak semua launcher HP menyediakan runtime dan renderer yang diperlukan, terutama untuk 26.3. Pengujian otomatis memakai Linux software rendering; perangkat Android nyata, Windows/macOS serta GPU PC/laptop fisik belum diverifikasi.

## Cara memasang atau memperbarui

1. Pasang Minecraft Java versi yang didukung dengan **Fabric Loader 0.20.1+** dan runtime pada tabel.
2. Unduh **`VelowClient-1.6.jar`** dari [rilis v1.6](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6), bukan `Source code`, engine individual atau mod driver pengujian.
3. Masukkan JAR itu dan **Fabric API yang sesuai versi Minecraft** ke folder `mods` instance yang sama. Hapus JAR VelowClient lama agar tidak terpasang ganda.
4. Jalankan profil Fabric. **PC/laptop:** tekan Right Shift atau klik VelowClient pada layar judul/pause. **HP:** ketuk tombol VelowClient pada layar judul/pause; tombol fisik Right Shift tidak diperlukan untuk membuka atau menutup panel.
5. Pilih profil atau atur fitur satu per satu. Profil **Mobile** membatasi gameplay 45 FPS, menu 30 dan background 10; tidak dipaksakan otomatis. Pencarian memakai fasilitas input teks/keyboard launcher.

## Pilihan aman saat upgrade

Pada pemasangan baru, optimisasi dan pembatas FPS mulai **off**, sedangkan badge mulai **on**. File `velowclient.properties` dan `velowclient-ui.properties` tetap dipakai. Pengaturan yang sudah tersimpan tidak dipaksa kembali ke default; pilihan badge yang sudah off tetap off setelah upgrade maupun Reset Defaults. Pengaturan tampilan terpisah dari profil performa.

Badge bukan verifikasi identitas. Penanda dapat diamati server/pemain dan bisa difilter server. Mematikan **Players → VelowClient badges** menyembunyikan logo sekaligus menghentikan berbagi penanda.

## Batasan khusus 26.3

- **Chunk pacing dan block debris belum diimplementasikan**: tertulis N/A dan tidak dapat diaktifkan di UI native. Jangan menganggap semua fitur sudah setara dengan 1.20/1.21.
- Discovery badge langsung tersedia; **relay server 26.3 belum tersedia**. Pengujian native belum mencakup dua client multiplayer independen atau benchmark terrain ABBA.
- Filter spawner native menyembunyikan hasil rendering block entity, bukan hanya hook miniatur seperti engine lama. Simulasi dunia tidak diubah.

## Bukti pengujian dan unduhan

[Run terverifikasi 52593967097](https://github.com/VelowGaw/VelowClient/actions/runs/52593967097) lolos kompilasi dan peluncuran keempat engine: **248 tes Java**, **32 tes Python** normal dan `-O`, **64 screenshot wajib** ditambah capture GUI scale. Pemeriksaan mencakup UI/search/reset/resize/klik pada GUI scale 1/3 serta JAR universal yang sama. Engine lama juga memeriksa terrain, workload gameplay off/on dan dua client tanpa relay; native 26.3 memakai smoke test UI/dunia/item/partikel. Semua versi menyertakan perbandingan **menu** 1.5/1.6; ini bukan perbandingan gameplay antar-rilis. CPU menu p95 lebih rendah pada run ini, tetapi interval frame legacy hampir sama dan p95 1.21.4 sedikit lebih tinggi; hasil lengkap tetap ditampilkan.

- [Galeri screenshot asli dan rincian cakupan](docs/1.6/README.md)
- [Bukti JSON](docs/1.6/release-evidence.json) · [Checksum SHA-256](docs/1.6/jar.sha256)
- [Catatan rilis lengkap dan aset unduhan](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6)
- [Arsip 1.5](docs/1.5/README.md)

Hasil CI bukan janji kenaikan FPS pada semua perangkat. Untuk memeriksa unduhan, gunakan `sha256sum -c jar.sha256` pada folder JAR dan file checksum dari rilis yang sama.
