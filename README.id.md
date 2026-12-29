<p align="center"><img src="src/main/resources/assets/velowclient/icon.png" width="76" alt="Logo VelowClient"></p>
<h1 align="center">VelowClient 1.5</h1>
<p align="center">Pengaturan rendering dan frame rate Minecraft Java, dengan UI dark mode yang kalem.<br>Satu JAR Fabric untuk <strong>1.20.1 · 1.21.1 · 1.21.4 · 26.3</strong></p>
<p align="center"><a href="https://github.com/VelowGaw/VelowClient/releases/download/v1.5/VelowClient-1.5.jar"><strong>Unduh VelowClient-1.5.jar</strong></a> · <a href="docs/RELEASE-1.5.md">Catatan rilis</a> · <a href="CHANGELOG.md">Changelog</a> · <a href="README.md">English</a></p>

![UI Optimizer VelowClient 1.5 pada Minecraft 1.21.4](docs/1.5/optimizer.png)

> **Pengembangan 1.6 belum dirilis:** batching/cache menu dan diagnostik frame-time sedang diuji. Belum ada bukti drop FPS vivo Y21 sudah teratasi. [Metode pengujian dan batasannya](docs/PERFORMANCE-1.6.md).

## Yang baru di 1.5

**Pembaruan UI 1.5:** rilis v1.5 diperbarui di tempat dengan font, layout ringkas dan ukuran UI mandiri di bawah. Jika sudah memasang build 1.5 sebelumnya, unduh ulang JAR dan ganti file lama. Nomor versi tetap **1.5**, bukan 1.6.

- **26.3 masuk ke JAR universal**, bukan unduhan development terpisah. Loader memilih engine sesuai versi Minecraft.
- UI charcoal minimalis: background `#121417`, sidebar/kartu `#181B20`, border/divider 1px `#262B33`, judul `#F1F5F9`, deskripsi `#94A3B8`, aksen biru kalem `#5E81AC`.
- **IBM Plex Sans Medium 500** untuk judul/nama fitur dan **Regular 400** untuk deskripsi, menggantikan font Jakarta yang lebih bulat. **Geist Mono 500** untuk FPS, persentase ukuran dan versi. Font dibundel untuk penggunaan offline dengan lisensi OFL.
- Pencarian pengaturan di sebelah kiri FPS **langsung dari game**, bukan angka 55 FPS buatan. Pada layar ringkas, pencarian/FPS pindah ke baris bawah judul.
- Panel awal lebih kecil, teks rata sejajar dan kartu lebih rapat. Ikon berulang, nomor kartu dan kotak status ganda dihilangkan; kategori PERFORMANCE/SYSTEM, status versi/profil dan indikator toggle tetap jelas.
- **Ukuran UI terpisah dari GUI scale Minecraft.** Tombol **− / persentase / +** di sidebar mengatur 60–160% per 10%. Ketuk persentase untuk kembali ke 100%. Pilihan tersimpan di `UI_SCALE` pada `config/velowclient-ui.properties`; profil performa tidak mengubahnya. Jendela sangat kecil menyesuaikan batas ukuran agar kontrol tetap terjangkau.
- **Reset Defaults** di footer. Mengembalikan performa ke Vanilla, tampilan ke Slate dan ukuran UI ke 100%, tanpa mengaktifkan kembali berbagi badge atau mengubah posisi logo.
- Tombol **VelowClient** pada layar judul/pause untuk klik atau sentuh; × untuk kembali. Halaman panjang memiliki tombol gulir di layar. Delapan tema, reduced motion dan pilihan tersimpan tetap tersedia.

## Perangkat dan versi

| Minecraft Java | Runtime | Perangkat |
| --- | --- | --- |
| 1.20.1 | Java 17 | PC/laptop atau launcher Java Android yang kompatibel |
| 1.21.1 / 1.21.4 | Java 21 | PC/laptop atau launcher Java Android yang kompatibel |
| 26.3 | Java 25 | Memerlukan dukungan versi 26.3, SDL dan renderer dari game/launcher |

Ini **mod Minecraft Java/Fabric**, bukan APK mandiri. **Bedrock dan iOS tidak didukung.** Tidak semua launcher HP menyediakan runtime dan renderer yang diperlukan, terutama untuk 26.3. Pengujian otomatis memakai Linux software rendering; perangkat Android nyata, Windows/macOS serta GPU PC/laptop fisik belum diverifikasi.

## Cara memasang atau memperbarui

1. Pasang Minecraft Java versi yang didukung dengan **Fabric Loader 0.20.1+** dan runtime pada tabel.
2. Unduh **`VelowClient-1.5.jar`** dari [rilis v1.5](https://github.com/VelowGaw/VelowClient/releases/tag/v1.5), bukan `Source code`, engine individual atau mod driver pengujian.
3. Masukkan JAR itu dan **Fabric API yang sesuai versi Minecraft** ke folder `mods` instance yang sama. Hapus JAR VelowClient lama agar tidak terpasang ganda.
4. Jalankan profil Fabric. **PC/laptop:** tekan Right Shift atau klik VelowClient pada layar judul/pause. **HP:** ketuk tombol VelowClient pada layar judul/pause; tombol fisik Right Shift tidak diperlukan untuk membuka atau menutup panel.
5. Pilih profil atau atur fitur satu per satu. Profil **Mobile** membatasi gameplay 45 FPS, menu 30 dan background 10; tidak dipaksakan otomatis. Pencarian memakai fasilitas input teks/keyboard launcher.

## Pilihan aman saat upgrade

Optimisasi dan pembatas FPS mulai **off**; badge adalah satu-satunya pilihan default **on**. File `velowclient.properties` dan `velowclient-ui.properties` tetap dipakai. Pilihan badge yang sudah off tetap off setelah upgrade maupun Reset Defaults. Pengaturan tampilan terpisah dari profil performa.

Badge bukan verifikasi identitas. Penanda dapat diamati server/pemain dan bisa difilter server. Mematikan **Players → VelowClient badges** menyembunyikan logo sekaligus menghentikan berbagi penanda.

## Batasan khusus 26.3

- **Chunk pacing dan block debris belum diimplementasikan**: tertulis N/A dan tidak dapat diaktifkan di UI native. Jangan menganggap semua fitur sudah setara dengan 1.20/1.21.
- Discovery badge langsung tersedia; **relay server 26.3 belum tersedia**. Pengujian native belum mencakup dua client multiplayer independen atau benchmark terrain ABBA.
- Filter spawner native menyembunyikan hasil rendering block entity, bukan hanya hook miniatur seperti engine lama. Simulasi dunia tidak diubah.

## Bukti pengujian dan unduhan

[Build terverifikasi](https://github.com/VelowGaw/VelowClient/actions/runs/52571270705): **192 tes Java**, 25 tes Python yang dijalankan normal dan dengan assertions dimatikan, serta **64 screenshot wajib dalam game**, ditambah capture perbandingan GUI scale. Keempat versi memakai JAR universal yang sama. Tes UI memeriksa resize, penyimpanan/reset ukuran dan klik pada GUI scale 1/3. Tiga engine lama juga lolos pemeriksaan terrain, benchmark berpasangan dan dua client tanpa relay; cakupan 26.3 adalah smoke test UI/dunia/item/partikel.

- [Galeri screenshot asli dan rincian cakupan](docs/1.5/README.md)
- [Bukti JSON](docs/1.5/release-evidence.json) · [Checksum SHA-256](docs/1.5/jar.sha256)
- [Catatan rilis lengkap dan aset unduhan](https://github.com/VelowGaw/VelowClient/releases/tag/v1.5)

Hasil CI bukan janji kenaikan FPS pada semua perangkat. SHA-256 JAR:

```text
92647b52b5bdb677931a79781e9a29bf48f2c36e2ddd8365bac3123527e1eecc
```
