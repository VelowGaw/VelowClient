# VelowClient 1.5 — UI lebih rapi, skala mandiri, dan Minecraft 26.3

**Satu JAR Fabric untuk Minecraft Java 1.20.1, 1.21.1, 1.21.4 dan 26.3.** Versi 26.3 kini berada di JAR universal yang sama, bukan unduhan development terpisah. Fabric Loader memilih engine yang sesuai versi game.

**Pembaruan UI pada rilis yang sama:** font diganti, panel awal lebih kecil dan skala menu sekarang mandiri. Tetap **1.5**, bukan 1.6. Jika sudah memakai 1.5 sebelumnya, unduh ulang `VelowClient-1.5.jar` dan ganti JAR lama; nama file tetap sama, checksum berubah.

## Unduhan dan persyaratan

Unduh **`VelowClient-1.5.jar`** pada bagian Assets. Gunakan **Fabric Loader 0.20.1+**, **Fabric API yang sesuai versi Minecraft**, dan runtime berikut:

| Minecraft Java | Runtime |
| --- | --- |
| 1.20.1 | Java 17 |
| 1.21.1 / 1.21.4 | Java 21 |
| 26.3 | Java 25 |

**PC/laptop:** Minecraft Java dengan Fabric. **HP Android:** launcher Minecraft Java yang mendukung Fabric, runtime dan renderer versi tersebut; 26.3 secara khusus memerlukan dukungan SDL/Java 25. Ini **bukan APK mandiri**; **Bedrock dan iOS tidak didukung**. Dukungan perangkat fisik tidak boleh disimpulkan dari screenshot CI.

## Perubahan UI

| Elemen | Spesifikasi |
| --- | --- |
| Background | `#121417` |
| Sidebar dan kartu | `#181B20` |
| Border/divider 1px | `#262B33` |
| Judul | `#F1F5F9` |
| Deskripsi | `#94A3B8` |
| Aksen biru kalem | `#5E81AC` |
| Judul menu/nama fitur | IBM Plex Sans Medium 500 |
| Deskripsi | IBM Plex Sans Regular 400 |
| FPS, persentase ukuran dan versi | Geist Mono Medium 500 |

- Search settings di kiri badge **FPS aktual**; angka tidak dipaksa menjadi 55 FPS. Pada panel sempit, search/FPS pindah ke baris di bawah judul agar tidak bertumpuk.
- Pencarian mencakup nama dan deskripsi fitur lintas halaman, mengikuti bahasa Inggris/Indonesia game. Semua kata harus cocok, tanpa membedakan huruf besar/kecil. Backspace menghapus, Escape membersihkan, Enter keluar dari fokus pencarian.
- Sidebar berlabel PERFORMANCE/SYSTEM, serta kotak versi Minecraft dan profil aktif dengan indikator hijau. Tampilan ringkas memakai dua baris status.
- Panel awal lebih ringkas, teks sejajar dan kartu lebih rapat; ikon berulang, nomor urut serta kotak status ganda dihilangkan. Teks status toggle mengikuti bahasa game. Kontrol native yang belum tersedia tetap ditandai N/A.
- **− / persentase / +** di sidebar mengatur ukuran UI **60–160% per 10%**. Ketuk persentase untuk kembali ke **100%**. Ukuran tersimpan sebagai `UI_SCALE` pada `config/velowclient-ui.properties`, terpisah dari GUI scale Minecraft dan profil performa. Mengubah ukuran panel tidak mengubah ukuran HUD/inventaris; pada jendela sangat kecil panel menyesuaikan batas agar kontrol tetap terjangkau.
- Footer menambahkan **Reset Defaults** sejajar status penyimpanan lokal. Reset memulihkan performa Vanilla, tampilan Slate dan ukuran UI 100%, **tanpa mengaktifkan kembali berbagi badge** atau mengubah posisi logo.
- Sidebar ringkas dilebarkan agar label tidak melewati divider. Tooltip memiliki jeda singkat agar tidak langsung menutupi kontrol.
- Delapan tema, menu effects, reduced motion dan pilihan tersimpan dipertahankan. Font dibundel untuk offline dengan lisensi OFL; tidak ada pengunduhan font atau shader menu tambahan.

## Pratinjau UI terbaru

Screenshot asli dari JAR yang diuji, bukan mockup. Font IBM Plex Sans, panel ringkas dan kontrol ukuran **− / 100% / +** terlihat di bawah.

![Optimizer VelowClient 1.5 dengan font dan skala mandiri terbaru](https://raw.githubusercontent.com/VelowGaw/VelowClient/main/docs/1.5/optimizer.png)

[Galeri terbaru dan perbandingan GUI scale 1/3](https://github.com/VelowGaw/VelowClient/blob/main/docs/1.5/README.md). Pengujian memakai Linux software rendering, bukan bukti uji perangkat Android fisik.

## Instalasi / upgrade dan kontrol

1. Pasang Fabric Loader dan Fabric API untuk versi Minecraft yang didukung.
2. Hapus JAR VelowClient lama dari folder `mods` instance, lalu masukkan **`VelowClient-1.5.jar`**. Jangan memasang engine individual, CI smoke driver, atau paket `Source code` sebagai mod.
3. Jalankan Fabric. **Right Shift** membuka/menutup panel; atau klik/ketuk **VelowClient** pada layar judul/pause. Tombol **×** kembali ke layar sebelumnya.
4. Halaman panjang dapat digulir dengan roda mouse atau tombol gulir di layar. HP tidak memerlukan tombol fisik Right Shift untuk mengakses panel; pencarian memakai fasilitas keyboard/input teks launcher.
   Gunakan **− / persentase / +** di atas status sidebar untuk memperkecil atau memperbesar UI tanpa mengubah GUI scale game.
5. Pilih profil atau aktifkan fitur satu per satu. Profil **Mobile**: gameplay 45 FPS, menu 30, background 10. Profil ini tidak dipaksakan berdasarkan OS.

File `velowclient.properties` dan `velowclient-ui.properties` tetap dipakai. Optimisasi/pembatas FPS default off; hanya badge default on untuk instalasi baru. Pilihan badge yang sudah off tetap off saat upgrade atau Reset Defaults. Mematikan badge menghentikan tampilan dan berbagi penanda. Penanda dapat diamati/difilter server dan bukan bukti identitas.

## Batasan 26.3 — baca sebelum memasang

- UI native, rendering/coalescing item/XP, ambient particles, filter dunia/detail, detail pemain, badge langsung dan pembatas frame tersedia.
- **Chunk pacing dan block debris belum diimplementasikan** pada 26.3, sehingga ditandai **N/A** dan tidak bisa diaktifkan lewat UI. Pilihan tersimpan tidak diubah hanya karena membuka panel pada versi itu.
- **Relay server 26.3 belum tersedia.** Discovery langsung ada, tetapi pengujian native belum membuktikan dua client multiplayer independen.
- Filter spawner native meniadakan hasil rendering block entity; hook 1.20/1.21 hanya mengintersep renderer miniatur. Simulasi dunia tidak diubah.
- Pengujian native memeriksa Java 25, pemilihan engine, UI/search/reset, layout ringkas, semua tema, pembuatan dunia, item berulang serta partikel dekat/jauh. Ini **bukan** bukti cakupan terrain/debris, benchmark ABBA, atau multiplayer yang setara dengan engine lama.

## Hasil pengujian

[GitHub Actions run 52571270705](https://github.com/VelowGaw/VelowClient/actions/runs/52571270705) lulus seluruh job dan gate `release-candidate`, memakai **JAR universal yang sama** pada keempat versi. Tes UI juga memeriksa tombol ukuran/reset, penyimpanan ukuran dan klik pada GUI scale **1 serta 3**.

| Minecraft | Java | Tes JUnit lulus | Screenshot | Client peer independen |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 17 | 48 | 17 | 2 |
| 1.21.1 | 21 | 48 | 17 | 2 |
| 1.21.4 | 21 | 48 | 17 | 2 |
| 26.3 | 25 | 48 | 13 | 0 |

Total **192 tes Java dan 64 screenshot wajib**, ditambah capture perbandingan GUI scale. **25 tes Python** juga lulus normal dan dengan assertions dimatikan, termasuk metadata font 400/500/500, label persen, matriks rilis lengkap, resource/lisensi, generator UI dan bukti per engine. Tiga engine lama tetap melewati pengujian dua client tanpa relay, frame-time ABBA, FIFO upload dan delapan perpindahan chunk.

**CI menggunakan Linux software rendering. Windows/macOS, GPU PC/laptop fisik dan launcher Android nyata masih perlu pengujian perangkat. Tidak ada janji kenaikan FPS universal.**

### Aset dan checksum

- `VelowClient-1.5.jar` — satu-satunya JAR mod yang perlu dipasang, bersama Fabric API.
- `jar.sha256` — verifikasi dengan `sha256sum -c jar.sha256` pada folder unduhan.
- `release-evidence.json` — commit kode yang diuji, URL CI, checksum dan cakupan tiap engine. Perubahan repository sesudah build teruji hanya dokumentasi/screenshot; JAR yang diunggah adalah kandidat yang sudah melewati gate, bukan hasil build ulang.

SHA-256 JAR:

```text
92647b52b5bdb677931a79781e9a29bf48f2c36e2ddd8365bac3123527e1eecc
```

[Panduan Bahasa Indonesia](https://github.com/VelowGaw/VelowClient/blob/main/README.id.md) · [English README](https://github.com/VelowGaw/VelowClient/blob/main/README.md) · [Galeri screenshot asli](https://github.com/VelowGaw/VelowClient/blob/main/docs/1.5/README.md) · [Changelog](https://github.com/VelowGaw/VelowClient/blob/main/CHANGELOG.md)

Font menu memakai SIL OFL 1.1: [IBM Plex Sans](https://github.com/IBM/plex) dan [Geist Mono](https://github.com/vercel/geist-font/tree/main/fonts/GeistMono/ttf). Lisensi ikut dibundel; font Jakarta/Outfit tetap disimpan beserta lisensinya. Rilis versi sebelumnya tetap tersedia. Untuk rollback, gunakan cadangan JAR lama yang kompatibel; simpan cadangan konfigurasi jika ingin memulihkan pilihan persis sebelumnya.
