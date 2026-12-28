<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="Logo VelowClient"></p>

# VelowClient

Mod performa khusus **Minecraft Java Edition 1.20.1–1.21.4** dengan **Fabric Loader**. VelowClient mengurangi pekerjaan render saat banyak objek bertumpuk, membatasi efek yang jauh dari kamera, dan menyesuaikan detail saat FPS turun. Pasang di sisi klien saja.

**[Unduh JAR](https://github.com/VelowGaw/VelowClient/releases) · [Pilih profil](#profil) · [Cara kerja Optimizer](#optimizer) · [Panduan pengujian](docs/PENGUJIAN.md)**

![Tab Optimizer VelowClient di dalam Minecraft Java](docs/optimizer.png)

## Instalasi

1. Buat profil Minecraft Java dengan [Fabric Loader](https://fabricmc.net/use/installer/) **0.20.1** atau lebih baru. Periksa versi Java pada tabel.
2. Unduh [Fabric API](https://modrinth.com/mod/fabric-api/versions) dan **satu** JAR [VelowClient](https://github.com/VelowGaw/VelowClient/releases) untuk versi Minecraft yang sama. Contoh untuk 1.21.1: `VelowClient-0.2.0+mc1.21.1.jar`. Salin keduanya ke folder `mods` pada profil game. Hapus JAR VelowClient versi lama dari folder itu saat memperbarui.
3. Jalankan profil Fabric. Klik atau ketuk tombol **VelowClient** di kiri atas menu utama atau menu jeda. Saat bermain, **Shift kanan** membuka dan menutup panel. Pintasan bisa diganti di pengaturan kontrol Minecraft.

| Minecraft Java | Java minimum | Fabric API untuk build |
| --- | --- | --- |
| 1.20.1 | 17 | `0.92.13+1.20.1` |
| 1.20.2 | 17 | `0.91.6+1.20.2` |
| 1.20.3 | 17 | `0.91.1+1.20.3` |
| 1.20.4 | 17 | `0.97.3+1.20.4` |
| 1.20.5 | 21 | `0.97.8+1.20.5` |
| 1.20.6 | 21 | `0.100.8+1.20.6` |
| 1.21 | 21 | `0.102.0+1.21` |
| 1.21.1 | 21 | `0.116.19+1.21.1` |
| 1.21.2 | 21 | `0.106.1+1.21.2` |
| 1.21.3 | 21 | `0.114.1+1.21.3` |
| 1.21.4 | 21 | `0.119.4+1.21.4` |

**HP Android:** gunakan launcher Minecraft Java yang mendukung Fabric dan versi Java di atas. Pilih profil game yang benar di launcher sebelum membuka folder `mods`. Ketuk **VelowClient → Profil → HP** (*Profiles → Mobile*). Semua pengaturan dapat diubah dengan mengetuk barisnya. Kompatibilitas bergantung pada launcher, renderer, dan driver perangkat. Minecraft Bedrock, Forge dan NeoForge tidak didukung.

Astralite, OneClient, dan Sodium tidak diperlukan. Untuk pengujian awal, gunakan profil Fabric terpisah tanpa mod lain yang mengatur FPS, partikel, atau jarak render entitas.

## Profil

Mulai dengan **Seimbang** di laptop atau PC. Coba **Boost** untuk area dengan banyak barang dan partikel, atau **Hemat daya** saat menggunakan baterai. **Target adaptif** adalah ambang untuk menyesuaikan detail. **Batas bermain** adalah FPS maksimum yang diizinkan mod. Hasil aktual bergantung pada perangkat dan dunia.

| Profil | Detail awal | Target adaptif | Batas bermain | Menu | Latar belakang |
| --- | --- | ---: | ---: | ---: | ---: |
| Seimbang / Balanced | Standar | 60 | Ikuti game | 45 | 15 |
| Boost | Ringan | 90 | Ikuti game | 60 | 15 |
| Hemat daya / Battery saver | Minimal | 30 | 30 | 30 | 10 |
| HP / Mobile | Ringan | 45 | 45 | 30 | 10 |
| Vanilla | Filter mati | Mati | Ikuti game | Ikuti game | Ikuti game |

Klik baris untuk mengganti nilainya. **Shift kiri + klik** memilih nilai sebelumnya. Memilih profil akan mengganti semua pengaturan VelowClient. Perubahan langsung berlaku dan tersimpan di `config/velowclient.properties`. Pilih **Seimbang** untuk kembali ke setelan awal atau **Vanilla** untuk menonaktifkan semua filter dan pembatas FPS VelowClient. `options.txt` tidak diubah oleh mod.

## Optimizer

Setelah Minecraft memeriksa bidang pandang, VelowClient mengelompokkan objek lebih dari 4 blok dari kamera menurut jenis dan posisi. Misalnya, beberapa batu yang diam di titik yang sama cukup digambar sekali per frame. Batu dan besi tetap digambar terpisah. Posisi, jumlah, tabrakan, dan pengambilan barang tetap ditangani Minecraft.

| Sakelar | Efek |
| --- | --- |
| Barang & XP | Gambar satu perwakilan barang biasa sejenis atau orb XP yang diam di area kecil yang sama. Abaikan barang dengan data khusus. |
| Kereta & TNT | Kelompokkan kereta sejenis tanpa penumpang atau TNT yang hampir diam pada sel ¼ blok. Pisahkan TNT dengan sisa waktu ledak berbeda dan pertahankan kereta dengan blok tampilan khusus. |
| Dudukan zirah | Gabungkan dudukan kosong berukuran sama yang bertumpuk. Pertahankan yang memakai atau memegang barang. |
| Panah & angin | Pada jarak 8 blok ke atas, kelompokkan panah atau muatan angin sejenis yang posisi dan kecepatannya hampir sama. Berlaku untuk jenis yang tersedia pada versi game tersebut. Mati pada profil Seimbang. |
| Suara | Putar satu kali suara blok, cuaca, atau lingkungan Minecraft dengan ID dan kategori yang sama pada blok dan tick yang sama. Kecualikan loop, musik, dan suara relatif terhadap pendengar. |

**Dunia** mengatur awan, teks papan jauh, miniatur dalam spawner, dekorasi jauh, dan partikel lingkungan di belakang kamera. Pada profil Seimbang, awan, miniatur spawner dan dekorasi tidak disaring. Teks papan yang bersinar tetap terlihat.

**Sedang mencari barang dari jauh?** Matikan **Render → Barang jatuh & XP**. Kamu bisa membiarkan **Optimizer → Optimasi barang & XP** aktif untuk mengurangi gambar bertumpuk. Kedua sakelar bekerja terpisah.

## Cara kerja pengaturan otomatis

- **Target adaptif** dipakai untuk memutuskan kapan perlu mengurangi efek. Setelah tiga sampel berurutan di bawah 84% target, detail turun satu tingkat. Setelah delapan sampel berurutan di atas atau sama dengan 97% target, detail naik satu tingkat sampai batas awal profil. Target efektif memperhitungkan batas FPS game, batas bermain VelowClient, dan refresh rate saat VSync aktif.
- **Batas FPS** mengurangi konsumsi daya. VelowClient selalu mengikuti batas yang lebih rendah jika Minecraft sudah membatasi FPS. Menu mencakup menu utama dan jeda. Inventaris atau chat tetap mengikuti batas bermain.
- **Monitor** menyimpan maksimal 30 sampel FPS terakhir saat bermain, kira-kira satu per detik. Angka di bawah grafik menghitung partikel yang dilewati, permintaan render entitas/teks papan/miniatur spawner yang dilewati, dan suara yang diredam selama interval terakhir. Angka ini tidak mengukur waktu GPU. Grafik berhenti selama menu terbuka, game kehilangan fokus, atau saat memuat dunia. Pengaturan baru dan perpindahan dunia mengosongkan grafik.

| Batas efek saat aktif | Standar | Ringan | Minimal |
| --- | ---: | ---: | ---: |
| Jarak partikel lingkungan | 24 blok | 18 blok | 12 blok |
| Partikel lingkungan baru per tick di luar radius 4 blok | 96 | 56 | 32 |
| Jarak barang jatuh dan orb XP | 16 blok | 12 blok | 9 blok |
| Radius tampilan hujan dan salju | 7 blok | 5 blok | 3 blok |
| Jarak bayangan entitas | 12 blok | 8 blok | 5 blok |
| Jarak teks papan biasa | 24 blok | 18 blok | 12 blok |
| Jarak bingkai, lukisan, dan dudukan kosong | 48 blok | 36 blok | 24 blok |

Filter partikel hanya berlaku untuk jenis lingkungan tertentu, seperti asap, spora, dan hujan. Partikel wajib dan efek dekat kamera dibiarkan. Barang bernama khusus dan entitas dengan garis luar tetap terlihat sesuai pengaturan game. Jarak di tabel adalah batas atas. Objek di luar batas bisa hilang dari tampilan sampai kamu mendekat.

VelowClient tidak mengubah logika dunia, interaksi, paket jaringan, atau file mod lain. Tidak ada pengunggahan laporan crash, telemetri, pemutar musik, toko mod, atau fitur otomatisasi permainan.

## Build dan uji

Gunakan JDK 21 dengan Gradle Wrapper bawaan. Contoh untuk Minecraft 1.21.4:

```sh
./gradlew clean build -Pmc=1.21.4
./gradlew runClient -Pmc=1.21.4
```

Ganti nilai `-Pmc` dengan salah satu versi pada tabel. JAR siap dipasang ada di `build/libs/`. Di Windows gunakan `gradlew.bat`. Kode umum ada di `src/main`, sedangkan `src/platform` memisahkan API render, antarmuka, dan data barang antarversi.

[GitHub Actions](https://github.com/VelowGaw/VelowClient/actions/workflows/build.yml) membuat JAR per versi, menjalankan JUnit, lalu menjalankan klien pengembangan dengan Xvfb dan Mesa. Klien uji membuka menu, menyimpan profil, membuat dunia datar, dan membandingkan waktu antar-frame dengan 256 tumpukan barang. Kode uji dunia hanya ikut saat `-Psmoke` aktif. Lihat [panduan pengujian](docs/PENGUJIAN.md) untuk membandingkan FPS pada perangkat sendiri.

## Referensi dan aset

Fokus performa terinspirasi oleh Astralite Client. Susunan menu merujuk pada [OneClient di Modrinth](https://modrinth.com/modpack/oneclient-modpack), [situs Polyfrost](https://www.polyfrost.org/projects/oneclient), dan [repositori OneClient](https://github.com/Polyfrost/OneClient). Implementasi Java, ikon, dan antarmuka VelowClient dibuat mandiri. Proyek ini tidak berafiliasi dengan Astralite atau Polyfrost.

- Font [Outfit Medium](https://github.com/Outfitio/Outfit-Fonts): [SIL Open Font License 1.1](src/main/resources/assets/velowclient/font/ofl.txt).
- Logo dan ikon lokal dapat dibuat ulang dengan `bun tools/artwork.mjs`. Bun tidak diperlukan untuk membangun atau memainkan mod.
- [Gradle Wrapper](https://github.com/gradle/gradle/tree/v8.14.3) mengikuti [lisensi Gradle](gradle/wrapper/LICENSE).
