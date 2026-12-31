# Tag Velow dari kedua layar Minecraft

[Kode `7622a2b`](https://github.com/VelowGaw/VelowClient/commit/7622a2b02d51926c23238ed70f6cc77864e041cb) · [GitHub Actions 52874645548, percobaan 2](https://github.com/VelowGaw/VelowClient/actions/runs/52874645548/attempts/2) · [JAR uji](https://github.com/VelowGaw/VelowClient/actions/runs/52874645548/artifacts/18293341524) · [SHA-256](jar.sha256) · [data mentah](release-evidence.json)

`Player123` membuka dunia uji lokal. Proses Minecraft terpisah, `VelowGuest`, masuk lewat LAN. Driver menonaktifkan relay, mendekatkan kedua pemain dan membuka TAB. Keduanya memakai JAR produksi yang sama. Setiap proses memeriksa nama lawan, menghitung **satu pemain lain** dan memeriksa piksel logo pada dua baris TAB serta nametag lawan.

| Versi | Layar Player123 | Layar VelowGuest |
| --- | --- | --- |
| 1.21.4 | [![Player123 melihat VelowGuest](1.21.4-host.png)](1.21.4-host.txt) | [![VelowGuest melihat Player123](1.21.4-guest.png)](1.21.4-guest.txt) |
| 1.21.1 | [![Host](1.21.1-host.png)](1.21.1-host.txt) | [![Tamu](1.21.1-guest.png)](1.21.1-guest.txt) |
| 1.20.1 | [![Host](1.20.1-host.png)](1.20.1-host.txt) | [![Tamu](1.20.1-guest.png)](1.20.1-guest.txt) |

Setiap pengujian memakai versi Minecraft yang sama di kedua sisi. Belum menguji grup lintas versi, 1.21.11, 26.3 atau server publik yang menyaring metadata skin. Kosmetik pada build ini masih lokal.

## Waktu frame dengan 256 tumpukan di satu tempat

Vanilla → FPS Boost. Render software di Linux. Lebih rendah berarti waktu lebih singkat atau alokasi lebih kecil. Setiap sisi memuat 120 frame terukur, urutan mati → aktif → aktif → mati. Saat Boost aktif, semua versi melewati 30.600 render duplikat tanpa mengubah isi tumpukan.

| Minecraft | Median ms | p95 ms | p99 ms | Alokasi thread render p95 (byte) |
| --- | ---: | ---: | ---: | ---: |
| 1.20.1 | 8,95 → 6,42 | 10,20 → 7,56 | 10,80 → 9,50 | 2.424.952 → 149.200 |
| 1.21.1 | 11,60 → 8,17 | 15,89 → 10,32 | 19,45 → 13,75 | 1.337.976 → 143.968 |
| 1.21.4 | 12,46 → 8,57 | 17,56 → 11,24 | 22,28 → 14,23 | 2.252.376 → 138.352 |
| 1.21.11 | 33,28 → 33,27 | **36,37 → 36,83** | 38,83 → 37,08 | 2.333.280 → 228.624 |
| 26.3 | 34,19 → 33,81 | 47,51 → 35,89 | 52,42 → 36,06 | 1.485.320 → 200.456 |

Pada 1.21.11 median hampir sama dan p95 naik. Hasil di kedua engine baru mendekati 33 ms, sehingga perlu memeriksa kembali batas frame, fokus dan sinkronisasi di driver. Pada pengukuran terpisah p99 `STACKS` naik di 1.21.1, median `STACKS` naik di 26.3, median serta p99 `STACKS_REPEAT` naik di 1.21.11. `CHUNKS` mengalami kenaikan p95 dan p99 di 1.20.1, median serta p99 di 1.21.4. Belum ada kesimpulan untuk GPU HP atau PC pengguna.
