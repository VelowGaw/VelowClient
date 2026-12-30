# VelowClient 2.0 — ingatan proyek untuk sesi berikutnya

**Diperbarui: 30 Desember 2026.** Ini catatan fakta, keputusan dan pekerjaan, bukan klaim bahwa 2.0 sudah final. Baca `AGENTS.md` di root sebelum melanjutkan.

## Arah yang diminta pengguna

- Lanjutkan sampai siap menjadi 2.0 final; jangan berhenti pada compile atau menyebutnya “tinggal publish”.
- Optimasi nyata untuk HP **dan** PC/laptop. Pengguna merasakan sebagian manfaat di HP, belum di PC; belum ada benchmark perangkat fisik yang sebanding.
- Repository dan penjelasan harus diperbarui, detail tetapi padat/akurat, hanya hal penting; tidak perlu panduan instalasi.
- Simpan konteks di GitHub supaya sesi baru dapat melanjutkan tanpa riwayat percakapan ini.

## Repository dan status

- Repo: [`VelowGaw/VelowClient`](https://github.com/VelowGaw/VelowClient).
- Branch aktif: **`feat/velowclient-2.0`**, [PR #3](https://github.com/VelowGaw/VelowClient/pull/3), belum merge. Stable terakhir **1.6**; 2.0 masih unreleased.
- Checkpoint sebelum handoff dibuat: `3d5cb6f382b9ed3f15c3e808c24c70b3f8d37a4e` (dokumentasi/bukti). Selalu baca remote head terbaru; jangan menganggap SHA ini tetap menjadi head.
- [Run 52655150983](https://github.com/VelowGaw/VelowClient/actions/runs/52655150983) pada checkpoint dokumentasi tersebut sudah lulus seluruh production job dan candidate gate. Itu tidak menutup blocker final di bawah.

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
2. Pengaturan/modul belum tuntas: zoom factor/smoothing, crosshair, koordinat/dimension conversion, armor/potion icons, keystrokes grafis, pack names/icons, scoreboard/time/weather settings, tool coverage, multi-message quick text, server-confirmed combo; modul waypoint/block overlay/hitbox/fullbright/damage/ping overlay/notifications/motion blur juga belum lengkap/ada. Periksa inventaris terbaru, jangan hanya daftar ringkas ini.
3. Pacing chunk belum ada pada **1.21.11/26.3**; debris 26.3 dan relay/peer/scene engine baru masih memiliki gap. Jangan mengaktifkan opsi yang tidak benar-benar didukung.
4. Endpoint cosmetic/account milik Velow belum disetujui. Jangan memakai layanan FastClient atau membuat endpoint sendiri diam-diam.
5. Belum ada ABBA fisik Android dan PC/laptop dengan raw intervals serta JAR/settings sama. Agen tidak dapat menggantinya dengan CI software rendering.
6. Motion blur harus tetap opt-in dan memerlukan pengukuran biaya GPU/Android. Jangan menambah post-processing dekoratif ke menu sebagai “optimasi”.

## Pekerjaan berikutnya

**Sedang dimulai pada checkpoint ini:** selesaikan pengaturan utilitas yang masih hardcoded, dimulai dari **zoom factor dan transisi/smoothing**, tanpa mengubah FOV tersimpan atau menambah alokasi per frame. Tambahkan pengaturan tersimpan, UI bilingual, unit test dan pemeriksaan produksi lintas engine. Setelah itu crosshair/settings HUD dan fitur yang belum diimplementasikan sesuai inventaris.

Tetap jalankan seluruh matriks; jangan mengubah status menjadi `implemented` hanya karena ada enum/tombol. Jika tidak dapat menyamai perilaku/pengaturan yang diaudit, catat gap yang tepat.

## Melanjutkan dengan aman

- Buka workspace pada root repository dan branch 2.0, bukan main atau folder induk; `AGENTS.md` memberi instruksi proyek, lalu baca file ini.
- Periksa perubahan lokal dan `gh pr view 3 --repo VelowGaw/VelowClient`; lihat run yang sesuai **SHA**, bukan sekadar run terakhir.
- Dalam lingkungan Termux sebelumnya, salinan berada di `~/downloads/VelowClient`, tanpa `.git`. `git` gagal karena `libcrypto.so.4`; `gh` dan `bun` berfungsi, Java/Python lokal tidak tersedia. Ini catatan lingkungan, bukan persyaratan proyek.
- Publikasi sebelumnya memakai Git Data API lewat `gh`, memeriksa parent branch dan mengupdate ref dengan `force:false`. Helper/state sementara pernah ada di `$PREFIX/tmp/opencode/velow-publish.mjs` dan `velow-publish-state.json`, **tetapi sesi/mesin baru tidak boleh bergantung pada keberadaannya**. Gunakan clone Git normal bila memungkinkan; jangan reset/overwrite perubahan yang tidak dikenal.
- Build/test penuh di GitHub Actions saja. PR push otomatis menjalankan `develop-2.yml` dan `build.yml`; jangan dispatch full workflow kedua bila PR sudah memulainya.
- Pantau satu run dengan `gh run watch <id> --exit-status`; perbaiki penyebab gagal, jangan melonggarkan assertion. Jika menunggu secara background, gunakan notifikasi selesai, bukan loop polling manual.
- Sebelum mengakhiri pekerjaan, perbarui bagian yang sedang dikerjakan, status CI dan tugas selanjutnya di catatan ini, lalu push. Jangan simpan token, isi kredensial atau penalaran privat.
