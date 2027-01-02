# Optimasi 2.0: perubahan, pengukuran, batas

**Tujuan:** mengurangi pekerjaan CPU, pembuatan objek, dan visual berulang pada HP maupun PC/laptop. Bukan sekadar menurunkan batas FPS. Versi 2.0 masih dalam pengembangan; belum ada benchmark perangkat fisik yang membuktikan besarnya peningkatan.

## Perubahan yang benar-benar dikerjakan

### Preset → FPS Boost

- [Hasil uji ekspor Monitor](monitor/README.md). Uji berikutnya mempertahankan pengukuran pertama `STACKS`, mengulang dengan objek yang sama (`STACKS_REPEAT`), lalu mengukur Vanilla → FPS Boost (`BOOST`). Setiap perbandingan memakai urutan mati → aktif → aktif → mati, 20 frame pemanasan dan 60 terukur per fase. Driver memeriksa jumlah model, duplikat dan jumlah isi tumpukan setelah render. `raw_bytes` mengukur alokasi thread render di antara callback, termasuk pekerjaan game. Skenario 256 tumpukan yang berdempetan sengaja berat pada satu jenis kerja.
- Pilih preset ini untuk memasang target **Adaptive FPS 240** di halaman Frame rate. Nilai target dan pembatas gameplay terpisah. Velow menghormati batas FPS Minecraft yang lebih rendah. Pada 26.3, refresh layar untuk VSync belum bisa dibaca dengan andal. Pilihan lama, termasuk 90 FPS, dipertahankan sampai preset dipilih.
- Saat FPS rendah atau frame lambat berulang, penstabil mengurangi pekerjaan visual yang aktif. Tiga sampel berat berturut-turut menurunkan detail satu tingkat; delapan sampel sehat mengembalikannya. Target 240 bisa membuat perangkat kelas rendah bertahan di detail minimal. Angka itu tidak menjamin hasil 240 FPS.
- FPS Boost mengaktifkan filter lingkungan, model barang, item/XP diam, armor stand kosong, suara berulang tertentu, cuaca, bayangan dan detail jarak jauh. Untuk PvP, opsi penggabungan proyektil, penggabungan minecart/TNT, pengurangan kilatan ledakan, penyembunyian perlengkapan dan penundaan chunk dimatikan. Opsi tersebut tetap tersedia secara manual jika didukung engine.
- Uji dengan rute dan pengaturan Minecraft yang sama. Bandingkan median serta p95/p99 di Monitor setelah memakai Vanilla dan FPS Boost. Pantau frame lambat meskipun FPS rata-rata terlihat tinggi. Untuk pengujian rilis, simpan juga seluruh interval mentah selama minimal 60 detik per fase.

### 1. Kepadatan partikel sebelum objek dibuat

- Hanya daftar partikel lingkungan bawaan yang diizinkan: antara lain asap, portal, hujan/salju dan spora. Partikel mod lain, hit/crit, potion dan petunjuk gameplay di luar daftar tidak masuk filter ini.
- Saat **Ambient particles / Partikel sekitar** aktif, permintaan dengan jenis, sel posisi dan kelompok kecepatan yang sama berbagi satu partikel per tick. Sel berukuran **0,5 blok** pada detail standar dan **1 blok** pada detail ringan/minimal; kecepatan dikelompokkan per **1/32 blok per tick**. Arah berlawanan tetap berbeda.
- Efek dalam radius **empat blok** tidak terkena kepadatan, kuota, atau filter belakang ini. Posisi/kecepatan tidak valid dan benturan indeks tetap mempertahankan efek, bukan menyembunyikan objek yang tidak cocok.
- Indeks tetap **256 slot**, tidak bertambah mengikuti lama bermain, dan direset setiap tick/pergantian sesi. Duplikat tidak menghabiskan kuota sel lain.
- Batas ambient per detail tetap **96 / 56 / 32 per tick**, dengan jarak **24 / 18 / 12 blok**. Filter belakang terpisah; ledakan dan debris punya pengaturan/budget sendiri.

Ini sengaja mengurangi kepadatan visual lingkungan. Tidak mengubah entitas, damage, tick server, fisika, atau paket jaringan. Manfaat terutama di sumber partikel bertumpuk; bukan jaminan untuk dunia yang sepi partikel.

### 2. Mengurangi overhead fitur itu sendiri

- Engine 26.3 keluar sebelum mengambil kamera/menghitung jarak ketika partikel terkait tidak difilter.
- Pemeriksaan visibilitas entitas 26.3 dan lapisan pemain modern memakai hasil boolean langsung, bukan callback pembatalan sementara per pemeriksaan.
- Lookup entitas untuk gear 26.3 dilewati ketika tidak ramai atau opsinya mati. Perhitungan jarak detail blok tidak lagi membuat vektor pusat baru per blok.
- Pelacakan serangan lokal dan pembacaan alat hanya berjalan ketika HUD/peringatannya aktif. HUD non-keystrokes tetap disampel maksimal 5 Hz; bukan setiap frame.

Perubahan ini mengurangi overhead tertentu, bukan klaim bahwa seluruh frame bebas alokasi atau semua PC pasti naik FPS.

### 3. Stabilitas tetap menjadi syarat

Port 1.21.11 memperbaiki descriptor renderer pemain dan memindahkan hook debris ke `ClientWorld`. [Pengujian antrean debris 26.3](debris/world-check.txt) sudah lulus. [Checkpoint d31baaf](jakarta/verification.json) membuktikan dua klien nyata untuk TAB/nametag tanpa relay pada kelima engine. Pacing chunk dan cakupan terrain pada 1.21.11/26.3, grup, late-join, lintas versi dan sinkronisasi kosmetik masih belum lengkap.

## Mengapa efeknya bisa kecil di PC?

Umpan balik pemakaian saat ini: sebagian peningkatan terasa di HP, belum terasa di PC/laptop. Belum ada data terkontrol untuk menyimpulkan penyebab pada perangkat tersebut.

- Banyak optimasi lama hanya bekerja pada item bertumpuk, kerumunan atau lonjakan chunk. Dunia ringan tidak menyediakan banyak pekerjaan yang bisa dilewati.
- FPS yang sudah mencapai cap/VSync bisa tetap sama walau biaya CPU menurun. **Boost** tidak memasang cap gameplay; Mobile 45 FPS dan Battery 30 FPS bertujuan hemat daya.
- Bottleneck shader, pengisian piksel GPU, terrain, mod lain, atau singleplayer/server tidak otomatis teratasi oleh filter partikel/entitas. Tidak ada pengganti meshing/renderer terrain penuh di perubahan ini.
- Optimasi awalnya mati; profil dan toggle harus benar-benar sama saat membandingkan. Preferensi lama tidak ditimpa diam-diam.

## Bukti otomatis yang diperlukan

Build menggunakan satu JAR yang sama untuk lima versi. Selain unit test, interaksi UI, HUD, world dan badge yang sudah ada, driver produksi memeriksa:

1. **64 permintaan asap identik pada enam blok:** 64 diterima saat opsi mati, satu saat aktif.
2. **64 asap pada dua blok dan 64 crit pada enam blok:** semuanya tetap diterima pada kedua keadaan.
3. Benchmark panggilan factory **off → on → on → off**, masing-masing fase **16 burst pemanasan + 48 burst terukur**; satu burst berisi 64 permintaan, budget tick direset sebelum burst. Total **96 sampel terukur per keadaan**.
4. `particle-benchmark.json` menyimpan checksum JAR, versi engine, detail, jumlah diterima, sampel durasi mentah dan alokasi render-thread jika JVM mendukung. Angka alokasi yang tidak didukung bernilai `null`, bukan nol palsu.
5. Gate menolak laporan hilang, JAR berbeda, jumlah/sampel salah, atau data tidak valid. Hasil yang lebih lambat tetap ditampilkan, bukan dihapus.

**Durasi panggilan factory bukan frame-time, waktu GPU, atau hasil perangkat fisik.** Fixture berulang ini tidak mewakili kepadatan acak seluruh dunia. Pengurangan 64 → 1 tidak berarti FPS naik 64×. Hasil terbaru dan kekurangan dicatat di [status pengujian](README.md).

## Hasil terverifikasi: 30 Desember 2026

[Run 52653540232](https://github.com/VelowGaw/VelowClient/actions/runs/52653540232) lulus seluruh lima engine dan gate kandidat. PR head `fb475ba`; commit merge yang diuji `92dbb42`. SHA-256 JAR: `3be07719ef6274155c3370c9d6fddc0b8481105258a0aff07f4b517217a6b2a3`. [Data asli beserta sampel mentah](release-evidence.json).

**Factory asap, opsi mati → aktif; detail ringan, 64 permintaan per burst:**

| Minecraft | Durasi p95 per burst (ms) | Median alokasi per burst (byte) |
| --- | ---: | ---: |
| 1.20.1 | 0,094201 → 0,044607 | 25.600 → 1.912 |
| 1.21.1 | 0,116557 → 0,055394 | 25.600 → 1.912 |
| 1.21.4 | 0,064035 → 0,048091 | 25.600 → 1.912 |
| 1.21.11 | 0,083704 → 0,033696 | 25.600 → 1.912 |
| 26.3 | 0,062565 → 0,032919 | 25.600 → 1.912 |

Kelima engine menerima **64 → 1** asap berulang, sedangkan seluruh asap dekat dan crit dalam fixture tetap diterima. Median alokasi pada burst ini turun **92,53%**—bukan pengurangan RAM total atau kenaikan FPS sebesar itu. Ini pembandingan opsi pada JAR 2.0 yang sama, **bukan benchmark factory 1.6 versus 2.0**.

**Hasil yang tidak boleh disembunyikan: menu 1.6 → kandidat 2.0, runner sama:**

| Minecraft | CPU menu p95 (ms) | Interval frame p95 (ms) |
| --- | ---: | ---: |
| 1.20.1 | 1,335559 → 1,186384 | 16,886269 → 16,867503 |
| 1.21.1 | 1,424947 → 1,575614 | 17,258888 → 17,287473 |
| 1.21.4 | 1,148833 → 1,218036 | 17,234928 → 17,239507 |
| 26.3 | 0,165069 → 0,167983 | 27,386280 → 27,542332 |

CPU p95 menu memburuk pada tiga engine; interval frame hampir sama. Pada skenario `MARKS` 1.21.1, p95 juga memburuk **22,112 → 23,637 ms** walau median membaik. Skenario gameplay tersebut membandingkan toggle off/on pada 2.0, bukan versi lama/baru. Penyebab dan pengulangan pengukuran masih perlu diperiksa; tidak disimpulkan sebagai noise atau sudah diperbaiki. Tidak ada baseline rilis 1.21.11 yang bisa dibandingkan.

Semua angka di atas berasal dari Linux software rendering. Hasil satu run ini mendukung pengurangan pekerjaan pada fixture partikel, **belum membuktikan optimasi sudah maksimal atau peningkatan pada GPU PC/HP fisik**.

## Pengukuran tumpukan di lima versi

[Laporan lengkap dan interval mentah](stacks/five/README.md) · [percobaan awal dan dua kegagalan integrasi](stacks/README.md). Dalam run `52820148775`, p95 saat `STACKS` aktif membaik di kelima versi. p99 naik di 1.21.1 (15,308 → 16,063 ms) dan 26.3 (44,672 → 48,096 ms). Setiap frame terukur menghemat 768 salinan dari 256 tumpukan. Saat profil Boost juga menggabungkan item serupa, penghematan kedua fitur tidak bisa dijumlahkan. Tidak ada perbandingan langsung Boost melawan 1.6 dalam skenario ini.

## Tolok ukur HP dan PC yang masih diperlukan

Gunakan JAR, dunia/rute, resolusi, renderer, Java, mod, jarak render/simulasi dan HUD yang sama. Lakukan pemanasan, lalu **off → on → on → off**, minimal 60 detik per fase. Untuk throughput gunakan cap/VSync yang sama dan tidak membatasi hasil; ukur mode hemat daya secara terpisah.

Ulangi pada area biasa, banyak partikel, kerumunan/item, dan perjalanan memuat chunk. Catat raw frame intervals, median FPS, p50/p95/p99 frame-time, memori dan kondisi suhu/daya. Jangan membuang stall gameplay atau membandingkan resolusi/cap berbeda. Sertakan perangkat/OS/GPU serta pemeriksaan visual, kontrol dan crash. [Syarat rilis lengkap](README.md#hardware-check-needed-before-release).

