# Optimasi 2.0: perubahan, pengukuran, batas

**Tujuan:** mengurangi pekerjaan CPU, pembuatan objek, dan visual berulang pada HP maupun PC/laptop. Bukan sekadar menurunkan batas FPS. Versi 2.0 masih dalam pengembangan; belum ada benchmark perangkat fisik yang membuktikan besarnya peningkatan.

## Perubahan yang benar-benar dikerjakan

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

Port 1.21.11 memperbaiki descriptor renderer pemain dan memindahkan hook debris ke `ClientWorld`, mengikuti pemilik metode yang sebenarnya. Pacing chunk belum diimplementasikan untuk 1.21.11/26.3; debris 26.3 dan pengujian peer/terrain engine baru tetap dicatat sebagai kekurangan. Fitur yang belum ada tidak dihitung sebagai optimasi aktif.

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

## Tolok ukur HP dan PC yang masih diperlukan

Gunakan JAR, dunia/rute, resolusi, renderer, Java, mod, jarak render/simulasi dan HUD yang sama. Lakukan pemanasan, lalu **off → on → on → off**, minimal 60 detik per fase. Untuk throughput gunakan cap/VSync yang sama dan tidak membatasi hasil; ukur mode hemat daya secara terpisah.

Ulangi pada area biasa, banyak partikel, kerumunan/item, dan perjalanan memuat chunk. Catat raw frame intervals, median FPS, p50/p95/p99 frame-time, memori dan kondisi suhu/daya. Jangan membuang stall gameplay atau membandingkan resolusi/cap berbeda. Sertakan perangkat/OS/GPU serta pemeriksaan visual, kontrol dan crash. [Syarat rilis lengkap](README.md#hardware-check-needed-before-release).
