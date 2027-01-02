# Revisi antarmuka Jakarta — VelowClient 2.0

**1 Januari 2027 · dalam pengembangan, belum dirilis.** Semua pembuatan/edit melalui GitHub API; build, tes dan benchmark melalui GitHub Actions. Snapshot Termux tidak diubah.

## Perubahan yang dilanjutkan

- Plus Jakarta Sans Regular 11,5 untuk deskripsi, SemiBold 13 untuk label dan Bold 20 untuk judul halaman; JetBrains Mono Medium untuk angka. Font dan lisensi dikemas offline.
- Ikon Lucide untuk navigasi/modul, sidebar kapsul tanpa garis pemisah, kartu radius 8, kisi responsif maksimal tiga kolom dan sakelar dengan jalur 34×18 tanpa teks status di sebelahnya. Status tetap tersedia untuk pembaca layar.
- Tombol utama selebar 260 unit menu pada ruang yang cukup, mengecil pada layar sempit; jendela Slate memakai #0D1017 dengan opasitas 88%. Adapter 1.21.11/26.3 diperbarui bersama font dan atlas.
- Preferensi lama, opt-in modul dan delapan tema dipertahankan. Pengemasan mengecualikan font historis yang tidak dipakai.

**Status revisi ini: gate produksi lulus; pemeriksaan visual font menunggu.** Hasil baseline berikut tidak memvalidasi kode UI baru. Screenshot produksi baru memakai PNG asli 1920×1080 dan 1280×720 untuk kedua halaman pada lima engine. Setelah gate lulus, Actions mengarsipkannya bersama checksum dan bukti mentah ke folder ini; belum berarti font sudah ditinjau secara visual.

Blur 12 px lintas engine belum diterapkan. Sesuai permintaan pengguna pada 2 Januari 2027, seluruh aksesori tambahan dihapus dan hanya sepuluh cape dipertahankan. Fokus sekarang optimasi dan fitur penting. Sinkronisasi cape/grup/lintas versi dan pengukuran perangkat fisik tetap terbuka; perubahan tampilan bukan klaim peningkatan FPS. [Cakupan cape serta review visual tujuh PNG contoh](../CAPES.md) · [Hasil performa terkini, termasuk regresi](../optimization/cape-only-4ffacfb.md). Pemeriksaan menyeluruh seluruh galeri dan keterbacaan pada perangkat asli belum selesai.

## Keterbacaan font

Foto lama `boost-optimizer.png` dan `modules.png` pada galeri Boost 240/Inter sudah ditinjau: teks deskripsi tampak tipis dan bergerigi. Revisi ini menaikkan raster font ke oversample 4; ukuran logis dan keluarga font tetap. Nama font atau resolusi PNG saja tidak membuktikan keterbacaan. Periksa PNG produksi asli pada ukuran 1:1 sebelum mengklaim sudah tajam.

Percobaan `a17ce90` lulus lima kompilasi, tetapi kontrak font menangkap metadata JetBrains master Medium yang bernilai 436, bukan 500. Karena itu produksi tidak dirakit/dijalankan pada percobaan tersebut. Sumber diganti ke Medium resmi v2.304 (bobot 500), lisensi/hash diperbarui dan assertion bobot tetap dipertahankan. Pengujian kode baru lulus pada run 53138360936.

## Baseline yang sudah diperiksa

Kode `b3014c6e51b5b947cf879834aa240a8a75a03c34`, sebelum revisi ini, lulus [produksi 52907004050](https://github.com/VelowGaw/VelowClient/actions/runs/52907004050) dan [development 52906998117](https://github.com/VelowGaw/VelowClient/actions/runs/52906998117). Merge yang diuji: `cda2e362b1ceaf427f84bde7c8b57cf464f81568`.

- 700 eksekusi JUnit (140 per engine), 83 tes Python normal dan `-O`, 232 screenshot wajib.
- Dua klien sungguhan pada kelima versi: TAB dan nametag saling terlihat tanpa relay pada fixture server yang meneruskan metadata. Ini belum membuktikan grup/lintas versi atau semua server publik.
- SHA-256 JAR baseline: `3927d71a04a30202b380687796e94d72e154fced6ed49f1dfac611f770a4329b`. Jangan gunakan untuk revisi kode berikutnya.
- PNG Full HD memeriksa HUD 50/75/100%. Luas tombol terukur pada 1.21.4: 4.624/10.420/18.524 piksel; 1.21.11: 4.624/10.421/18.524; 26.3: 4.625/10.421/18.524. Ini pengukuran ukuran, bukan benchmark FPS.
- Pada 1.21.11/26.3, driver mencatat `Before active scene: SHORT_AFK / 30` lalu `Active scene: NONE / 260` setelah input. Ini mengidentifikasi pembatas idle Vanilla saat fixture Monitor dibiarkan tanpa input; bukan perbaikan limiter produksi.

[Ringkasan mesin](baseline-verification.json) · [Cuplikan log dan sumber job](baseline-checks.txt).

## Regresi baseline yang tetap disimpan

| Skenario | Engine | Sebelum → sesudah (ms) |
| --- | --- | --- |
| CPU menu p95, 1.6 → kandidat | 1.21.1 | 1,309 → 1,357 |
| CPU menu p95, 1.6 → kandidat | 1.21.4 | 1,140 → 1,320 |
| Interval menu p95, 1.6 → kandidat | 26.3 | 33,918 → 35,340 |
| STACKS p95 / p99, mati → aktif | 1.21.4 | 10,500 → 12,790 / 11,307 → 16,285 |
| STACKS p95 / p99, mati → aktif | 26.3 | 28,792 → 29,975 / 33,855 → 45,181 |
| STACKS_REPEAT p95 / p99, mati → aktif | 1.21.1 | 10,812 → 11,988 / 11,603 → 14,942 |
| STACKS_REPEAT p95 / p99, mati → aktif | 1.21.11 | 37,325 → 39,778 / 39,787 → 49,783 |

Fixture BOOST memiliki p95/p99 lebih rendah pada lima engine dalam baseline ini. Semua angka memakai Linux software rendering dan tidak menggantikan pengukuran Android atau GPU PC/laptop fisik. Terrain engine baru tetap belum dicakup. [Progres dan blocker lengkap](../../../PROGRESS.md).

<!-- VELOW_PRODUCTION_UI:START -->
## PNG produksi asli — arsip otomatis

Gate kode produksi lulus untuk source `68b7402b255862a79597a668a878e1048710f68b`; merge yang diuji `189e78e9c61d901acab5cf0d6f7863c4a75299d7`.

[Run 53308419707](https://github.com/VelowGaw/VelowClient/actions/runs/53308419707) · [Bukti mentah](release-evidence.json) · [Verifikasi arsip](verification.json)

SHA-256 JAR: `9a94c28a9303e784b8075f642deccd3b64f75b8ca5bfbfc5ab952aae3816a848`.

PNG berikut disalin byte demi byte dari artifact game-* pada run tersebut; resolusi framebuffer asli setiap PNG dicatat dalam verifikasi arsip. Tidak dipotong, dibesarkan atau dikompresi ulang. **Belum dinilai secara visual:** lolos gate dan dimensi tidak membuktikan ketajaman font. Commit dokumentasi arsip ini bukan commit kode yang diuji.

| Minecraft | Optimizer 1080p | Modul 1080p | Optimizer 720p | Modul 720p |
| --- | --- | --- | --- | --- |
| 1.20.1 | [PNG asli](1.20.1-boost-optimizer.png) | [PNG asli](1.20.1-modules.png) | [PNG asli](1.20.1-boost-optimizer-720.png) | [PNG asli](1.20.1-modules-720.png) |
| 1.21.1 | [PNG asli](1.21.1-boost-optimizer.png) | [PNG asli](1.21.1-modules.png) | [PNG asli](1.21.1-boost-optimizer-720.png) | [PNG asli](1.21.1-modules-720.png) |
| 1.21.4 | [PNG asli](1.21.4-boost-optimizer.png) | [PNG asli](1.21.4-modules.png) | [PNG asli](1.21.4-boost-optimizer-720.png) | [PNG asli](1.21.4-modules-720.png) |
| 1.21.11 | [PNG asli](1.21.11-boost-optimizer.png) | [PNG asli](1.21.11-modules.png) | [PNG asli](1.21.11-boost-optimizer-720.png) | [PNG asli](1.21.11-modules-720.png) |
| 26.3 | [PNG asli](26.3-boost-optimizer.png) | [PNG asli](26.3-modules.png) | [PNG asli](26.3-boost-optimizer-720.png) | [PNG asli](26.3-modules-720.png) |

### Seluruh tampilan tambahan — Minecraft 1.21.4

Tangkapan berikut memakai JAR produksi yang sama. HUD dan pilihan modul sengaja diatur driver untuk pengujian; gambar bukan layout default yang disarankan.

| Tampilan | Resolusi asli | PNG |
| --- | --- | --- |
| home | 1920×1080 | [PNG asli](1.21.4-home.png) |
| cosmetics | 1920×1080 | [PNG asli](1.21.4-cosmetics.png) |
| mods | 1920×1080 | [PNG asli](1.21.4-mods.png) |
| fps-boost | 1920×1080 | [PNG asli](1.21.4-fps-boost.png) |
| adaptive-fps | 1920×1080 | [PNG asli](1.21.4-adaptive-fps.png) |
| velow-ui | 1920×1080 | [PNG asli](1.21.4-velow-ui.png) |
| hud-editor | 1920×1080 | [PNG asli](1.21.4-hud-editor.png) |
| hud-100 | 1920×1080 | [PNG asli](1.21.4-hud-100.png) |
| hud-75 | 1920×1080 | [PNG asli](1.21.4-hud-75.png) |
| hud-50 | 1920×1080 | [PNG asli](1.21.4-hud-50.png) |
| coordinates-settings | 1920×1080 | [PNG asli](1.21.4-coordinates-settings.png) |
| keys-settings | 1920×1080 | [PNG asli](1.21.4-keys-settings.png) |
| fps-settings | 1920×1080 | [PNG asli](1.21.4-fps-settings.png) |
| zoom-settings | 1920×1080 | [PNG asli](1.21.4-zoom-settings.png) |
| crosshair-settings | 1920×1080 | [PNG asli](1.21.4-crosshair-settings.png) |
| search | 1920×1080 | [PNG asli](1.21.4-search.png) |
| reset | 1920×1080 | [PNG asli](1.21.4-reset.png) |
| ui-gui-1 | 1920×1080 | [PNG asli](1.21.4-ui-gui-1.png) |
| ui-gui-3 | 1920×1080 | [PNG asli](1.21.4-ui-gui-3.png) |
| players | 1920×1080 | [PNG asli](1.21.4-players.png) |
| theme-slate | 1920×1080 | [PNG asli](1.21.4-theme-slate.png) |
| theme-mist | 1920×1080 | [PNG asli](1.21.4-theme-mist.png) |
| theme-ocean | 1920×1080 | [PNG asli](1.21.4-theme-ocean.png) |
| theme-iris | 1920×1080 | [PNG asli](1.21.4-theme-iris.png) |
| theme-rose | 1920×1080 | [PNG asli](1.21.4-theme-rose.png) |
| theme-sage | 1920×1080 | [PNG asli](1.21.4-theme-sage.png) |
| theme-clay | 1920×1080 | [PNG asli](1.21.4-theme-clay.png) |
| theme-graphite | 1920×1080 | [PNG asli](1.21.4-theme-graphite.png) |
| hud-layout | 720×480 | [PNG asli](1.21.4-hud-layout.png) |
| hud | 720×480 | [PNG asli](1.21.4-hud.png) |
| monitor-ready | 720×480 | [PNG asli](1.21.4-monitor-ready.png) |
| players-compact | 720×480 | [PNG asli](1.21.4-players-compact.png) |
| badges | 720×480 | [PNG asli](1.21.4-badges.png) |
| both-left | 720×480 | [PNG asli](1.21.4-both-left.png) |
| nametag-left | 720×480 | [PNG asli](1.21.4-nametag-left.png) |
| tab-left | 720×480 | [PNG asli](1.21.4-tab-left.png) |
| crosshair-background | 720×480 | [PNG asli](1.21.4-crosshair-background.png) |
| crosshair-vanilla | 720×480 | [PNG asli](1.21.4-crosshair-vanilla.png) |
| crosshair-cross | 720×480 | [PNG asli](1.21.4-crosshair-cross.png) |
| crosshair-dot | 720×480 | [PNG asli](1.21.4-crosshair-dot.png) |
| crosshair-circle | 720×480 | [PNG asli](1.21.4-crosshair-circle.png) |
| crosshair-square | 720×480 | [PNG asli](1.21.4-crosshair-square.png) |
| crosshair-color | 720×480 | [PNG asli](1.21.4-crosshair-color.png) |
| crosshair-restored | 720×480 | [PNG asli](1.21.4-crosshair-restored.png) |
| crosshair-third | 720×480 | [PNG asli](1.21.4-crosshair-third.png) |
| crosshair-hidden | 720×480 | [PNG asli](1.21.4-crosshair-hidden.png) |
| crosshair-menu | 720×480 | [PNG asli](1.21.4-crosshair-menu.png) |
| pair/host | 1280×720 | [PNG asli](1.21.4-pair-host.png) |
| pair/guest/guest | 1280×720 | [PNG asli](1.21.4-pair-guest-guest.png) |
| cosmetics-capes-1080-gui1 | 1920×1080 | [PNG asli](1.21.4-cosmetics-capes-1080-gui1.png) |
| cosmetics-capes-720-gui1 | 1280×720 | [PNG asli](1.21.4-cosmetics-capes-720-gui1.png) |
| cosmetics-capes-720-gui3 | 1280×720 | [PNG asli](1.21.4-cosmetics-capes-720-gui3.png) |
| cosmetics-capes-1080-gui3 | 1920×1080 | [PNG asli](1.21.4-cosmetics-capes-1080-gui3.png) |
| cosmetics-equipped-1080-gui3 | 1920×1080 | [PNG asli](1.21.4-cosmetics-equipped-1080-gui3.png) |
| cosmetics-save-failed | 1920×1080 | [PNG asli](1.21.4-cosmetics-save-failed.png) |

### 10 jubah lokal / Local capes — Minecraft 1.21.4

Seluruh 10 gambar adalah cape pada pemain third person dari JAR produksi yang sama. Aksesori kepala, punggung dan sayap telah dihapus sesuai permintaan pengguna.

All ten thumbnails link unchanged 1920×1080 back-view framebuffer PNGs. The exact-JAR validator recomputes player-region pixels, PNG hashes, equipment/visibility guards and Vanilla restoration; manual visual review remains pending.

[JSON render asli / Original render JSON](1.21.4-cosmetics-render-check.json) · SHA-256 JSON: <code>3d993f7bc11debf06fef34d83c8a64fa479e7d0a19ca405b20beca8a2c529cbe</code>.

**Limits / Batas:** local-player CI software rendering only. Single-timestamp PNGs do not establish animation quality. Peer, group and cross-version cosmetic synchronization are not implemented or claimed. These PNGs establish no Android/MobileGlues fix, physical-device compatibility, GPU performance or device FPS gain.

| Cape | Slot | Sudut / View | Model pemain / Player model |
| --- | --- | --- | --- |
| Velocity | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-velocity.png"><img src="1.21.4-cosmetic-render-item-velocity.png" alt="Velocity: actual local player, BACK, 1920×1080" width="320"></a> |
| Aurora | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-aurora.png"><img src="1.21.4-cosmetic-render-item-aurora.png" alt="Aurora: actual local player, BACK, 1920×1080" width="320"></a> |
| Ember | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-ember.png"><img src="1.21.4-cosmetic-render-item-ember.png" alt="Ember: actual local player, BACK, 1920×1080" width="320"></a> |
| Lunar | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-lunar.png"><img src="1.21.4-cosmetic-render-item-lunar.png" alt="Lunar: actual local player, BACK, 1920×1080" width="320"></a> |
| Tidal | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-tidal.png"><img src="1.21.4-cosmetic-render-item-tidal.png" alt="Tidal: actual local player, BACK, 1920×1080" width="320"></a> |
| Verdant | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-verdant.png"><img src="1.21.4-cosmetic-render-item-verdant.png" alt="Verdant: actual local player, BACK, 1920×1080" width="320"></a> |
| Solar | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-solar.png"><img src="1.21.4-cosmetic-render-item-solar.png" alt="Solar: actual local player, BACK, 1920×1080" width="320"></a> |
| Prism | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-prism.png"><img src="1.21.4-cosmetic-render-item-prism.png" alt="Prism: actual local player, BACK, 1920×1080" width="320"></a> |
| Glacier | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-glacier.png"><img src="1.21.4-cosmetic-render-item-glacier.png" alt="Glacier: actual local player, BACK, 1920×1080" width="320"></a> |
| Circuit | CAPE | BACK | <a href="1.21.4-cosmetic-render-item-circuit.png"><img src="1.21.4-cosmetic-render-item-circuit.png" alt="Circuit: actual local player, BACK, 1920×1080" width="320"></a> |

#### 22 frame pembanding, safeguard dan pemulihan / Reference and guard frames

Kontrol Vanilla, dua pose, enam safeguard perlengkapan/visibilitas dan pemulihan Vanilla. Helmet/chest armor must retain the cape; elytra, invisibility, spectator and first-person views hide it.

| Skenario / Scenario | Sudut / View | Guard | Harapan / Expected | PNG asli |
| --- | --- | --- | --- | --- |
| vanilla-FRONT-a | FRONT | NORMAL | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-vanilla-front-a.png) |
| vanilla-FRONT | FRONT | NORMAL | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-vanilla-front.png) |
| vanilla-BACK-a | BACK | NORMAL | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-vanilla-back-a.png) |
| vanilla-BACK | BACK | NORMAL | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-vanilla-back.png) |
| pose-CROUCH-baseline | BACK | CROUCH | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-pose-crouch-baseline.png) |
| pose-CROUCH | BACK | CROUCH | VISIBLE | [1920×1080 PNG](1.21.4-cosmetic-render-pose-crouch.png) |
| pose-LOOK-baseline | BACK | LOOK | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-pose-look-baseline.png) |
| pose-LOOK | BACK | LOOK | VISIBLE | [1920×1080 PNG](1.21.4-cosmetic-render-pose-look.png) |
| guard-HELMET-baseline | BACK | HELMET | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-helmet-baseline.png) |
| guard-HELMET | BACK | HELMET | VISIBLE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-helmet.png) |
| guard-CHEST-baseline | BACK | CHEST | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-chest-baseline.png) |
| guard-CHEST | BACK | CHEST | VISIBLE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-chest.png) |
| guard-ELYTRA-baseline | BACK | ELYTRA | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-elytra-baseline.png) |
| guard-ELYTRA | BACK | ELYTRA | HIDDEN | [1920×1080 PNG](1.21.4-cosmetic-render-guard-elytra.png) |
| guard-INVISIBLE-baseline | BACK | INVISIBLE | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-invisible-baseline.png) |
| guard-INVISIBLE | BACK | INVISIBLE | HIDDEN | [1920×1080 PNG](1.21.4-cosmetic-render-guard-invisible.png) |
| guard-SPECTATOR-baseline | BACK | SPECTATOR | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-spectator-baseline.png) |
| guard-SPECTATOR | BACK | SPECTATOR | HIDDEN | [1920×1080 PNG](1.21.4-cosmetic-render-guard-spectator.png) |
| guard-FIRST_PERSON-baseline | BACK | FIRST_PERSON | BASELINE | [1920×1080 PNG](1.21.4-cosmetic-render-guard-first_person-baseline.png) |
| guard-FIRST_PERSON | BACK | FIRST_PERSON | HIDDEN | [1920×1080 PNG](1.21.4-cosmetic-render-guard-first_person.png) |
| restored-FRONT | FRONT | NORMAL | HIDDEN | [1920×1080 PNG](1.21.4-cosmetic-render-restored-front.png) |
| restored-BACK | BACK | NORMAL | HIDDEN | [1920×1080 PNG](1.21.4-cosmetic-render-restored-back.png) |

### Tiga sudut cape / Three-angle capes — Minecraft 1.21.4

Ten capes are captured from front, side and back, with two controls and Vanilla restoration for every angle. Back views must render; occluded front/side views retain raw pixel differences. Original 1920×1080 PNGs and exact-JAR/hash/pixel validation are retained.

**Manual review of cape proportions and texture detail remains pending.** These local-player CI captures establish no continuous animation quality, peer visibility, FPS, GPU cost, physical-device performance or Android/MobileGlues blackscreen fix.

[Original three-angle JSON](1.21.4-cosmetics-volume-check.json) · SHA-256 <code>c2f6362307fd04068e7d998689ed7aeb95ab6063466abd4d372080a1c11b6f29</code>.

| Cape | Slot | Front | Side | Back |
| --- | --- | --- | --- | --- |
| Velocity | CAPE | <a href="1.21.4-cosmetic-volume-front-item-velocity.png"><img src="1.21.4-cosmetic-volume-front-item-velocity.png" alt="Velocity: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-velocity.png"><img src="1.21.4-cosmetic-volume-side-item-velocity.png" alt="Velocity: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-velocity.png"><img src="1.21.4-cosmetic-volume-back-item-velocity.png" alt="Velocity: BACK, actual local player, 1920×1080" width="240"></a> |
| Aurora | CAPE | <a href="1.21.4-cosmetic-volume-front-item-aurora.png"><img src="1.21.4-cosmetic-volume-front-item-aurora.png" alt="Aurora: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-aurora.png"><img src="1.21.4-cosmetic-volume-side-item-aurora.png" alt="Aurora: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-aurora.png"><img src="1.21.4-cosmetic-volume-back-item-aurora.png" alt="Aurora: BACK, actual local player, 1920×1080" width="240"></a> |
| Ember | CAPE | <a href="1.21.4-cosmetic-volume-front-item-ember.png"><img src="1.21.4-cosmetic-volume-front-item-ember.png" alt="Ember: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-ember.png"><img src="1.21.4-cosmetic-volume-side-item-ember.png" alt="Ember: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-ember.png"><img src="1.21.4-cosmetic-volume-back-item-ember.png" alt="Ember: BACK, actual local player, 1920×1080" width="240"></a> |
| Lunar | CAPE | <a href="1.21.4-cosmetic-volume-front-item-lunar.png"><img src="1.21.4-cosmetic-volume-front-item-lunar.png" alt="Lunar: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-lunar.png"><img src="1.21.4-cosmetic-volume-side-item-lunar.png" alt="Lunar: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-lunar.png"><img src="1.21.4-cosmetic-volume-back-item-lunar.png" alt="Lunar: BACK, actual local player, 1920×1080" width="240"></a> |
| Tidal | CAPE | <a href="1.21.4-cosmetic-volume-front-item-tidal.png"><img src="1.21.4-cosmetic-volume-front-item-tidal.png" alt="Tidal: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-tidal.png"><img src="1.21.4-cosmetic-volume-side-item-tidal.png" alt="Tidal: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-tidal.png"><img src="1.21.4-cosmetic-volume-back-item-tidal.png" alt="Tidal: BACK, actual local player, 1920×1080" width="240"></a> |
| Verdant | CAPE | <a href="1.21.4-cosmetic-volume-front-item-verdant.png"><img src="1.21.4-cosmetic-volume-front-item-verdant.png" alt="Verdant: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-verdant.png"><img src="1.21.4-cosmetic-volume-side-item-verdant.png" alt="Verdant: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-verdant.png"><img src="1.21.4-cosmetic-volume-back-item-verdant.png" alt="Verdant: BACK, actual local player, 1920×1080" width="240"></a> |
| Solar | CAPE | <a href="1.21.4-cosmetic-volume-front-item-solar.png"><img src="1.21.4-cosmetic-volume-front-item-solar.png" alt="Solar: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-solar.png"><img src="1.21.4-cosmetic-volume-side-item-solar.png" alt="Solar: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-solar.png"><img src="1.21.4-cosmetic-volume-back-item-solar.png" alt="Solar: BACK, actual local player, 1920×1080" width="240"></a> |
| Prism | CAPE | <a href="1.21.4-cosmetic-volume-front-item-prism.png"><img src="1.21.4-cosmetic-volume-front-item-prism.png" alt="Prism: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-prism.png"><img src="1.21.4-cosmetic-volume-side-item-prism.png" alt="Prism: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-prism.png"><img src="1.21.4-cosmetic-volume-back-item-prism.png" alt="Prism: BACK, actual local player, 1920×1080" width="240"></a> |
| Glacier | CAPE | <a href="1.21.4-cosmetic-volume-front-item-glacier.png"><img src="1.21.4-cosmetic-volume-front-item-glacier.png" alt="Glacier: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-glacier.png"><img src="1.21.4-cosmetic-volume-side-item-glacier.png" alt="Glacier: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-glacier.png"><img src="1.21.4-cosmetic-volume-back-item-glacier.png" alt="Glacier: BACK, actual local player, 1920×1080" width="240"></a> |
| Circuit | CAPE | <a href="1.21.4-cosmetic-volume-front-item-circuit.png"><img src="1.21.4-cosmetic-volume-front-item-circuit.png" alt="Circuit: FRONT, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-side-item-circuit.png"><img src="1.21.4-cosmetic-volume-side-item-circuit.png" alt="Circuit: SIDE, actual local player, 1920×1080" width="240"></a> | <a href="1.21.4-cosmetic-volume-back-item-circuit.png"><img src="1.21.4-cosmetic-volume-back-item-circuit.png" alt="Circuit: BACK, actual local player, 1920×1080" width="240"></a> |

Kontrol dan pemulihan / Controls and restoration: [FRONT vanilla-a](1.21.4-cosmetic-volume-front-vanilla-a.png) · [FRONT vanilla-b](1.21.4-cosmetic-volume-front-vanilla-b.png) · [FRONT restored](1.21.4-cosmetic-volume-front-restored.png) · [SIDE vanilla-a](1.21.4-cosmetic-volume-side-vanilla-a.png) · [SIDE vanilla-b](1.21.4-cosmetic-volume-side-vanilla-b.png) · [SIDE restored](1.21.4-cosmetic-volume-side-restored.png) · [BACK vanilla-a](1.21.4-cosmetic-volume-back-vanilla-a.png) · [BACK vanilla-b](1.21.4-cosmetic-volume-back-vanilla-b.png) · [BACK restored](1.21.4-cosmetic-volume-back-restored.png)

### Lemari kosmetik lokal / Local wardrobe — Minecraft 1.21.4

Gambar berikut adalah pratinjau **menu 3D** memakai mannequin terpisah; bukti model pemain di dunia ada pada galeri terpisah. Wardrobe captures show a detached 3D mannequin, not an in-world player or peer visibility. Klik thumbnail untuk PNG framebuffer asli; ukuran asli dicatat pada tabel arsip di atas.

| Kategori / Category | 1080p · GUI 1 | 720p · GUI 1 | 720p · GUI 3 | 1080p · GUI 3 |
| --- | --- | --- | --- | --- |
| Jubah / Capes | <a href="1.21.4-cosmetics-capes-1080-gui1.png"><img src="1.21.4-cosmetics-capes-1080-gui1.png" alt="Pratinjau menu / Menu preview: Jubah / Capes, 1080p, GUI 1" width="240"></a> | <a href="1.21.4-cosmetics-capes-720-gui1.png"><img src="1.21.4-cosmetics-capes-720-gui1.png" alt="Pratinjau menu / Menu preview: Jubah / Capes, 720p, GUI 1" width="240"></a> | <a href="1.21.4-cosmetics-capes-720-gui3.png"><img src="1.21.4-cosmetics-capes-720-gui3.png" alt="Pratinjau menu / Menu preview: Jubah / Capes, 720p, GUI 3" width="240"></a> | <a href="1.21.4-cosmetics-capes-1080-gui3.png"><img src="1.21.4-cosmetics-capes-1080-gui3.png" alt="Pratinjau menu / Menu preview: Jubah / Capes, 1080p, GUI 3" width="240"></a> |

| Status dipakai / Equipped state | Gagal simpan / Save failed |
| --- | --- |
| <a href="1.21.4-cosmetics-equipped-1080-gui3.png"><img src="1.21.4-cosmetics-equipped-1080-gui3.png" alt="Status dipakai / Equipped state: menu" width="480"></a> | <a href="1.21.4-cosmetics-save-failed.png"><img src="1.21.4-cosmetics-save-failed.png" alt="Gagal simpan / Save failed: menu" width="480"></a> |

![Home produksi asli 1.21.4](1.21.4-home.png)

![Cosmetics produksi asli 1.21.4](1.21.4-cosmetics.png)

![Editor HUD produksi asli 1.21.4](1.21.4-hud-editor.png)

![HUD produksi asli 1.21.4](1.21.4-hud-layout.png)

![Optimizer produksi asli 1.21.4](1.21.4-boost-optimizer.png)

![Modul produksi asli 1.21.4](1.21.4-modules.png)

Arsip otomatis ini tidak menyatakan 2.0 stabil atau membuktikan FPS perangkat fisik. Pengujian terrain engine baru dan blocker rilis tetap berlaku.
<!-- VELOW_PRODUCTION_UI:END -->
