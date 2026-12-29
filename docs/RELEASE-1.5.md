# VelowClient 1.5 — UI charcoal, akses PC/HP, dan Minecraft 26.3

**Satu JAR Fabric untuk Minecraft Java 1.20.1, 1.21.1, 1.21.4 dan 26.3.** Versi 26.3 kini berada di JAR universal yang sama, bukan unduhan development terpisah. Fabric Loader memilih engine yang sesuai versi game.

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
| Judul menu/nama fitur | Plus Jakarta Sans SemiBold 600 |
| Deskripsi | Plus Jakarta Sans Regular 400 |
| FPS, nomor kartu dan versi | Geist Mono Medium 500 |

- Search settings di kiri badge **FPS aktual**; angka tidak dipaksa menjadi 55 FPS. Pada GUI kecil, search/FPS pindah ke baris di bawah judul agar tidak bertumpuk.
- Pencarian mencakup nama dan deskripsi fitur lintas halaman, mengikuti bahasa Inggris/Indonesia game. Semua kata harus cocok, tanpa membedakan huruf besar/kecil. Backspace menghapus, Escape membersihkan, Enter keluar dari fokus pencarian.
- Sidebar berlabel PERFORMANCE/SYSTEM, serta kotak versi Minecraft dan profil aktif dengan indikator hijau. Tampilan ringkas memakai dua baris status.
- Setiap kartu fitur memiliki ikon redup, border tipis, nomor urut pada tampilan lebar, dan badge OFF/ON di kiri toggle. Kontrol native yang belum tersedia ditandai N/A.
- Footer menambahkan **Reset Defaults** sejajar status penyimpanan lokal. Reset memulihkan performa Vanilla dan tampilan Slate, **tanpa mengaktifkan kembali berbagi badge** atau mengubah posisi logo.
- Sidebar ringkas dilebarkan agar label tidak melewati divider. Tooltip memiliki jeda singkat agar tidak langsung menutupi kontrol.
- Delapan tema, menu effects, reduced motion dan pilihan tersimpan dipertahankan. Font dibundel untuk offline dengan lisensi OFL; tidak ada pengunduhan font atau shader menu tambahan.

## Instalasi / upgrade dan kontrol

1. Pasang Fabric Loader dan Fabric API untuk versi Minecraft yang didukung.
2. Hapus JAR VelowClient lama dari folder `mods` instance, lalu masukkan **`VelowClient-1.5.jar`**. Jangan memasang engine individual, CI smoke driver, atau paket `Source code` sebagai mod.
3. Jalankan Fabric. **Right Shift** membuka/menutup panel; atau klik/ketuk **VelowClient** pada layar judul/pause. Tombol **×** kembali ke layar sebelumnya.
4. Halaman panjang dapat digulir dengan roda mouse atau tombol gulir di layar. HP tidak memerlukan tombol fisik Right Shift untuk mengakses panel; pencarian memakai fasilitas keyboard/input teks launcher.
5. Pilih profil atau aktifkan fitur satu per satu. Profil **Mobile**: gameplay 45 FPS, menu 30, background 10. Profil ini tidak dipaksakan berdasarkan OS.

File `velowclient.properties` dan `velowclient-ui.properties` tetap dipakai. Optimisasi/pembatas FPS default off; hanya badge default on untuk instalasi baru. Pilihan badge yang sudah off tetap off saat upgrade atau Reset Defaults. Mematikan badge menghentikan tampilan dan berbagi penanda. Penanda dapat diamati/difilter server dan bukan bukti identitas.

## Batasan 26.3 — baca sebelum memasang

- UI native, rendering/coalescing item/XP, ambient particles, filter dunia/detail, detail pemain, badge langsung dan pembatas frame tersedia.
- **Chunk pacing dan block debris belum diimplementasikan** pada 26.3, sehingga ditandai **N/A** dan tidak bisa diaktifkan lewat UI. Pilihan tersimpan tidak diubah hanya karena membuka panel pada versi itu.
- **Relay server 26.3 belum tersedia.** Discovery langsung ada, tetapi pengujian native belum membuktikan dua client multiplayer independen.
- Filter spawner native meniadakan hasil rendering block entity; hook 1.20/1.21 hanya mengintersep renderer miniatur. Simulasi dunia tidak diubah.
- Pengujian native memeriksa Java 25, pemilihan engine, UI/search/reset, layout ringkas, semua tema, pembuatan dunia, item berulang serta partikel dekat/jauh. Ini **bukan** bukti cakupan terrain/debris, benchmark ABBA, atau multiplayer yang setara dengan engine lama.

## Hasil pengujian

[GitHub Actions run 52552834184](https://github.com/VelowGaw/VelowClient/actions/runs/52552834184) lulus seluruh job dan gate `release-candidate`, memakai **JAR universal yang sama** pada keempat versi.

| Minecraft | Java | Tes JUnit lulus | Screenshot | Client peer independen |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 17 | 38 | 17 | 2 |
| 1.21.1 | 21 | 38 | 17 | 2 |
| 1.21.4 | 21 | 38 | 17 | 2 |
| 26.3 | 25 | 38 | 13 | 0 |

Total **152 tes Java dan 64 screenshot**. **24 tes Python** juga lulus normal dan dengan assertions dimatikan, termasuk metadata font 400/600/500, matriks rilis lengkap, resource/lisensi, generator UI dan bukti per engine. Tiga engine lama tetap melewati pengujian dua client tanpa relay, frame-time ABBA, FIFO upload dan delapan perpindahan chunk.

**CI menggunakan Linux software rendering. Windows/macOS, GPU PC/laptop fisik dan launcher Android nyata masih perlu pengujian perangkat. Tidak ada janji kenaikan FPS universal.**

### Aset dan checksum

- `VelowClient-1.5.jar` — satu-satunya JAR mod yang perlu dipasang, bersama Fabric API.
- `jar.sha256` — verifikasi dengan `sha256sum -c jar.sha256` pada folder unduhan.
- `release-evidence.json` — commit kode yang diuji, URL CI, checksum dan cakupan tiap engine. Commit kode teruji: `52b4679adcf7723909ce2a73cb713bc01348f679`; perubahan sesudahnya hanya dokumentasi/screenshot.

SHA-256 JAR:

```text
82c83eec4425c0f0186edc88bfbd47491eb110bef3a82baf8645b01c6ee3bd3c
```

[Panduan Bahasa Indonesia](https://github.com/VelowGaw/VelowClient/blob/main/README.id.md) · [English README](https://github.com/VelowGaw/VelowClient/blob/main/README.md) · [Galeri screenshot asli](https://github.com/VelowGaw/VelowClient/blob/main/docs/1.5/README.md) · [Changelog](https://github.com/VelowGaw/VelowClient/blob/main/CHANGELOG.md)

Font baru memakai SIL OFL 1.1: [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans/tree/master/fonts/ttf) dan [Geist Mono](https://github.com/vercel/geist-font/tree/main/fonts/GeistMono/ttf). Lisensi ikut dibundel; font lama tetap disimpan beserta lisensinya. Rilis lama tetap tersedia. Untuk rollback, ganti JAR dengan versi lama yang kompatibel; simpan cadangan konfigurasi jika ingin memulihkan pilihan persis sebelumnya.
