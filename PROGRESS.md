# VelowClient 2.0 — lanjut dari sini

Branch `feat/velowclient-2.0` · [PR #3](https://github.com/VelowGaw/VelowClient/pull/3) · 31 Desember 2026 · **belum dirilis**

1. Baca [AGENTS.md](AGENTS.md), [handoff](docs/2.0/SESSION-HANDOFF.md) dan [inventaris 41 modul](docs/2.0/feature-parity.json). Cocokkan `git status -sb`, SHA remote dan pemeriksaan PR sebelum mengedit. Jangan menimpa pekerjaan lokal.
2. Umpan balik terbaru: pengguna melaporkan 1.6 terasa lebih lag. Prioritas saat ini ialah **Boost dan stabilitas frame** di HP dan PC/laptop. Periksa frame lambat berulang, p95/p99, alokasi, render item, chunk dan HUD. Jangan menyamarkan pembatas FPS sebagai peningkatan throughput. Modul permainan dan chat tetap opt-in.
3. Pengguna meminta rilis hanya sesudah semua fitur dan optimasi stabil. Pertahankan PR draft sampai inventaris, uji produksi, peer/terrain dan pengukuran fisik memenuhi `python3 tools/release_readiness.py`. Jangan menerbitkan tag atau rilis selama ada syarat yang gagal. Tidak ada persetujuan endpoint layanan eksternal.

## Checkpoint terverifikasi

- **`809b5b5`** · [JAR uji](https://github.com/VelowGaw/VelowClient/actions/runs/52868651168/artifacts/18290815065) · [11 screenshot dan data](docs/2.0/boost-240/README.md) · [produksi](https://github.com/VelowGaw/VelowClient/actions/runs/52868651168) dan development `52868645011` lulus. 670 eksekusi Java, 78 tes Python normal dan `-O`, 202 screenshot wajib. SHA-256 `7a65b0ffc1793e39ca5e46a281b53fff2c14ecc23c7c9244b0764a0c726aeba4` cocok di lima game dan unduhan. p95/p99 `STACKS` naik di 1.20.1, `MARKS` di 1.21.1/1.21.4, CPU menu p95 naik di 1.21.4. Belum ada pengukuran fisik.
- `6859cdc` · [produksi](https://github.com/VelowGaw/VelowClient/actions/runs/52832023883) dan [development](https://github.com/VelowGaw/VelowClient/actions/runs/52832013431) lulus. [Galeri Poppins, batas visual dan regresi](docs/2.0/poppins/README.md): 620 eksekusi Java, 77 tes Python normal/`-O`, 162 screenshot wajib. Semua checksum artifact cocok. JAR 1.154.991 byte hanya memuat tiga TTF Poppins.
- `0019ad7` · [produksi](https://github.com/VelowGaw/VelowClient/actions/runs/52828252495) dan [development](https://github.com/VelowGaw/VelowClient/actions/runs/52828241929) lulus. 615 eksekusi Java, 76 tes Python normal/`-O`, 162 screenshot wajib. [Antrean pecahan blok 26.3](docs/2.0/debris/world-check.txt) lulus termasuk jarak dekat dan reset tick. [Data mentah](docs/2.0/debris/release-evidence.json): p95 `STACKS` naik di 1.21.4, `MARKS` di 1.20.1/1.21.4, `CHUNKS` di 1.21.1. CPU menu p95 memburuk di 1.20.1/26.3, alokasi p95 di 1.20.1/1.21.1. SHA-256 kandidat cocok: `1843f592f16869bbe2e305fe9476e4e38e486f0f58a217d3da3cc70992de3cad`.
- `54e18f2` · [run 52820148775](https://github.com/VelowGaw/VelowClient/actions/runs/52820148775) · [data lima versi](docs/2.0/stacks/five/README.md): 610 eksekusi Java, 76 tes Python normal/`-O`, 162 screenshot wajib. Semua frame terukur sesuai: 768 salinan yang dihemat saat aktif, nol saat mati. p50/p95 tumpukan turun di lima versi, p99 naik di 1.21.1 dan 26.3. Pemeriksaan peer/terrain tetap terpisah dan belum lengkap.
- `49bca91` · [CI produksi](https://github.com/VelowGaw/VelowClient/actions/runs/52808340306) dan [development](https://github.com/VelowGaw/VelowClient/actions/runs/52808331728) lulus. [Bukti Boost dan penstabil](docs/2.0/stacks/README.md): 610 eksekusi Java, 74 tes Python normal/`-O`, 162 capture wajib. `STACKS` menurunkan median dan p95 pada tiga versi lama. p99 naik pada 1.21.4. Ada regresi `CHUNKS` 1.21.1, `MARKS` 1.21.4 dan menu 26.3. Jangan gunakan checksum ini untuk build berikutnya.
- `bdabed2` · [CI lima versi](https://github.com/VelowGaw/VelowClient/actions/runs/52785205924) · [bukti crosshair](docs/2.0/crosshair/README.md). Petunjuk gerak Vanilla sempat menutupi logo TAB di tiga engine lama. Tutorial kini dinonaktifkan di driver uji saja. Uji piksel asli tetap berlaku. Semua job produksi dan pemeriksaan JAR yang sama lulus.
- 117 test Java per engine, 73 test Python normal dan `-O`, 162 screenshot wajib. Hasil otomatis ini belum membuktikan kestabilan GPU/HP.

## Pengujian ulang FPS Boost

Setelah `9d31722`: pengukuran TNT manual sekarang memeriksa tujuh render yang dilewati dan nol partikel dalam sampel tersendiri. Sebelumnya ketujuh render ikut dihitung saat menguji buku. Uji buku dan pecahan blok tetap satu per jenis pada Boost dan nol pada Vanilla. GitHub Actions mengonfirmasi hasil di ketiga versi lama.

Sebelumnya `d1e9b45` · [Development 52848075674](https://github.com/VelowGaw/VelowClient/actions/runs/52848075674) lulus. [Produksi 52848082253](https://github.com/VelowGaw/VelowClient/actions/runs/52848082253) gagal di tiga versi lama pada `AssertionError: Debris / book: BOOST`. Pemeriksaan kandidat dilewati pada run itu.

Setelah `809b5b5`: pengujian ekspor 60 detik lewat UI pada lima versi (menunggu CI). Driver memilih Boost, merekam gameplay aktual, menyimpan JSON lewat Monitor. Gate menghitung ulang p50/p95/p99, median FPS, profil, durasi dan panel dari bukti. Perbaikan teks preset, deskripsi Adaptive FPS dan pencarian Mods menunggu screenshot. Selanjutnya pengaturan rata-rata dan minimum HUD FPS.

Setelah `028faf4`: menu utama terpusat tanpa Store, daftar mod Fabric, empat jubah lokal, sidebar Right Shift **Module → HUD → Preset**, koordinat/portal, tombol grafis, ukuran tiap panel, kisi, snap dan panduan. **Preset → FPS Boost** mengatur target Adaptive FPS 240, mengikuti batas lebih rendah dan mematikan penggabungan proyektil/TNT, pengurangan kilatan ledakan, penyembunyian gear dan pacing chunk. Tidak menyalakan modul gameplay/chat. Pengguna ingin segera mencoba JAR uji.

`acf4a14` · [development lulus](https://github.com/VelowGaw/VelowClient/actions/runs/52845451603), [produksi gagal](https://github.com/VelowGaw/VelowClient/actions/runs/52845457885). 650 eksekusi Java, 78 tes Python normal dan `-O` lulus. Hanya launch 26.3 selesai. Di keempat versi 1.x, glyph X/Y/Z tampak tetapi menghasilkan `fc9191/93e2ab/8fbafc`. Driver pada `d1e9b45` memeriksa dua palet yang terukur, masing-masing sumbu wajib di kiri atas dan tombol di kiri bawah.

## Riwayat kegagalan yang diperbaiki

- `4a5ed0c` · [run 52803964718](https://github.com/VelowGaw/VelowClient/actions/runs/52803964718): kompilasi dan 74 tes Python normal/`-O` lulus. Launch 1.20.1, 1.21.4 dan 1.21.11 lulus. 1.21.1 gagal saat memuat renderer karena `renderStack` terpetakan ke overload `method_56857`; 26.3 membutuhkan ID eksplisit untuk item uji di luar dunia. Gate kandidat dilewati. Perbaikan `49bca91` menargetkan `method_56858`, memeriksa refmap produksi dan memberi ID pada fixture saja.
- Pada run yang gagal, `STACKS` menghemat 92.160 salinan per 120 frame di 1.20.1 dan 1.21.4. Di 1.20.1 median turun 6,469 → 5,157 ms tetapi p95 naik 7,964 → 8,879 ms. Di 1.21.4 median turun 9,460 → 7,248 ms dan p95 turun 13,491 → 10,678 ms. Belum ada bukti kestabilan di perangkat fisik.

## Selanjutnya

- Selidiki regresi p99, `MARKS` dan `CHUNKS`. Tambah pengaturan koordinat, konversi dimensi dan perbaikan HUD sesuai [inventaris](docs/2.0/feature-parity.json). Saat ini 13 modul memiliki implementasi, 19 parsial, 8 belum ada dan satu memerlukan persetujuan layanan. Tetap uji peer/terrain 1.21.11 dan 26.3 secara terpisah.
- Masih perlu pengukuran pada Android dan PC/laptop fisik dengan JAR, rute, pengaturan dan kondisi yang sama per perbandingan. Simpan hasil mentah off → on → on → off, minimal 60 detik per fase, termasuk stall gameplay. Belum ada hasil perangkat tersebut di repo.
