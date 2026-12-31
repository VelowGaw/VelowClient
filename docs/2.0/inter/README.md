# VelowClient 2.0 · Inter

Tangkapan asli Minecraft 1.21.4 dari [GitHub Actions 52879894932](https://github.com/VelowGaw/VelowClient/actions/runs/52879894932/job/163706628580), kode `7d6deca`. Klik gambar untuk melihat ukuran asli. Angka FPS di sudut menu berasal dari render software Linux.

Original Minecraft 1.21.4 captures from the production JAR on a software renderer. The FPS Boost preset targets adaptive 240 FPS; actual frame rates depend on the scene and hardware.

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
