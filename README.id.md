<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="Logo VelowClient"></p>
<h1 align="center">VelowClient 2.0</h1>
<p align="center">Optimasi performa · HUD kustom · Utilitas gameplay opsional<br><strong>Dalam pengembangan — belum dirilis</strong><br><a href="README.md">English</a> · <a href="docs/2.0/README.md">Pengujian & kekurangan</a></p>

VelowClient adalah **mod Fabric sisi klien untuk Minecraft Java**, bukan launcher, APK, atau add-on Bedrock. Versi 2.0 menggabungkan optimizer Velow dengan workspace yang terinspirasi FastClient, menggunakan implementasi sendiri serta logo pita, font, warna, dan tema Velow.

![Menu utama VelowClient 2.0 dari uji JAR produksi 26.3](docs/2.0/home.png)

## Yang sudah tersedia

- Budget render, pengelompokan visual entitas/suara, detail adaptif, Monitor frame-time, serta batas FPS gameplay/menu/latar belakang milik Velow.
- Menu utama, kartu modul dengan pencarian, HUD yang dapat digeser/diubah ukurannya, label Indonesia/Inggris, dan akses mouse/sentuh.
- HUD FPS, koordinat, ping, memori, jam, arah, kecepatan, bioma, armor/efek, daftar modul aktif, dan CPS dari klik mouse fisik.
- Auto sprint, toggle sneak, tahan untuk zoom, kamera cedera stabil, sembunyikan boss bar, waktu chat, teks cepat, Auto GG, dan peringatan alat—semuanya opsional.
- Logo Velow di TAB/nametag, letak kiri/kanan terpisah, dan tombol mematikan berbagi tag. Tidak menghubungi layanan akun/telemetri FastClient.

**Belum lengkap:** JAR FastClient yang diberikan berisi **41 modul**. [Checklist penggabungan](docs/2.0/feature-parity.json) mencatat seluruh modul, termasuk fitur/pengaturan yang belum masuk. Build ini **belum boleh disebut gabungan penuh**. Engine baru masih memiliki [kekurangan optimasi/pengujian](docs/2.0/README.md).

## Versi yang ditargetkan

| Minecraft Java | Runtime |
| --- | --- |
| 1.20.1 | Java 17 |
| 1.21.1 · 1.21.4 · 1.21.11 | Java 21 |
| 26.3 | Java 25 |

Satu JAR universal dibangun melalui **GitHub Actions**, memakai Fabric Loader **0.20.1+** dan Fabric API sesuai versi game. Lulus kompilasi bukan jaminan bebas crash. Artifact pengembangan **bukan rilis 2.0**.

**Right Shift** atau tombol **VelowClient** membuka optimizer. **Modul & HUD** membuka utilitas/editor HUD. Modul gameplay awalnya mati; profil performa tidak menyalakan otomatisasi chat. Pengaturan optimizer, tema, dan pilihan tag 1.6 tetap dipertahankan.

## Performa & syarat rilis

Nilai HUD di-cache dan diperbarui maksimal 5 kali/detik; HUD mati melewati proses menggambar. Tidak ada tambahan blur menu atau post-processing dekoratif. Hasil optimasi bergantung pada beban game, renderer, dan perangkat.

**Peningkatan FPS pada HP dan PC/laptop fisik belum terverifikasi.** CI Linux software-rendering tidak menggantikan pengujian perangkat. Rilis ditahan sampai kelengkapan fitur, gameplay lima versi, tag, dan [benchmark perangkat yang sebanding](docs/2.0/README.md#hardware-check-needed-before-release) lulus.

Versi stabil terakhir: [VelowClient 1.6](https://github.com/VelowGaw/VelowClient/releases/tag/v1.6). [Arsip dokumentasi 1.6](docs/1.6/README.md) · [Changelog](CHANGELOG.md).
