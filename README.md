<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="Logo VelowClient"></p>

# VelowClient

Mod performa untuk **Minecraft Java Edition · Fabric · 1.21.2 / 1.21.3 / 1.21.4**. VelowClient mengurangi beban render efek di sekitar kamera saat FPS turun dan mengembalikan detail secara bertahap saat FPS stabil. Semua pengaturan tersimpan di perangkat.

## Instalasi

1. Gunakan Java 21, Fabric Loader **0.16.14** atau lebih baru, dan [Fabric API](https://modrinth.com/mod/fabric-api) untuk versi Minecraft yang sama.
2. Unduh **satu** JAR dari [Releases](https://github.com/VelowGaw/VelowClient/releases) sesuai versi Minecraft. Salin ke folder `mods` pada profil game. Untuk build pengembangan, buka [Actions](https://github.com/VelowGaw/VelowClient/actions/workflows/build.yml) dan ekstrak JAR dari artefak versi pilihan.
3. Jalankan Minecraft. Pilih **VelowClient** di kiri atas menu utama atau menu jeda. Di dalam dunia, tekan **Shift kanan**. Tombol bisa diganti di pengaturan kontrol Minecraft.

VelowClient hanya dipasang di sisi klien. Astralite, OneClient, dan Sodium tidak diperlukan. Untuk pengujian awal, gunakan profil Fabric terpisah tanpa mod lain yang mengatur FPS, partikel, atau jarak render entitas.

## Profil

| Profil | Detail awal | Target adaptif | Batas bermain | Menu | Latar belakang |
| --- | --- | ---: | ---: | ---: | ---: |
| Seimbang / Balanced | Standar | 60 | Ikuti game | 45 | 15 |
| Boost | Ringan | 90 | Ikuti game | 60 | 15 |
| Hemat daya / Battery saver | Minimal | 30 | 30 | 30 | 10 |
| Vanilla | Filter mati | Mati | Ikuti game | Ikuti game | Ikuti game |

Klik baris untuk mengganti nilainya. **Shift kiri + klik** memilih nilai sebelumnya. Memilih profil akan mengganti semua pengaturan VelowClient. Perubahan langsung berlaku dan tersimpan di `config/velowclient.properties`. Pilih **Seimbang** untuk kembali ke setelan awal atau **Vanilla** untuk menonaktifkan semua filter dan pembatas FPS VelowClient. `options.txt` tidak diubah oleh mod.

## Cara kerjanya

- **Target adaptif** dipakai untuk memutuskan kapan perlu mengurangi efek. Setelah tiga sampel berurutan di bawah 84% target, detail turun satu tingkat. Setelah delapan sampel berurutan di atas atau sama dengan 97% target, detail naik satu tingkat sampai batas awal profil. Target efektif memperhitungkan batas FPS game, batas bermain VelowClient, dan refresh rate saat VSync aktif.
- **Batas FPS** mengurangi konsumsi daya. VelowClient selalu mengikuti batas yang lebih rendah jika Minecraft sudah membatasi FPS. Menu mencakup menu utama dan jeda. Inventaris atau chat tetap mengikuti batas bermain.
- **Monitor** menyimpan maksimal 30 sampel FPS terakhir saat bermain, kira-kira satu per detik. Grafik berhenti selama menu terbuka, game kehilangan fokus, atau saat memuat dunia. Pengaturan baru dan perpindahan dunia mengosongkan grafik.

| Batas efek saat aktif | Standar | Ringan | Minimal |
| --- | ---: | ---: | ---: |
| Jarak partikel lingkungan | 24 blok | 18 blok | 12 blok |
| Partikel lingkungan baru per tick di luar radius 4 blok | 96 | 56 | 32 |
| Jarak barang jatuh dan orb XP | 16 blok | 12 blok | 9 blok |
| Radius tampilan hujan dan salju | 7 blok | 5 blok | 3 blok |
| Jarak bayangan entitas | 12 blok | 8 blok | 5 blok |

Filter partikel hanya berlaku untuk jenis lingkungan tertentu, seperti asap, spora, dan hujan. Partikel wajib dan efek dekat kamera dibiarkan. Barang bernama khusus dan entitas dengan garis luar tetap terlihat sesuai pengaturan game. Jarak di tabel adalah batas atas. Barang jauh dapat hilang dari tampilan hingga kamu mendekat. Matikan **Barang jatuh & XP** bila sedang mencari barang dari jauh.

VelowClient tidak mengubah logika dunia, interaksi, paket jaringan, atau file mod lain. Tidak ada pengunggahan laporan crash, telemetri, pemutar musik, toko mod, atau fitur otomatisasi permainan.

## Build dan uji

Gunakan JDK 21 dengan Gradle Wrapper bawaan. Contoh untuk Minecraft 1.21.4:

```sh
./gradlew clean build -Pmc=1.21.4
./gradlew runClient -Pmc=1.21.4
```

Ganti nilai `-Pmc` dengan `1.21.2` atau `1.21.3` untuk versi lain. JAR siap dipasang ada di `build/libs/`. Di Windows gunakan `gradlew.bat`.

CI membuat JAR per versi, menguji pengaturan dan algoritma, lalu membuka layar pengaturan di klien pengembangan dengan Xvfb dan Mesa. Kode pengujian layar hanya ikut saat `-Psmoke` aktif. Lihat [panduan pengujian](docs/PENGUJIAN.md) untuk membandingkan FPS pada perangkat sendiri.

## Referensi dan aset

Fokus performa terinspirasi oleh Astralite Client. Susunan menu merujuk pada [OneClient di Modrinth](https://modrinth.com/modpack/oneclient-modpack), [situs Polyfrost](https://www.polyfrost.org/projects/oneclient), dan [repositori OneClient](https://github.com/Polyfrost/OneClient). Implementasi Java, ikon, dan antarmuka VelowClient dibuat mandiri. Proyek ini tidak berafiliasi dengan Astralite atau Polyfrost.

- Font [Outfit Medium](https://github.com/Outfitio/Outfit-Fonts): [SIL Open Font License 1.1](src/main/resources/assets/velowclient/font/ofl.txt).
- Logo dan ikon lokal dapat dibuat ulang dengan `bun tools/artwork.mjs`. Bun tidak diperlukan untuk membangun atau memainkan mod.
- [Gradle Wrapper](https://github.com/gradle/gradle/tree/v8.14.3) mengikuti [lisensi Gradle](gradle/wrapper/LICENSE).
