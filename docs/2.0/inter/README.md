# VelowClient 2.0 · Inter

Tangkapan asli Minecraft 1.21.4 dari [GitHub Actions 52879894932](https://github.com/VelowGaw/VelowClient/actions/runs/52879894932/job/163706628580), kode `7d6deca`. Klik gambar untuk melihat ukuran asli. Angka FPS di sudut menu berasal dari render software Linux.

Original Minecraft 1.21.4 captures from the production JAR on a software renderer. The FPS Boost preset targets adaptive 240 FPS; actual frame rates depend on the scene and hardware.

## Hasil uji ulang / Verified captures

[Produksi 52883824813](https://github.com/VelowGaw/VelowClient/actions/runs/52883824813) · `bf664cb` · [data lengkap](release-evidence.json). Lima game dan pemeriksaan kandidat lulus dengan SHA-256 yang sama, 695 eksekusi JUnit dan 213 screenshot wajib. Tamu 1.21.1 kini memperlihatkan [dua logo TAB dan satu nametag](guest-1.21.1.png), 118 / 96 piksel. All five game launches and the candidate gate passed. The captures below are from this rerun, without edits.

### Cosmetics · 4 jubah lokal / local capes

![Aurora terpasang; Velocity, Ember, Lunar](verified-cosmetics.png)

### Right Shift → HUD

Tarik sudut kanan bawah untuk mengubah ukuran tiap panel 50–300%. Pada foto ini, FPS 120%, skala keseluruhan 100%. Drag a panel's lower-right corner to resize it independently.

![Editor HUD dengan pegangan setiap panel](verified-hud-editor.png)

### Boost · waktu frame dalam ms / frame time in ms

| Minecraft | Median mati → aktif | p95 | p99 |
|---|---:|---:|---:|
| 1.20.1 | 11.92 → 8.29 | 14.24 → 10.19 | 15.05 → 12.82 |
| 1.21.1 | 10.51 → 7.50 | 14.15 → 9.96 | 16.64 → 11.46 |
| 1.21.4 | 7.28 → 4.96 | 8.96 → 6.45 | 9.46 → 6.73 |
| 1.21.11 | 32.91 → 33.74 | 37.19 → 36.42 | 38.78 → 38.88 |
| 26.3 | 33.75 → 33.76 | 35.22 → 35.30 | 38.63 → 35.45 |

256 tumpukan di tempat yang sama, ABBA, 120 interval per kondisi. Angka sekitar 33 ms setelah Monitor perlu diuji ulang karena pembatas AFK. The two newer engines need a repeat with active input after the 60-second Monitor recording. Physical Android and desktop checks remain open.

## Module

![Module · Inter, filter dan sakelar](modules.png)

## Optimizer

![Optimizer · opsi FPS Boost](boost-optimizer.png)

## Preset

![Preset · FPS Boost](fps-boost.png)

## Menu utama / Home

![Home](home.png)

## HUD

![Koordinat, tombol dan FPS](hud-layout.png)

[Koordinat](coordinates-settings.png) · [Keystrokes](keys-settings.png) · [Crosshair](crosshair-settings.png) · [Monitor](monitor-ready.png) · [Adaptive FPS](adaptive-fps.png) · [Players 720×480](players-compact.png) · [GUI 1](ui-gui-1.png) · [GUI 3](ui-gui-3.png)

### Batas bukti / Limits

- [Development](https://github.com/VelowGaw/VelowClient/actions/runs/52879889699) lulus. SHA-256 JAR unduhan cocok dengan lima `jar.sha256`: `3c4a7b7e56cf8b86a185f8b97cbbe66f0b1b51e22dcfd2abcf55bcb85c1af5e0`. Kedua mode Python lulus 83 tes.
- Pada [tamu 1.21.1](toast-1.21.1.png) peringatan chat Vanilla menutupi dua logo di TAB pada lebar 854 px. Pemeriksaan piksel gagal (TAB 0, nametag 43). Kandidat keseluruhan dilewati. The 1.21.1 chat warning covered both TAB logos; the production run failed and the candidate job was skipped.
- [File hud-editor.png](hud-editor.png) masih menampilkan filter Comfort pada frame sebelumnya. Label kamera juga terpotong. The editor capture shows the preceding page with a truncated camera label. These are open issues in this build.
