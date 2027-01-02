<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="Logo VelowClient"></p>

> Fokus pengembangan, 2 Januari 2027: sepuluh cape, optimasi dan fitur penting. Perubahan HUD/Monitor/rekaman FPS dan pengurangan kerja CPU partikel lulus preflight lima engine [53300017099](https://github.com/VelowGaw/VelowClient/actions/runs/53300017099); uji game revisi baru masih menunggu. Build cape sebelumnya lulus produksi penuh [53293634293](https://github.com/VelowGaw/VelowClient/actions/runs/53293634293). [Penjelasan FPS dan contoh lama yang diberi label](docs/2.0/optimization/fps-recordings.md) · [Perbaikan serta regresi terukur](docs/2.0/optimization/cape-only-4ffacfb.md). Hasil perangkat fisik, loading Android dan rilis stabil belum terverifikasi.
<h1 align="center">VelowClient 2.0</h1>
<p align="center">Optimasi performa · HUD kustom · Utilitas gameplay opsional<br><strong>Dalam pengembangan — belum dirilis</strong><br><a href="README.md">English</a> · <a href="docs/2.0/README.md">Pengujian & kekurangan</a></p>

VelowClient adalah **mod Fabric sisi klien untuk Minecraft Java**, dengan optimizer, HUD kustom dan utilitas opsional. Versi 2.0 memakai implementasi sendiri serta identitas visual Velow; tidak memakai layanan akun/telemetri FastClient.

Revisi menu terbaru memakai [Plus Jakarta Sans](src/main/resources/assets/velowclient/font/jakarta-ofl.txt) untuk deskripsi/judul dan [JetBrains Mono](src/main/resources/assets/velowclient/font/jetbrains-ofl.txt) untuk angka, dengan ikon Lucide offline. **Modul**, **Optimizer** dan **Preset** memakai satu sidebar. Filter Modul berada di atas kisi responsif maksimal tiga kolom. [Revisi terbaru dan status pengujian](docs/2.0/jakarta/README.md) · [Bukti tag dua pemain dan FPS Boost sebelumnya](docs/2.0/peers/README.md).

**Right Shift** → **Modul** membuka daftar fitur. **HUD** membuka editor dengan kisi, garis bantu, snap dan ukuran tiap panel. Menu utama juga menyediakan daftar mod Fabric dan sepuluh jubah yang hanya terlihat di perangkat sendiri.

![Menu utama asli 1.21.4](docs/2.0/ui/1.21.4/home.png)

## Fokus optimasi 2.0

| Beban | Penanganan | Batas penting |
| --- | --- | --- |
| Partikel lingkungan berulang | Gabungkan permintaan sejenis per sel/per tick **sebelum objek dibuat**; batasi jarak dan jumlah | Asap/portal/cuaca yang diizinkan saja; efek dalam empat blok dan partikel pertarungan dipertahankan |
| Item, kerumunan, suara | Gabungkan visual/suara berulang; kurangi detail pemain jauh | Entitas, simulasi dan aturan server tidak digabung atau diubah |
| CPU render | Jalur cepat fitur mati, lebih sedikit callback sementara dan perhitungan yang tidak diperlukan | Sebagian perubahan khusus engine 26.3; bukan pengganti seluruh renderer Minecraft |
| Lonjakan chunk dan HUD | Budget kerja chunk pada engine yang mendukung; cache HUD, tanpa blur/post-processing dekoratif | Pacing chunk belum tersedia pada 1.21.11/26.3; keystrokes mengikuti tick, HUD lain maksimal 5 Hz |

**Preset → FPS Boost** memasang target Adaptive FPS 240 dan mengikuti batas Minecraft yang lebih rendah. Velow tidak menambah batas FPS bermain. Perlengkapan, proyektil, TNT, kilatan ledakan dan waktu pemuatan terrain tetap seperti semula untuk PvP. Balanced menargetkan 60 FPS. Mobile dan Battery membatasi gameplay pada 45 dan 30 FPS. Optimasi awalnya mati dan pilihan lama tetap tersimpan sampai preset dipilih. Modul gameplay dan chat tetap opsional.

**Stabilitas frame:** setelah laporan lag di 1.6, penstabil FPS kini mendeteksi frame lambat berulang meski FPS rata-rata tinggi. Monitor menampilkan FPS rata-rata, minimum dan puncak dari sampel terkini. HUD FPS juga mempunyai pilihan rata-rata/minimum, warna dan latar lokal. Opsi tumpukan barang ringan membatasi tampilan tumpukan biasa yang diam di luar enam blok menjadi dua model. Jumlah barang sebenarnya tetap. Opsi ini mati pada berkas lama dan aktif saat memilih Boost, Mobile atau Battery. [Progres dan pengujian tersisa](PROGRESS.md) · [Metode ukur](docs/2.0/PERFORMANCE.md). Hasil perangkat fisik masih diperlukan.

[Uji tumpukan di dunia game](docs/2.0/stacks/five/README.md) mencatat median dan p95 lebih rendah pada lima versi. p99 naik di 1.21.1 dan 26.3. [Hasil sebelumnya](docs/2.0/stacks/README.md) juga mencatat regresi chunk, panah dan menu 26.3.

**Monitor → Rekam 60 dtk**, lanjut bermain, lalu **Simpan rekaman FPS**. JSON lokal berisi FPS rata-rata, minimum/puncak sesaat, 1% low, data mentah, spesifikasi runtime/renderer yang terbaca, daftar mod dan hash JAR. Heap Java dibedakan dari memori yang dilaporkan OS; spesifikasi yang tidak tersedia tidak ditebak. Tidak ada unggahan otomatis. [Arti angka, batas pengukuran dan contoh FPS lama](docs/2.0/optimization/fps-recordings.md).

## Fitur dan kompatibilitas

- Target satu JAR: **1.20.1 · 1.21.1 · 1.21.4 · 1.21.11 · 26.3**. Runtime Java 17 / 21 / 21 / 21 / 25.
- Menu utama Velow dapat dimatikan/dinyalakan; pencarian modul, HUD geser/resize, bahasa Indonesia/Inggris, delapan tema. Preferensi optimizer/tema/tag 1.6 dipertahankan.
- HUD FPS/koordinat/ping/memori/CPS dan utilitas sprint, sneak, zoom, kamera cedera, chat serta peringatan alat bersifat opsional. **Pemain → Tag VelowClient** mengatur berbagi logo dan posisi TAB/nametag. [Foto posisi logo dan Monitor](docs/2.0/monitor/README.md). Tanpa relay, kedua pemain harus berdekatan dan server perlu meneruskan data skin. Logo sendiri tidak memastikan deteksi pemain lain.
- Pengaturan zoom: **1,5–10×** per 0,5×, aktivasi tahan/sakelar dan transisi **180 ms** opsional. Default tetap tahan 3× tanpa animasi; mengedit/reset pengaturan tidak menyalakan modul atau mengubah FOV Minecraft tersimpan. [Cakupan verifikasi terbaru](docs/2.0/README.md#configurable-zoom-continuation).
- Pengaturan crosshair mencakup empat bentuk, ukuran, ketebalan setengah piksel, jarak tengah dan warna RGB/hex dengan pratinjau. [Uji UI, piksel dan pemulihan Vanilla lulus di lima engine](docs/2.0/crosshair/README.md).
- **Right Shift** / tombol **VelowClient** membuka optimizer; **Modul & HUD** membuka workspace.

## Preview asli dan bukti FPS

[Seluruh 52 screenshot asli: menu utama, Cosmetics, HUD, settings, pemain dan delapan tema](docs/2.0/ui/README.md). Screenshot pada tautan tersebut menampilkan UI lama. Koleksi sekarang hanya cape; sinkronisasi cape jarak jauh belum selesai.

![UI modul produksi terbaru, 1.21.4 pada 1080p](docs/2.0/jakarta/1.21.4-modules.png)

[Foto optimizer asli serta hasil FPS dan waktu frame](docs/2.0/frame-diagnostics/README.md). Angka berasal dari fixture Linux software-rendering; performa HP atau GPU PC/laptop fisik belum terbukti. Pengujian berikutnya mengulang STACKS/BOOST lebih panjang, dengan bukti CPU, alokasi dan profil terpisah.

## Status yang sebenarnya

- Checkpoint `15912d4`: lima launch, peer dua klien per engine, 700 eksekusi Java, 242 capture wajib dan gate kandidat lulus. Diagnostik panjang 26.3 lulus; 1.21.4 gagal pada guard waktu driver sehingga workflow keseluruhan gagal. Revisi timeout/label HUD dan arsip lengkap memerlukan hasil Actions sendiri. [Screenshot dan asal source/JAR](docs/2.0/jakarta/README.md).
- [Checkpoint `b3014c6` lulus produksi pada lima engine](https://github.com/VelowGaw/VelowClient/actions/runs/52907004050): 700 eksekusi tes Java, 83 tes Python normal dan `-O`, 232 foto wajib dan dua klien nyata per versi. Perbandingan HUD Full HD mencakup 50/75/100%. Hasil ini mendahului revisi Jakarta; CI revisi baru dicatat [terpisah](docs/2.0/jakarta/README.md).
- **Belum rilis dan belum lengkap:** [inventaris 41 modul](docs/2.0/feature-parity.json) mencatat fitur/pengaturan yang masih kurang. Bukan penggabungan penuh.
- Pengaturan zoom dan koreksi input engine lama lulus [semua lima launch produksi serta candidate gate](https://github.com/VelowGaw/VelowClient/actions/runs/52663976584). [Bukti zoom terpisah](docs/2.0/zoom/README.md); bukan klaim FPS naik atau parity penuh.
- Build dan uji JAR dijalankan di GitHub Actions. Pengujian partikel baru menyimpan sampel durasi/alokasi mentah, memeriksa **64 permintaan identik → satu partikel**, dan mempertahankan efek dekat/pertarungan. Itu uji skenario khusus, **bukan kenaikan FPS 64×**.
- [Uji produksi lima versi sudah lulus](https://github.com/VelowGaw/VelowClient/actions/runs/52653540232): 430 eksekusi test Java, 59 test Python (normal dan `-O`), 97 capture wajib. Median alokasi burst asap turun 92,53%; regresi menu/skenario tertentu tetap [dicatat](docs/2.0/PERFORMANCE.md#hasil-terverifikasi-30-desember-2026).
- CI Linux software-rendering tidak membuktikan performa HP atau GPU PC. Rilis tetap menunggu kelengkapan fitur, validasi gameplay/tag dan benchmark fisik yang sebanding. [Bukti dan kekurangan terbaru](docs/2.0/README.md).

[Changelog](CHANGELOG.md) · [Catatan sesi berikutnya](docs/2.0/SESSION-HANDOFF.md) · [PR pengembangan 2.0](https://github.com/VelowGaw/VelowClient/pull/3) · Stabil terakhir: [1.6](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6).


