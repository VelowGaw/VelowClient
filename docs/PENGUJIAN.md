# Menguji VelowClient di perangkat sendiri

Target adaptif 60 atau 90 FPS adalah ambang untuk mengatur detail. FPS yang tercapai tergantung perangkat, resolusi, driver, dan isi dunia.

## Apa yang diperiksa GitHub Actions

Setiap versi menggunakan JAR Fabric API dan pemetaan Yarn masing-masing. `build` menguji pengaturan, perubahan tingkat detail, pencatatan FPS, tabrakan indeks, dan reset filter. Langkah berikutnya menjalankan klien pengembangan Minecraft pada Linux menggunakan Xvfb. Kode pengujian terpisah dari JAR rilis.

1. Buka VelowClient lewat tombol di menu utama. Simpan tangkapan layar tab Optimizer, ubah sakelar, dan periksa apakah profil Hemat daya tersimpan. Uji batas FPS profil HP.
2. Buat dunia datar dengan seed 147. Setelah kamera siap, panggil pemeriksaan render Minecraft untuk 128 entitas batu identik yang diam dan bertumpuk pada jarak 6 blok. Objek ini hanya dipakai sebagai masukan untuk `EntityRenderDispatcher.shouldRender`; entitas tidak dimasukkan ke dunia sehingga tidak digabung oleh simulasi game.
3. Minta `ParticleManager` membuat 128 partikel asap pada jarak 36 blok. Periksa juga satu barang bernama dan satu partikel asap pada jarak 2 blok.
4. Ulangi dengan profil Vanilla dan Boost. Hasil yang diwajibkan adalah 128 → 1 keputusan render barang dan 128 → 0 partikel jauh, sedangkan barang bernama dan asap dekat tetap lolos. Uji juga 8 orb XP, 8 TNT, 8 dudukan zirah kosong, 8 dudukan dengan helm, dan 8 permintaan bunyi blok yang sama. `world-check.txt` dalam artefak berisi hasil yang diamati.
5. Buka VelowClient dari menu jeda, pilih profil HP, tutup panel dan periksa apakah layar kembali ke menu jeda.

### Pengukuran waktu antar-frame

Klien uji menambahkan 256 tumpukan batu di depan kamera pada dunia lokal. Semua tumpukan diam, masing-masing berisi 64 batu, dan hanya ada di sisi klien. Penempatan yang sama persis sengaja dipilih untuk membebani jalur penggambaran benda bertumpuk. Resolusi 720 × 480, jarak render 3 chunk, VSync mati, batas bawaan 260. Pengujian berjalan pada mesin virtual Linux dengan renderer perangkat lunak.

- **A:** profil Vanilla. **B:** pengaturan yang sama dengan satu sakelar aktif, **Optimasi barang & XP**. Urutan A → B → B → A mengurangi pengaruh urutan pengukuran.
- Pada setiap tahap, lewati 15 frame pemanasan dan ukur 30 interval antara dua pemanggilan `WorldRenderEvents.END`. Masing-masing kondisi menghasilkan 60 sampel. Catat jumlah penggambaran yang dilewati selama interval pengukuran.
- `scene.txt` melaporkan median (p50) dan persentil ke-95 (p95) dalam milidetik. Waktu lebih kecil berarti frame selesai lebih cepat. Syarat kelulusan menyangkut jumlah penggambaran yang dilewati, karena waktu pada mesin virtual bervariasi.

Tes ini mengisolasi pekerjaan berulang pada satu adegan padat. Dunia dengan sedikit objek bertumpuk bisa menunjukkan perbedaan kecil. Pengaruh mod lain, pemakaian baterai, dan FPS pada PC atau HP perlu diukur tersendiri.

## Perbandingan yang bisa diulang

1. Buat profil terpisah dengan Fabric API dan VelowClient. Gunakan resolusi, jarak render, FOV, dan konfigurasi Java yang sama pada setiap percobaan. Catat VSync, batas FPS, versi game, dan mod lain yang aktif.
2. Masuk ke dunia uji. Tunggu semua chunk di area itu selesai dimuat. Pilih tempat yang memperlihatkan banyak efek, misalnya desa saat hujan atau area dengan banyak api unggun dan item jatuh. Catat posisi dan arah kamera.
3. Pilih profil **Vanilla**, tutup menu dan biarkan kamera tetap selama 45 detik. Buka **Monitor**. Catat grafik, FPS terakhir, dan jumlah partikel yang dilewati. Angka FPS di pojok atas ketika menu terbuka menunjukkan FPS menu.
4. Ulangi di tempat yang sama dengan **Seimbang** dan **Boost**. Ulangi seluruh urutan setidaknya tiga kali. Jaga kondisi cuaca dan jumlah entitas tetap serupa. Beri jeda jika perangkat memanas.
5. Bandingkan juga kelancaran saat kamera berputar dan perubahan visual ketika mendekati item. Jika perbedaan kecil, periksa apakah VSync atau batas FPS lain sudah aktif. Untuk mengukur *frame time* dan 1% low gunakan alat pengukur tersendiri; grafik internal mengambil sampel FPS per detik.

| Perangkat / versi | Skenario | Profil | FPS | Efek yang hilang / catatan |
| --- | --- | --- | ---: | --- |
| | | Vanilla | | |
| | | Seimbang | | |
| | | Boost | | |

## Pemeriksaan fungsi

- Buka dari menu utama, menu jeda, dan tombol kontrol. Pastikan Esc kembali ke layar sebelumnya. Uji dengan skala GUI kecil dan besar.
- Ubah satu sakelar, tutup game, lalu buka lagi. Periksa pengaturannya tersimpan. Ganti bahasa antara Indonesia dan Inggris.
- Bandingkan jarak render orb XP, barang jatuh biasa, serta barang dengan nama khusus atau garis luar. Pastikan interaksi dan pengambilan barang tetap normal.
- Uji efek partikel pada jarak dekat, radius hujan, serta bayangan. Matikan setiap filter secara terpisah untuk membandingkan dengan tampilan awal.
- Pastikan batas latar belakang dilepas saat kembali fokus, dan batas bermain tetap menghormati batas FPS bawaan yang lebih rendah.
- Jika memakai launcher Android, catat nama launcher, renderer dan versi Java. Uji setiap kombinasi mod tambahan secara terpisah sebelum memakainya pada profil utama.
