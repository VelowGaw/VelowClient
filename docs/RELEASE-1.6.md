# VelowClient 1.6 — menu ringan dan diagnostik frame-time

**Rilis 1.6 — 30 Desember 2026.** [Run produksi 52593967097](https://github.com/VelowGaw/VelowClient/actions/runs/52593967097) lolos seluruh engine dan gate release-candidate. JAR, checksum, bukti dan screenshot dipakai persis dari kandidat yang diuji, bukan build ulang. Rilis 1.5 beserta tag/asetnya tetap dipertahankan.

Satu JAR Fabric untuk **Minecraft Java 1.20.1 · 1.21.1 · 1.21.4 · 26.3**. Ini mod Minecraft Java, **bukan APK**. Bedrock dan iOS tidak didukung.

## Yang berubah dari 1.5

- **Batching menu pada 1.20.1/1.21.1:** gambar kotak dan teks dikumpulkan, bukan langsung dikirim satu per satu. Batas flush sebelum tekstur menjaga logo/ikon tidak tertutup kotak yang masih antre; tes piksel memeriksanya. Engine 1.21.4/26.3 tetap memakai jalur render tertunda bawaannya. Kotak memakai persegi sederhana, bukan sembilan bagian sudut membulat.
- **Cache teks terbatas:** label, lebar, pemotongan teks, terjemahan dan pembungkusan tooltip tidak dihitung ulang setiap frame. Cache tidak tumbuh tanpa batas karena perubahan FPS/pencarian dan disegarkan saat inisialisasi atau bahasa/resource dimuat ulang. Oversampling font turun dari 4× ke 2×; hasil pada layar HP tetap memerlukan penilaian langsung.
- **VFX dekoratif dihapus.** Tidak ada glow, garis gradien atau titik suasana menu. Delapan tema, font offline berlisensi OFL dan skala UI mandiri tetap tersedia. Kontrol **Menu animations / Animasi menu** mengaktifkan transisi ringan; pilihan reduced motion lama tetap dihormati.
- **Animasi buka dimulai pada frame pertama yang terlihat**, bukan saat menu/font masih disiapkan. Posisi klik baris diperbarui langsung setelah menggulir.
- **Respons adaptif lebih awal** untuk pekerjaan visual yang sudah diaktifkan. Target adaptif bukan batas FPS dan tidak menyalakan filter yang dimatikan; perubahan batas/target tidak memakai tekanan lama.
- **Monitor p50/p95 gameplay:** jendela 120 interval frame terakhir, tetap direkam saat target adaptif off. p95 memperlihatkan frame lambat yang tertutup FPS rata-rata. Sampel parsial disimpan saat Monitor dibuka; data kosong ditulis `--`. Jeda gameplay nyata di atas 500 ms tidak dibuang, sedangkan menu/loading/jeda/background dipisahkan melalui status game.

**Tidak ada janji FPS naik atau drop 4 FPS vivo Y21 sudah teratasi.** Pengujian otomatis menggunakan Linux software rendering, bukan GPU Android. Angka FPS yang muncul dalam screenshot adalah pembacaan game saat capture, bukan janji performa.

**Arti angka Monitor:** p50 adalah median interval frame, sedangkan p95 adalah persentil ke-95, bukan frame paling lambat. Satu lonjakan yang sangat jarang bisa tidak mengubah p95. Untuk menyelidiki drop sesekali, gunakan rekaman interval mentah, interval maksimum dan jumlah stall selama sesi penuh pada kedua versi dengan alat eksternal yang sama.

## Cara memasang / upgrade

1. Siapkan **Fabric Loader 0.20.1+** dan **Fabric API yang sesuai versi Minecraft**.
2. Unduh **`VelowClient-1.6.jar`** dari Assets rilis v1.6, bukan source code, engine individual atau mod pengujian. Hapus JAR VelowClient lama dari folder `mods`, lalu masukkan JAR baru.
3. Gunakan runtime berikut:

   | Minecraft Java | Java |
   | --- | --- |
   | 1.20.1 | 17 |
   | 1.21.1 / 1.21.4 | 21 |
   | 26.3 | 25 |

4. **PC/laptop:** tekan Right Shift atau klik VelowClient di layar judul/pause. **Android:** gunakan launcher Minecraft Java yang mendukung Fabric, runtime dan renderer versi game tersebut; ketuk tombol VelowClient untuk membuka, × untuk kembali. Native 26.3 juga memerlukan dukungan SDL/Java 25 dari launcher. Tidak semua launcher mendukungnya.
5. Atur fitur satu per satu atau pilih profil. **Mobile** tetap pilihan manual: gameplay 45 FPS, menu 30, background 10. Mengurangi batas FPS bukan bukti peningkatan throughput.

## Pengaturan lama tetap dibaca

- `config/velowclient.properties` dan `config/velowclient-ui.properties` tetap digunakan. Optimisasi dan pembatas FPS default off; hanya badge default on untuk pemasangan baru.
- Tema, `REDUCED_MOTION`, ukuran UI 60–160%, pilihan profil/filter, opt-out badge serta posisi logo tetap dipertahankan. Nilai `EFFECTS` lama diabaikan karena VFX dekoratif telah dihapus.
- **Reset Defaults** memulihkan performa Vanilla, tema Slate, animasi aktif dan ukuran 100%, tanpa mengaktifkan kembali berbagi badge atau mengubah posisi logo.
- Badge bukan verifikasi identitas. Server bisa mengamati atau memfilter penandanya. Mematikan badge menghentikan tampilan sekaligus berbagi penanda.

## Batasan 26.3

- **Chunk pacing dan block debris belum tersedia**; ditulis N/A dan tidak bisa diaktifkan di UI native.
- Discovery badge langsung tersedia, tetapi **relay server dan pengujian dua client independen belum tersedia** pada native.
- Filter spawner native menyembunyikan hasil render block entity, bukan hanya miniatur seperti engine lama. Simulasi dunia tidak diubah.
- Pengujian native UI/world/item/partikel dan benchmark menu bukan bukti cakupan terrain/debris atau multiplayer yang setara dengan 1.20/1.21.

## Cara membaca hasil pengujian

**248 tes Java** (62 per engine), **32 tes Python** normal dan `-O`, **64 screenshot wajib** ditambah enam capture GUI scale. Semua peluncuran game dan gate kandidat lolos; bukti unduhan diperiksa ulang terhadap checksum dan laporan mentah yang sama.

| Minecraft | CPU menu p95: 1.5 → 1.6 (ms) | Interval frame p95: 1.5 → 1.6 (ms) |
| --- | ---: | ---: |
| 1.20.1 | 3.441 → 1.266 | 16.902 → 16.875 |
| 1.21.1 | 2.733 → 1.122 | 17.182 → 17.164 |
| 1.21.4 | 1.325 → 0.959 | 17.212 → 17.227 |
| 26.3 | 1.054 → 0.348 | 57.962 → 53.067 |

CPU menu lebih ringan pada run ini, tetapi **interval frame legacy hampir sama**, dan p95 1.21.4 sedikit lebih tinggi. Pengaturan 260 FPS tidak menjamin pacing menu bawaan/renderer menjadi tanpa batas. Data ini tidak diubah menjadi klaim semua FPS naik atau drop gameplay HP teratasi. Nilai mentah, kontrol blank, alokasi dan frame pertama tetap tersedia dalam bukti JSON; hasil frame pertama diukur terpisah, bukan disimpulkan dari p95 setelah pemanasan.

Kandidat wajib melewati kompilasi/tes seluruh engine, pemilihan engine di JAR universal yang sama, UI/search/reset/resize, screenshot semua tema dan pemeriksaan dunia. Engine lama juga memeriksa peer independen tanpa relay, terrain/FIFO dan lima workload gameplay ABBA.

**Perbandingan baru dengan 1.5 khusus menu**, dengan JAR baseline dipin checksum, pengaturan sama, 80 frame pemanasan dan 240 frame ukur per fase blank/menu/menu/blank. Bukti memisahkan waktu CPU, interval frame dan alokasi thread yang didukung. CPU submission/extraction **bukan waktu GPU**. Laporan tidak menyembunyikan regresi dan tidak dipakai untuk mengklaim semua perangkat lebih cepat. Bukti gameplay lama membandingkan fitur off/on pada kandidat, bukan 1.5 versus 1.6.

[Metode lengkap dan prosedur uji vivo Y21](https://github.com/VelowGaw/VelowClient/blob/main/docs/PERFORMANCE-1.6.md) · [Cakupan pengujian](https://github.com/VelowGaw/VelowClient/blob/main/docs/TESTING.md). Windows/macOS, GPU fisik dan launcher Android nyata belum diverifikasi.

## Screenshot asli terbaru

![Optimizer VelowClient 1.6 dari JAR yang lolos pengujian](https://raw.githubusercontent.com/VelowGaw/VelowClient/main/docs/1.6/optimizer.png)

[Galeri 1.6: tema, animasi, Monitor, pencarian, GUI scale dan native 26.3](https://github.com/VelowGaw/VelowClient/blob/main/docs/1.6/README.md). Gambar tidak diedit atau diganti angka FPS-nya; ini capture Linux CI, bukan foto/uji HP.

## Aset dan checksum

- `VelowClient-1.6.jar` — mod universal yang diuji; gunakan bersama Fabric API.
- `jar.sha256` — verifikasi dengan `sha256sum -c jar.sha256` pada folder unduhan.
- `release-evidence.json` — commit kode, URL CI, checksum, hasil per engine dan data benchmark menu baseline/kandidat.

SHA-256 `VelowClient-1.6.jar`:

```text
6d756dffed901a73b30a583e41142fe5ac8d4a2086e1da73d62514aef048248a
```

JAR rilis berasal dari artifact **release-candidate** yang lolos, bukan build ulang atau artifact universal yang belum diuji. Commit sumber teruji `e65eb7a` memiliki tree yang sama dengan branch `30f59f5`; perubahan repository sesudahnya hanya dokumentasi/screenshot. Rilis 1.5 tetap tersedia untuk rollback; cadangkan konfigurasi sebelum upgrade jika ingin memulihkan pilihan persis sebelumnya.
