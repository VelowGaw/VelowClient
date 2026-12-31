# VelowClient 2.0 — ingatan proyek untuk sesi berikutnya

**Diperbarui: 31 Desember 2026.** Baca `AGENTS.md` dan `PROGRESS.md` di root sebelum melanjutkan. Bukti setiap tahap di bawah terikat pada run yang disebutkan.

## Arah yang diminta pengguna

- Pengujian setelah `809b5b5`: periksa `monitor-ready.png`, `velow-frames/frames-*.json` dan `monitor_export` dari kelima game. Driver menunggu rekaman gameplay nyata 60 detik. Hasil ini hanya untuk menguji perekam. Periksa footer FPS Boost, deskripsi Adaptive FPS dan pencarian Mods.
- `809b5b5` · [hasil produksi, JAR uji, galeri dan regresi](boost-240/README.md) tersimpan. Kelima launch lulus, termasuk FPS Boost, pemulihan jubah, HUD serta pemeriksaan TNT manual dan buku yang terpisah. Setelah ini periksa rekaman 60 detik lewat UI, pengaturan FPS/minimum/rata-rata, footer yang terpotong, regresi dan pekerjaan tersisa di [PROGRESS.md](../../PROGRESS.md). Jangan memakai bukti ini untuk commit lain.
- **Dilanjutkan setelah `9d31722`.** Kode `d1e9b45`, development lulus, [produksi 52848082253](https://github.com/VelowGaw/VelowClient/actions/runs/52848082253) lulus pada 1.21.11 dan 26.3. Tes warna HUD yang gagal pada `acf4a14` sudah terlewati. Tiga versi lama gagal di `Debris / book: BOOST`. Driver sekarang mengambil sampel terpisah untuk tujuh render TNT yang dilewati sebelum memeriksa buku dan debris. Periksa CI baru; lihat [PROGRESS.md](../../PROGRESS.md). Belum rilis.
- Monitor → Rekam 60 dtk → Simpan waktu frame sudah ada. Hanya rekam gameplay aktif ke buffer maksimal 65.536 interval (512 KiB). Tulis ke `velow-frames/` atas tindakan pengguna saja. Uji unit meliputi jeda, stall, p95/p99, kondisi berubah, buffer penuh dan gagal simpan. Masih perlu verifikasi ekspor UI dan perangkat fisik.
- Perubahan setelah `028faf4` (menunggu pengujian GitHub): referensi foto menu utama remake mobile, tanpa Store, tombol tengah dan logo Velow, Mods + Cosmetics lokal. Right Shift tetap seperti optimizer Poppins tetapi **Module** dan **HUD** kini terpisah tepat di atas **Preset**. Pengguna membatalkan tombol gabungan di footer. Pengaturan HUD: koordinat, konversi portal XZ, tombol grafis, ukuran tersendiri 50–300%, snap, grid dan panduan. Jubah lokal pada pemain sendiri, tanpa layanan akun. Pastikan `tools/capes.py` dijalankan dalam perakitan universal.
- Pengguna ingin segera mencoba optimasi. FPS Boost memakai target adaptif 240, tanpa batas gameplay tambahan. `CARTS`, `PROJECTILES`, `BURSTS`, `GEAR`, `CHUNKS` tetap mati untuk PvP. Periksa output `HudCheck` dan screenshot kelima versi, lalu bagikan artifact kandidat yang sama jika lulus. Pekerjaan ini tidak menutup pengujian fisik atau kekurangan parity.

- Lanjutkan sampai siap menjadi 2.0 final; jangan berhenti pada compile atau menyebutnya “tinggal publish”.
- Optimasi nyata untuk HP **dan** PC/laptop. Pengguna merasakan sebagian manfaat di HP, belum di PC; belum ada benchmark perangkat fisik yang sebanding.
- Repository dan penjelasan harus diperbarui, detail tetapi padat/akurat, hanya hal penting; tidak perlu panduan instalasi.
- Simpan konteks di GitHub supaya sesi baru dapat melanjutkan tanpa riwayat percakapan ini.

## Repository dan status

- Repo: [`VelowGaw/VelowClient`](https://github.com/VelowGaw/VelowClient).
- Branch aktif: **`feat/velowclient-2.0`**, [PR #3](https://github.com/VelowGaw/VelowClient/pull/3), belum merge. Stable terakhir **1.6**; 2.0 masih unreleased.
- Checkpoint sebelum handoff dibuat: `3d5cb6f382b9ed3f15c3e808c24c70b3f8d37a4e` (dokumentasi/bukti). Selalu baca remote head terbaru; jangan menganggap SHA ini tetap menjadi head.
- [Run 52655150983](https://github.com/VelowGaw/VelowClient/actions/runs/52655150983) pada checkpoint dokumentasi tersebut sudah lulus seluruh production job dan candidate gate. Itu tidak menutup blocker final di bawah.
- Head remote saat sesi lanjutan dimulai: `fde89a3d0a8771cf5caa9f6e7b3d990b68273011`; [production run 52656984573](https://github.com/VelowGaw/VelowClient/actions/runs/52656984573) dan development run `52656977193` lulus sebelum perubahan zoom. Salinan lokal memiliki pekerjaan zoom belum dipush; pekerjaan itu dipertahankan, ditinjau dan dilanjutkan, bukan ditimpa.

### Kelanjutan zoom pada sesi ini

- Tambahkan/selesaikan preferensi zoom 1,5–10× per 0,5×, mode tahan/sakelar dan transisi ease-out 180 ms opsional; default berkas lama tetap tahan 3× tanpa animasi. Halaman pengaturan bilingual punya reset khusus zoom yang tidak menyalakan modul atau mengubah preferensi modul lain.
- State interpolasi bersama memakai waktu monotonic dan field primitif; hook FOV memodifikasi nilai balik, tidak menulis opsi FOV dan tidak membuat callback cancellable per query. Toggle/transisi dibersihkan saat menu, overlay, hilang fokus, pause, pergantian dunia/koneksi atau opt-out. Press mouse-bound diteruskan terpisah dari CPS; native memakai nomor SDL mentah.
- Perbaiki sintaks test lokal zoom yang belum valid. Tambahkan test round-trip/bounds/default/consent, kurva waktu/reversal/reset/wrap nanoTime, kontrak adapter, serta driver produksi bersama `ZoomCheck` yang tetap dilarang masuk engine/JAR publik.
- Driver produksi baru mengklik pengaturan pada GUI scale 1/3, membuka ulang/reset dan mengecek file tersimpan; mengirim event keyboard asli dan membaca metode FOV renderer yang benar, termasuk tahan, sakelar, repeat, menu/opt-out serta transisi masuk/keluar. Candidate gate mewajibkan marker zoom dan `zoom-settings.png` di lima engine; belum merupakan bukti mouse rebinding atau perangkat fisik.
- Checkpoint antara `1b76e904891fb62fa4c0ddfda90674645995f22e`: development lulus, tetapi [production run 52662579427](https://github.com/VelowGaw/VelowClient/actions/runs/52662579427) hanya lulus 1.21.11/26.3 dan **gagal tahan zoom pada ketiga engine lama**; candidate gate dilewati oleh dependency, bukan lulus. Kegagalan ini diperbaiki pada checkpoint berikut, bukan diabaikan. Tidak menjalankan Python/Java/game lokal karena runtime tidak tersedia.
- Bug tahan zoom yang ditemukan oleh uji renderer: engine lama memakai `Map<Key,KeyBinding>`, sedangkan engine baru memakai daftar binding. Tombol default C juga dipakai toolbar Vanilla, sehingga mengandalkan `zoom.isPressed()` dapat kehilangan status tahan. Implementasi kini memiliki flag tekan/lepas fisik sendiri (keyboard/mouse), mengabaikan repeat, serta membersihkannya bersama transisi; tidak mengubah binding Vanilla atau melonggarkan assertion. Mouse diteruskan saat release juga, bukan hanya press. Koreksi keyboard dan pembersihan held input saat menu diverifikasi pada run berikut.
- **Checkpoint kode yang lulus: `bda768867b4756cfe43c945d0f87ff2e56265931`.** [Development run 52663970829](https://github.com/VelowGaw/VelowClient/actions/runs/52663970829) lulus kontrak dan kelima build/unit-test engine. [Production run 52663976584](https://github.com/VelowGaw/VelowClient/actions/runs/52663976584) lulus **semua lima launch, Python normal/`-O`, dan exact-JAR candidate gate**, termasuk tiga engine lama yang sebelumnya gagal tahan zoom. [Arsip bukti zoom terpisah](zoom/README.md) tidak mengganti checksum/bukti optimasi lama. Commit dokumentasi/evidence setelah checkpoint kode ini akan memulai CI tersendiri; cek SHA/check terbaru di PR, jangan menempel checksum ke build lain.
- Bukti zoom yang diunduh dan diperiksa: merge CI `d9b05d63d6dfa895902d50b9f53494166db39384`, **103 Java test × 5 = 515 eksekusi**, **66 Python test** normal dan `-O`, **102 capture wajib** plus GUI-scale tambahan. JAR run ini SHA-256 `f503c8455b5c9d6bebdb3e07c402a117259d10f927156e0c67be040d38098f09`; checksum file, JAR unduhan dan marker zoom kelima artifact cocok. Ringkasan [`zoom/verification.json`](zoom/verification.json), laporan mentah, world checks dan capture 26.3 disimpan tanpa mengganti arsip lama.
- **Bukan perbaikan FPS yang terukur:** run zoom terbaru masih menunjukkan CPU menu p95 lebih buruk daripada 1.6 pada 1.20.1/1.21.1/1.21.4; data lengkap tetap di arsip zoom. Jangan memakai hasil `MARKS` run baru untuk mengklaim regresi arsip lama sudah pasti terselesaikan. Perangkat fisik dan GPU desktop/Android tetap belum dibuktikan.
- Koreksi integrasi saat CI awal: adapter 26.3 perlu memetakan overlay ke `c.gui.overlay()` (commit `60daf86a869e0464c8e3169159605740161d582d`). [Run 52662007611](https://github.com/VelowGaw/VelowClient/actions/runs/52662007611) kemudian berhenti karena callback keyboard 1.21.11 privat; driver diperbaiki dengan refleksi test-only ke `method_1466`, bukan melewati input asli atau mengubah visibilitas produksi. Capture zoom juga ditambahkan eksplisit ke upload artifact engine lama. Kedua run awal belum membuktikan launch produksi baru.
- Audit statis JAR acuan yang diberikan pengguna (checksum sama dengan inventaris) disimpan di [`reference-settings.json`](reference-settings.json): zoom hanya memiliki tiga kontrol lokal yang diaudit—faktor default 4×, rentang 1,5–10×/0,5×, tahan aktif, smoothing mati. Velow sengaja mempertahankan default **3×** sebelumnya dan kurva waktu sendiri. Jangan mengarang gap kontrol scroll/sensitivity yang tidak ditemukan dalam audit lokal ini; yang masih belum dibuktikan ialah input/lifecycle lengkap, mouse rebinding dan perangkat fisik. Tidak mengeksekusi kelas atau menghubungi layanan acuan.

### Kelanjutan menuju stable: crosshair

- Pengguna menegaskan lanjut menuju **stable**, bukan mengubah scope menjadi prerelease atau melewati gate. Remote awal tahap ini `584fd554ca49a619a558a20b2626a05e45264b38`; seluruh check PR head tersebut telah lulus. Satu perbedaan `gradlew.bat` lama tetap tidak disentuh/dipublish.
- Tambahkan `CrosshairSettings` bersama: cross/dot/circle/square, ukuran 1–30, ketebalan 0,5–10 per 0,5, gap 0–15 dan RGB 8-bit tepat. Simpan di berkas modules yang sama tanpa mengubah opt-in/zoom/optimizer. Defaults pengaturan baru: silang putih ukuran 6, ketebalan 1, gap 2. Ukuran berarti panjang lengan cross, radius luar dot/circle atau setengah lebar square; gap hanya cross dan thickness hanya cross/outline.
- Geometri berupa rectangle half-GUI-pixel immutable, dicache sampai parameter bentuk berubah; warna memakai geometri sama. `CrosshairPainter` dipakai menu/gameplay tanpa shader atau per-frame trig/string/callback. HUD batch tidak lagi dipanggil jika hanya crosshair aktif. `ClientTools.customCrosshair()` menyatukan policy gambar/pengganti Vanilla, termasuk screen/overlay/HUD tersembunyi/first-person/non-spectator.
- Halaman modul memiliki tab Bentuk/Warna, pratinjau, stepper RGB dan input hex enam digit, serta reset tanpa mengubah consent. Tambahkan unit test defaults/migrasi/bounds/persist/cache/mask analitik; kontrak Python adapter/policy/painter; driver produksi `CrosshairCheck` dengan screenshot game aktual, bukan renderer pengganti.
- Driver memeriksa UI pada GUI scale 1/3, file tersimpan, empat shape/RGB, pemulihan Vanilla, third-person, HUD tersembunyi dan menu; menambahkan marker dan 12 capture wajib per engine pada candidate gate. Native 26.3 menyetel state hidden HUD privat sebagai fixture test-only, bukan bukti input F1. Driver harus tetap terpisah dari engine publik dan bootstrap benchmark 1.6.
- [Run 52715707831](https://github.com/VelowGaw/VelowClient/actions/runs/52715707831) pada `a875b9a`: 1.21.11/26.3 lulus; tiga engine lama melewati pemeriksaan crosshair, lalu gagal di `badges.png` (0 baris bersama). Ketiga screenshot menunjukkan tutorial gerakan menutupi logo TAB kanan pada 720×480. Driver uji kini menyetel `TutorialStep.NONE` sebelum membuat dunia; ambang piksel dan mod pemain tidak berubah. Matriks perbaikan dan gate masih menunggu CI. Spectator/debug/resource-pack, resolusi lain dan perangkat fisik masih perlu diuji.

- Perbaikan `bdabed2` [lulus lima launch dan gate](https://github.com/VelowGaw/VelowClient/actions/runs/52785205924). [Bukti terpisah](crosshair/README.md): 585 eksekusi Java, 73 tes Python normal dan `-O`, 162 capture wajib. Tiga screenshot TAB gagal sebelumnya dibandingkan dengan hasil setelah perbaikan. Verifikasi checksum JAR dan marker lima engine cocok.

### Prioritas baru: FPS Boost dan kestabilan

- Pengguna melaporkan lag di 1.6. Hanya rilis saat seluruh fitur dan optimasi siap. Semua build, tes dan benchmark selanjutnya lewat GitHub Actions. Perbarui [PROGRESS.md](../../PROGRESS.md) di GitHub setiap tahap penting.
- `FramePressure` memakai 32 interval terakhir untuk merespons tiga frame lambat, durasi 320 ms, dan sampel per detik terpisah agar lonjakan berkala tidak hilang di balik rata-rata FPS. Monitor menambah p99. `STACKS` membatasi model salinan per tumpukan biasa yang diam di luar enam blok. Kurangi komputasi dan alokasi label per frame menu.
- `4a5ed0c` gagal di overload 1.21.1 dan ID item uji 26.3. `49bca91` memperbaiki keduanya. [Run 52808340306 dan bukti asli](stacks/README.md) memuat 4.320 interval mentah di tiga engine, 610 eksekusi Java, 74 tes Python normal/`-O`, 162 screenshot wajib. Kelima launch dan gate lulus. Median dan p95 tumpukan turun pada ketiga engine, tetapi p99 naik di 1.21.4. `CHUNKS` 1.21.1, `MARKS` 1.21.4 dan menu 26.3 masih mengalami regresi.
- `54e18f2` menambah ABBA di dunia 1.21.11 dan 26.3. [Lima versi lulus](stacks/five/README.md). Waktu di dua versi baru diambil antar callback HUD setelah ekstraksi entitas. Driver memastikan 768 salinan dihemat **setiap frame terukur** saat aktif dan jumlah asli di semua 256 entitas. p99 memburuk di 1.21.1 dan 26.3. Cakupan peer dan terrain tetap terpisah.
- `0019ad7` · [run 52828252495](https://github.com/VelowGaw/VelowClient/actions/runs/52828252495) lulus termasuk filter `ClientLevel.addDestroyBlockEffect` di 26.3 dan pemeriksaan antrean aktual. Lihat [data lengkap](debris/release-evidence.json) dan [PROGRESS.md](../../PROGRESS.md) untuk regresi yang masih ada.
- `6859cdc` · [galeri Poppins dan bukti produksi](poppins/README.md) lulus lima versi, dengan label terpotong dan blur di editor 1.21.1/1.21.4 yang masih perlu diperbaiki. Pengguna menjelaskan JAR acuan adalah **remake mobile**, bukan distribusi asli. Pemeriksaan statis pengaturan menunjukkan opsi format/warna koordinat, ukuran/warna tombol, ukuran setiap panel, kisi, snap dan garis bantu. Pertahankan aset dan kode Velow sendiri.

## Yang sudah dikerjakan dan dibuktikan

- Workspace beridentitas Velow, pencarian modul, HUD geser/resize, menu utama dengan toggle tersimpan, tema/label Indonesia-Inggris dan berbagai utilitas opt-in. Pilihan 1.6 dipertahankan.
- Lima target dalam satu JAR: 1.20.1, 1.21.1, 1.21.4, 1.21.11, 26.3. Input GLFW/SDL, hook metadata pemain, sound, descriptor renderer, pemilik debris 1.21.11 (`ClientWorld`) dan radius cuaca berbasis opsi sudah diperbaiki.
- Kepadatan ambient sebelum konstruksi objek: `AmbientDensity` memakai indeks tetap 256 slot per tick, jenis/sel/kelompok kecepatan; dekat empat blok dan partikel di luar allow-list dipertahankan; duplikat tidak memboroskan kuota sel lain. Simulasi/entitas server tidak diubah.
- Kurangi pekerjaan fitur mati, callback visibilitas/lapisan sementara dan vektor jarak blok pada jalur terkait. HUD memakai cache; sampling non-keystrokes maksimal 5 Hz.
- Benchmark factory memakai **path absolut JAR yang sama dengan task produksi**, melalui `-Dvelow.testJar`; jangan kembali memakai path relatif terhadap direktori game `run/`.

### Bukti yang diarsipkan, jangan salah menempel checksum

- [Run 52653540232](https://github.com/VelowGaw/VelowClient/actions/runs/52653540232): PR head kode `fb475ba6421b6ee30c32fe64a3dc715a48928b6b`; merge CI `92dbb42ac55382fe31e0246db20f7be3aa99bd45`.
- SHA-256 **JAR run tersebut**: `3be07719ef6274155c3370c9d6fddc0b8481105258a0aff07f4b517217a6b2a3`. Bukan checksum otomatis untuk build/commit berikutnya.
- 86 shared Java tests × lima engine = **430 eksekusi**; **59 Python tests** normal dan `-O`; **97 capture wajib** plus capture GUI-scale tambahan.
- Semua engine lolos samplers HUD, drag/save, toggle home, daylight reversible, item/ambient density serta safeguard dekat/crit. Peer independen dan scene terrain baru tercakup pada tiga engine lama.
- Fixture asap 64 permintaan di enam blok: **64 → 1** objek diterima; asap dekat dan crit masing-masing tetap 64. Median alokasi per burst **25.600 → 1.912 byte (−92,53%)**. Bukan RAM total atau kenaikan FPS sebesar itu.
- **Regresi dipertahankan:** CPU menu p95 lebih buruk pada 1.21.1/1.21.4/26.3; scene `MARKS` 1.21.1 p95 22,112 → 23,637 ms. Jangan menyimpulkan ini pasti noise atau sudah diperbaiki.
- Sumber kebenaran: [`release-evidence.json`](release-evidence.json), [`jar.sha256`](jar.sha256), [`PERFORMANCE.md`](PERFORMANCE.md), [`README.md`](README.md). Empat capture di folder ini berasal dari 26.3; HUD sengaja menyalakan semua sampler, bukan layout default yang direkomendasikan.

## Blocker final yang masih nyata

1. [`feature-parity.json`](feature-parity.json) menginventaris **41 modul** dari JAR acuan. Banyak masih `partial`/`pending`; `release_ready` harus tetap `false` sampai syarat sungguh terpenuhi. Jangan menghapus entri untuk meloloskan gate.
2. Pengaturan/modul belum tuntas: input/lifecycle zoom lengkap dan uji produksi mouse rebinding, crosshair, koordinat/dimension conversion, armor/potion icons, keystrokes grafis, pack names/icons, scoreboard/time/weather settings, tool coverage, multi-message quick text, server-confirmed combo; modul waypoint/block overlay/hitbox/fullbright/damage/ping overlay/notifications/motion blur juga belum lengkap/ada. Periksa inventaris terbaru, jangan hanya daftar ringkas ini.
3. Pacing chunk belum ada pada **1.21.11/26.3**; debris 26.3 dan relay/peer/scene engine baru masih memiliki gap. Jangan mengaktifkan opsi yang tidak benar-benar didukung.
4. Endpoint cosmetic/account milik Velow belum disetujui. Jangan memakai layanan FastClient atau membuat endpoint sendiri diam-diam.
5. Belum ada ABBA fisik Android dan PC/laptop dengan raw intervals serta JAR/settings sama. Agen tidak dapat menggantinya dengan CI software rendering.
6. Motion blur harus tetap opt-in dan memerlukan pengukuran biaya GPU/Android. Jangan menambah post-processing dekoratif ke menu sebagai “optimasi”.

## Pekerjaan berikutnya

**Sekarang:** periksa hasil Boost/stabilizer, termasuk interval mentah `STACKS`, p95/p99 seluruh skenario dan waktu menu versus 1.6. Tinjau regresi, lengkapi bukti fisik dan lanjutkan pengaturan HUD (koordinat/dimension conversion, armor/potion icons, keystrokes grafis). Pertahankan opt-in dan pemulihan Vanilla. Rilis stable masih menunggu fitur lengkap, peer/scene engine baru, layanan approved bila relevan dan pengukuran fisik Android/PC.

Tetap jalankan seluruh matriks; jangan mengubah status menjadi `implemented` hanya karena ada enum/tombol. Jika tidak dapat menyamai perilaku/pengaturan yang diaudit, catat gap yang tepat.

## Melanjutkan dengan aman

- Buka workspace pada root repository dan branch 2.0, bukan main atau folder induk; `AGENTS.md` memberi instruksi proyek, lalu baca file ini.
- Periksa perubahan lokal dan `gh pr view 3 --repo VelowGaw/VelowClient`; lihat run yang sesuai **SHA**, bukan sekadar run terakhir.
- Dalam lingkungan Termux sebelumnya, salinan berada di `~/downloads/VelowClient`, tanpa `.git`. `git` gagal karena `libcrypto.so.4`; `gh` dan `bun` berfungsi, Java/Python lokal tidak tersedia. Ini catatan lingkungan, bukan persyaratan proyek.
- Perbedaan lokal `gradlew.bat` sudah ada sebelum sesi zoom; sengaja tidak ditimpa atau dipublish. Bandingkan dengan remote sebelum memperlakukannya sebagai perubahan baru. Semua perubahan source zoom dan bukti sesi ini dipublish di branch pengembangan, bukan main/tag/release.
- Publikasi sebelumnya memakai Git Data API lewat `gh`, memeriksa parent branch dan mengupdate ref dengan `force:false`. Helper/state sementara pernah ada di `$PREFIX/tmp/opencode/velow-publish.mjs` dan `velow-publish-state.json`, **tetapi sesi/mesin baru tidak boleh bergantung pada keberadaannya**. Gunakan clone Git normal bila memungkinkan; jangan reset/overwrite perubahan yang tidak dikenal.
- Build/test penuh di GitHub Actions saja. PR push otomatis menjalankan `develop-2.yml` dan `build.yml`; jangan dispatch full workflow kedua bila PR sudah memulainya.
- Pantau satu run dengan `gh run watch <id> --exit-status`; perbaiki penyebab gagal, jangan melonggarkan assertion. Jika menunggu secara background, gunakan notifikasi selesai, bukan loop polling manual.
- Sebelum mengakhiri pekerjaan, perbarui bagian yang sedang dikerjakan, status CI dan tugas selanjutnya di catatan ini, lalu push. Jangan simpan token, isi kredensial atau penalaran privat.
