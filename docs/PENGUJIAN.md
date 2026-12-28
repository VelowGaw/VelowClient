# Menguji VelowClient di perangkat sendiri

Target adaptif 60 atau 90 FPS adalah ambang untuk mengatur detail. FPS yang tercapai tergantung perangkat, resolusi, driver, dan isi dunia.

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
